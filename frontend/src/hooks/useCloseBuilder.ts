"use client";

import { useCallback, useMemo, useState } from "react";
import { apiGateways } from "@/lib/api/apiRegistry";
import type { IReglasGateway } from "@/lib/api/ports";
import { parsearCarta } from "@/lib/domain/cardParser";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import type { AgrupacionDto, ResultadoValidacion, TipoAgrupacion } from "@/types";

export interface AgrupacionDraft {
  readonly id: string;
  readonly tipo: TipoAgrupacion;
  readonly cartas: string[];
}

interface ConfiguracionValidacion {
  readonly modalidad: string;
  readonly umbralSobrante: number;
  readonly limitePuntos: number | null;
  readonly codigoRetrato: string;
}

/**
 * Máquina de estados para organizar la Declaración de Cierre (RD-19, RF20).
 * Nunca implementa reglas de validación en cliente: delega la pre-validación (dry-run)
 * al microkernel del servidor vía POST /api/v1/reglas/validar-cierre.
 */
export function useCloseBuilder(
  cartasMano: readonly string[],
  reglasGateway: IReglasGateway = apiGateways.reglas,
) {
  const [agrupaciones, setAgrupaciones] = useState<AgrupacionDraft[]>([
    { id: "g-1", tipo: "MISMO_VALOR", cartas: [] },
    { id: "g-2", tipo: "MISMO_VALOR", cartas: [] },
    { id: "g-3", tipo: "ESCALERA", cartas: [] },
  ]);
  const [sueltas, setSueltas] = useState<string[]>([]);
  const [descarte, setDescarte] = useState<string | null>(null);
  const [gemelaComoComodin, setGemelaComoComodin] = useState(false);
  const [validacion, setValidacion] = useState<ResultadoValidacion | null>(null);
  const [validando, setValidando] = useState(false);
  const [errorValidacion, setErrorValidacion] = useState<string | null>(null);

  const invalidarResultado = useCallback(() => {
    setValidacion(null);
    setErrorValidacion(null);
  }, []);

  const limpiar = useCallback(() => {
    setAgrupaciones([
      { id: "g-1", tipo: "MISMO_VALOR", cartas: [] },
      { id: "g-2", tipo: "MISMO_VALOR", cartas: [] },
      { id: "g-3", tipo: "ESCALERA", cartas: [] },
    ]);
    setSueltas([]);
    setDescarte(null);
    setGemelaComoComodin(false);
    setValidacion(null);
    setErrorValidacion(null);
  }, []);

  const cartasAsignadas = useMemo(() => {
    const set = new Set<string>();
    agrupaciones.forEach((g) => g.cartas.forEach((c) => set.add(c)));
    sueltas.forEach((c) => set.add(c));
    if (descarte) set.add(descarte);
    return set;
  }, [agrupaciones, descarte, sueltas]);

  const cartasSinAsignar = useMemo(
    () => cartasMano.filter((c) => !cartasAsignadas.has(c)),
    [cartasAsignadas, cartasMano],
  );

  const puntosSueltasEstimados = useMemo(
    () => sueltas.reduce((acc, codigo) => acc + parsearCarta(codigo).puntos, 0),
    [sueltas],
  );

  const quitarCartaDeTodo = useCallback((codigo: string) => {
    setAgrupaciones((prev) =>
      prev.map((g) => ({ ...g, cartas: g.cartas.filter((c) => c !== codigo) })),
    );
    setSueltas((prev) => prev.filter((c) => c !== codigo));
    setDescarte((prev) => (prev === codigo ? null : prev));
    invalidarResultado();
  }, [invalidarResultado]);

  const asignarAGrupo = useCallback(
    (grupoId: string, codigo: string) => {
      quitarCartaDeTodo(codigo);
      setAgrupaciones((prev) =>
        prev.map((g) => (g.id === grupoId ? { ...g, cartas: [...g.cartas, codigo] } : g)),
      );
    },
    [quitarCartaDeTodo],
  );

  const asignarASueltas = useCallback(
    (codigo: string) => {
      quitarCartaDeTodo(codigo);
      setSueltas((prev) => [...prev, codigo]);
    },
    [quitarCartaDeTodo],
  );

  const asignarADescarte = useCallback(
    (codigo: string) => {
      quitarCartaDeTodo(codigo);
      setDescarte(codigo);
    },
    [quitarCartaDeTodo],
  );

  const agregarGrupo = useCallback(
    (tipo: TipoAgrupacion = "MISMO_VALOR") => {
      setAgrupaciones((prev) => [...prev, { id: `g-${Date.now()}`, tipo, cartas: [] }]);
      invalidarResultado();
    },
    [invalidarResultado],
  );

  const eliminarGrupo = useCallback(
    (grupoId: string) => {
      setAgrupaciones((prev) => prev.filter((g) => g.id !== grupoId));
      invalidarResultado();
    },
    [invalidarResultado],
  );

  const cambiarTipoGrupo = useCallback(
    (grupoId: string, tipo: TipoAgrupacion) => {
      setAgrupaciones((prev) => prev.map((g) => (g.id === grupoId ? { ...g, tipo } : g)));
      invalidarResultado();
    },
    [invalidarResultado],
  );

  const actualizarGemelaComoComodin = useCallback(
    (valor: boolean) => {
      setGemelaComoComodin(valor);
      invalidarResultado();
    },
    [invalidarResultado],
  );

  const agrupacionesNoVacias = useMemo<AgrupacionDto[]>(
    () =>
      agrupaciones
        .filter((g) => g.cartas.length > 0)
        .map((g) => ({ tipo: g.tipo, cartas: g.cartas })),
    [agrupaciones],
  );

  const declaracionCompleta =
    descarte !== null && cartasSinAsignar.length === 0 && agrupacionesNoVacias.length > 0;

  const validarConServidor = useCallback(
    async (config: ConfiguracionValidacion) => {
      if (!descarte) {
        setErrorValidacion("Debes elegir exactamente 1 carta de descarte (la carta #11).");
        return null;
      }
      if (agrupacionesNoVacias.length === 0) {
        setErrorValidacion("Debes organizar al menos una agrupación antes de validar.");
        return null;
      }
      setValidando(true);
      setErrorValidacion(null);
      try {
        const res = await reglasGateway.validarCierreDryRun({
          modalidad: config.modalidad,
          umbralSobrante: config.umbralSobrante,
          limitePuntos: config.limitePuntos,
          codigoRetrato: config.codigoRetrato,
          agrupaciones: agrupacionesNoVacias,
          sueltas,
          descarte,
          gemelaComoComodin,
        });
        setValidacion(res);
        return res;
      } catch (err) {
        setErrorValidacion(extraerMensajeError(err));
        setValidacion(null);
        return null;
      } finally {
        setValidando(false);
      }
    },
    [agrupacionesNoVacias, descarte, gemelaComoComodin, reglasGateway, sueltas],
  );

  return {
    agrupaciones,
    agrupacionesNoVacias,
    sueltas,
    descarte,
    gemelaComoComodin,
    cartasSinAsignar,
    puntosSueltasEstimados,
    declaracionCompleta,
    validacion,
    validando,
    errorValidacion,
    limpiar,
    quitarCartaDeTodo,
    asignarAGrupo,
    asignarASueltas,
    asignarADescarte,
    agregarGrupo,
    eliminarGrupo,
    cambiarTipoGrupo,
    actualizarGemelaComoComodin,
    validarConServidor,
  };
}
