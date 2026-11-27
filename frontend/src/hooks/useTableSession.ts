"use client";

import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { apiGateways, type ApiGateways } from "@/lib/api/apiRegistry";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import { StompMesaClient, type EstadoConexionWs } from "@/lib/realtime/stompMesaClient";
import type {
  CodigoCondicion,
  DeclararCierreRequest,
  PartidaVista,
  ResultadoComando,
  ResultadoRecompra,
  VidaClasificacionVista,
  VistaPrivadaMesa,
} from "@/types";

const SEGUNDOS_TURNO = 15;

interface AsientoManualState {
  readonly jugadorId: string;
  readonly posicion: number;
}

export function useTableSession(
  idPartida: string,
  idJugadorActivo: string,
  gateways: ApiGateways = apiGateways,
) {
  const [partida, setPartida] = useState<PartidaVista | null>(null);
  const [vista, setVista] = useState<VistaPrivadaMesa | null>(null);
  const [clasificacion, setClasificacion] = useState<VidaClasificacionVista[]>([]);
  const [cargandoInicial, setCargandoInicial] = useState(true);
  const [ocupado, setOcupado] = useState(false);
  const [errorCarga, setErrorCarga] = useState<string | null>(null);
  const [estadoWs, setEstadoWs] = useState<EstadoConexionWs>("DESCONECTADO");
  const [ultimoEvento, setUltimoEvento] = useState<string | null>(null);
  const [turnoDeadlineMs, setTurnoDeadlineMs] = useState<number>(0);
  const [ahoraMs, setAhoraMs] = useState<number>(() => Date.now());
  const [asientoManual, setAsientoManual] = useState<AsientoManualState | null>(null);

  const stompRef = useRef<StompMesaClient | null>(null);
  const versionRef = useRef<string>("");

  const asientoObservadoManual =
    asientoManual && asientoManual.jugadorId === idJugadorActivo ? asientoManual.posicion : null;

  const seleccionarAsientoObservado = useCallback(
    (posicion: number | null) => {
      if (posicion === null) {
        setAsientoManual(null);
      } else {
        setAsientoManual({ jugadorId: idJugadorActivo, posicion });
      }
    },
    [idJugadorActivo],
  );

  const asientoDelJugador = useMemo(() => {
    if (!partida) return null;
    return partida.asientos.find((a) => a.idJugador === idJugadorActivo) ?? null;
  }, [partida, idJugadorActivo]);

  const posicionObservada = useMemo(() => {
    if (asientoObservadoManual !== null) return asientoObservadoManual;
    if (asientoDelJugador) return asientoDelJugador.posicion;
    return partida?.asientos[0]?.posicion ?? null;
  }, [asientoObservadoManual, asientoDelJugador, partida]);

  const actualizarDeadlineSiCambioTurno = useCallback((nuevaVista: VistaPrivadaMesa | null) => {
    if (!nuevaVista || nuevaVista.fase === "CERRADA") {
      versionRef.current = "";
      setTurnoDeadlineMs(0);
      return;
    }
    const claveTurno = `${nuevaVista.numeroRonda}-${nuevaVista.posicionEnTurno}-${nuevaVista.versionTurno}-${nuevaVista.fase}`;
    if (versionRef.current !== claveTurno) {
      versionRef.current = claveTurno;
      const ahora = Date.now();
      setAhoraMs(ahora);
      setTurnoDeadlineMs(ahora + SEGUNDOS_TURNO * 1000);
    }
  }, []);

  const cargarEstadoMesa = useCallback(async () => {
    const detalle = await gateways.mesa.consultarPartida(idPartida);
    if (!detalle) {
      return {
        detalle: null,
        vistaPrivada: null,
        tabla: [] as VidaClasificacionVista[],
      };
    }

    const asientoProp = detalle.asientos.find((a) => a.idJugador === idJugadorActivo);
    const posVista =
      asientoObservadoManual ?? asientoProp?.posicion ?? detalle.asientos[0]?.posicion ?? null;

    const [vistaPrivada, tabla] = await Promise.all([
      posVista !== null ? gateways.juego.vistaPrivada(idPartida, posVista) : Promise.resolve(null),
      detalle.tipoMesa.limitePuntos !== null
        ? gateways.puntuacion.clasificacion(idPartida, detalle.tipoMesa.limitePuntos)
        : Promise.resolve([]),
    ]);

    return { detalle, vistaPrivada, tabla };
  }, [asientoObservadoManual, gateways, idJugadorActivo, idPartida]);

  const aplicarSnapshot = useCallback(
    (snapshot: {
      detalle: PartidaVista | null;
      vistaPrivada: VistaPrivadaMesa | null;
      tabla: VidaClasificacionVista[];
    }) => {
      if (!snapshot.detalle) {
        setErrorCarga("La partida solicitada no existe o fue reiniciada en memoria.");
        setPartida(null);
        setVista(null);
        setClasificacion([]);
        actualizarDeadlineSiCambioTurno(null);
      } else {
        setErrorCarga(null);
        setPartida(snapshot.detalle);
        setVista(snapshot.vistaPrivada);
        setClasificacion(snapshot.tabla);
        actualizarDeadlineSiCambioTurno(snapshot.vistaPrivada);
      }
      setCargandoInicial(false);
    },
    [actualizarDeadlineSiCambioTurno],
  );

  const sincronizar = useCallback(async () => {
    try {
      const snapshot = await cargarEstadoMesa();
      aplicarSnapshot(snapshot);
    } catch (err) {
      setErrorCarga(extraerMensajeError(err));
      setCargandoInicial(false);
    }
  }, [aplicarSnapshot, cargarEstadoMesa]);

  useEffect(() => {
    let cancelado = false;
    cargarEstadoMesa()
      .then((snapshot) => {
        if (!cancelado) aplicarSnapshot(snapshot);
      })
      .catch((err) => {
        if (!cancelado) {
          setErrorCarga(extraerMensajeError(err));
          setCargandoInicial(false);
        }
      });
    return () => {
      cancelado = true;
    };
  }, [aplicarSnapshot, cargarEstadoMesa]);

  // Suscripción STOMP en tiempo real (ADR-07) + resync periódico de respaldo
  useEffect(() => {
    const cliente = new StompMesaClient();
    stompRef.current = cliente;
    cliente.conectar(idPartida, {
      onEstadoConexion: setEstadoWs,
      onEventoMesa: (payload) => {
        setUltimoEvento(payload);
        void sincronizar();
      },
      onErrorComando: (payload) => {
        setUltimoEvento(payload);
      },
    });

    const intervalId = window.setInterval(() => {
      void sincronizar();
    }, 3500);

    return () => {
      window.clearInterval(intervalId);
      cliente.desconectar();
      stompRef.current = null;
    };
  }, [idPartida, sincronizar]);

  // Tick de 1 segundo para la barra visual del turno de 15 s (RD-11)
  useEffect(() => {
    if (turnoDeadlineMs <= 0) return;
    const timer = window.setInterval(() => {
      setAhoraMs(Date.now());
    }, 500);
    return () => window.clearInterval(timer);
  }, [turnoDeadlineMs]);

  const segundosRestantes =
    turnoDeadlineMs > 0
      ? Math.max(0, Math.min(SEGUNDOS_TURNO, Math.ceil((turnoDeadlineMs - ahoraMs) / 1000)))
      : 0;

  const ejecutarAccion = useCallback(
    async <T,>(accion: () => Promise<T>): Promise<T> => {
      setOcupado(true);
      try {
        const resultado = await accion();
        await sincronizar();
        return resultado;
      } finally {
        setOcupado(false);
      }
    },
    [sincronizar],
  );

  const unirseAAsiento = useCallback(
    async (posicion: number, idJugador: string, alias: string) => {
      if (!partida) throw new Error("Partida no cargada");
      return ejecutarAccion(() =>
        gateways.mesa.unirseAAsiento(idPartida, {
          codigoTipoMesa: partida.codigoTipoMesa,
          posicion,
          idJugador,
          alias,
        }),
      );
    },
    [ejecutarAccion, gateways.mesa, idPartida, partida],
  );

  const abandonarMesa = useCallback(
    async (posicion: number) => {
      return ejecutarAccion(() => gateways.mesa.abandonarMesa(idPartida, posicion));
    },
    [ejecutarAccion, gateways.mesa, idPartida],
  );

  const iniciarRonda = useCallback(async (): Promise<ResultadoComando> => {
    return ejecutarAccion(() => gateways.juego.iniciarRonda(idPartida));
  }, [ejecutarAccion, gateways.juego, idPartida]);

  const robarDelMazo = useCallback(async (): Promise<ResultadoComando> => {
    if (!vista) throw new Error("No hay ronda activa");
    return ejecutarAccion(() =>
      gateways.juego.robarDelMazo(idPartida, {
        posicion: vista.posicionSolicitante,
        versionTurno: vista.versionTurno,
      }),
    );
  }, [ejecutarAccion, gateways.juego, idPartida, vista]);

  const tomarDescarte = useCallback(async (): Promise<ResultadoComando> => {
    if (!vista) throw new Error("No hay ronda activa");
    return ejecutarAccion(() =>
      gateways.juego.tomarDescarte(idPartida, {
        posicion: vista.posicionSolicitante,
        versionTurno: vista.versionTurno,
      }),
    );
  }, [ejecutarAccion, gateways.juego, idPartida, vista]);

  const descartar = useCallback(
    async (codigoCarta: string): Promise<ResultadoComando> => {
      if (!vista) throw new Error("No hay ronda activa");
      return ejecutarAccion(() =>
        gateways.juego.descartar(idPartida, {
          posicion: vista.posicionSolicitante,
          versionTurno: vista.versionTurno,
          codigoCarta,
        }),
      );
    },
    [ejecutarAccion, gateways.juego, idPartida, vista],
  );

  const jalarRetrato = useCallback(async (): Promise<ResultadoComando> => {
    if (!vista) throw new Error("No hay ronda activa");
    return ejecutarAccion(() =>
      gateways.juego.jalarRetrato(idPartida, {
        posicion: vista.posicionSolicitante,
        versionTurno: vista.versionTurno,
      }),
    );
  }, [ejecutarAccion, gateways.juego, idPartida, vista]);

  const reclamarCondicion = useCallback(
    async (condicion: CodigoCondicion, codigosCartas: string[]): Promise<ResultadoComando> => {
      if (!vista) throw new Error("No hay ronda activa");
      return ejecutarAccion(() =>
        gateways.juego.reclamarCondicion(idPartida, {
          posicion: vista.posicionSolicitante,
          versionTurno: vista.versionTurno,
          condicion,
          codigosCartas,
        }),
      );
    },
    [ejecutarAccion, gateways.juego, idPartida, vista],
  );

  const declararCierre = useCallback(
    async (
      payload: Omit<DeclararCierreRequest, "posicion" | "versionTurno">,
    ): Promise<ResultadoComando> => {
      if (!vista) throw new Error("No hay ronda activa");
      return ejecutarAccion(() =>
        gateways.juego.declararCierre(idPartida, {
          posicion: vista.posicionSolicitante,
          versionTurno: vista.versionTurno,
          ...payload,
        }),
      );
    },
    [ejecutarAccion, gateways.juego, idPartida, vista],
  );

  const ultimaOportunidad = useCallback(
    async (
      robarYReemplazar: boolean,
      codigoCartaDescarte: string | null,
    ): Promise<ResultadoComando> => {
      if (!vista) throw new Error("No hay ronda activa");
      return ejecutarAccion(() =>
        gateways.juego.ultimaOportunidad(idPartida, {
          posicion: vista.posicionSolicitante,
          versionTurno: vista.versionTurno,
          robarYReemplazar,
          codigoCartaDescarte,
        }),
      );
    },
    [ejecutarAccion, gateways.juego, idPartida, vista],
  );

  const procesarTimeout = useCallback(async (): Promise<ResultadoComando> => {
    if (!vista) throw new Error("No hay ronda activa");
    return ejecutarAccion(() =>
      gateways.juego.procesarTimeout(idPartida, {
        posicion: vista.posicionEnTurno,
        versionTurno: vista.versionTurno,
      }),
    );
  }, [ejecutarAccion, gateways.juego, idPartida, vista]);

  const procesarDesconexion = useCallback(
    async (posicion: number): Promise<ResultadoComando> => {
      return ejecutarAccion(() => gateways.juego.procesarDesconexion(idPartida, posicion));
    },
    [ejecutarAccion, gateways.juego, idPartida],
  );

  const recomprar = useCallback(
    async (posicion: number, idJugador: string): Promise<ResultadoRecompra> => {
      if (!partida || partida.tipoMesa.limitePuntos === null) {
        throw new Error("Las recompras solo aplican a la modalidad Apuntado.");
      }
      return ejecutarAccion(() =>
        gateways.puntuacion.recomprar(idPartida, {
          posicion,
          idJugador,
          entradaMesa: partida.tipoMesa.entradaUsd,
          limitePuntos: partida.tipoMesa.limitePuntos!,
          rondaActual: vista?.numeroRonda ?? 1,
        }),
      );
    },
    [ejecutarAccion, gateways.puntuacion, idPartida, partida, vista?.numeroRonda],
  );

  return {
    partida,
    vista,
    clasificacion,
    cargandoInicial,
    ocupado,
    errorCarga,
    estadoWs,
    ultimoEvento,
    segundosRestantes,
    asientoDelJugador,
    posicionObservada,
    seleccionarAsientoObservado,
    sincronizar,
    unirseAAsiento,
    abandonarMesa,
    iniciarRonda,
    robarDelMazo,
    tomarDescarte,
    descartar,
    jalarRetrato,
    reclamarCondicion,
    declararCierre,
    ultimaOportunidad,
    procesarTimeout,
    procesarDesconexion,
    recomprar,
  };
}
