"use client";

import { useCallback, useEffect, useState } from "react";
import { apiGateways } from "@/lib/api/apiRegistry";
import type { IBilleteraGateway } from "@/lib/api/ports";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import type { SaldoVista } from "@/types";

export function useWallet(
  idJugador: string | null | undefined,
  billeteraGateway: IBilleteraGateway = apiGateways.billetera,
) {
  const [saldo, setSaldo] = useState<SaldoVista>({ disponible: 0, congelado: 0 });
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const recargarSaldo = useCallback(async () => {
    if (!idJugador) return;
    setCargando(true);
    setError(null);
    try {
      const vista = await billeteraGateway.consultarSaldo(idJugador);
      setSaldo(vista);
    } catch (err) {
      setError(extraerMensajeError(err));
    } finally {
      setCargando(false);
    }
  }, [billeteraGateway, idJugador]);

  useEffect(() => {
    if (!idJugador) return;
    let cancelado = false;
    billeteraGateway
      .consultarSaldo(idJugador)
      .then((vista) => {
        if (!cancelado) {
          setSaldo(vista);
          setError(null);
        }
      })
      .catch((err) => {
        if (!cancelado) {
          setError(extraerMensajeError(err));
        }
      });
    return () => {
      cancelado = true;
    };
  }, [billeteraGateway, idJugador]);

  const acreditarFicticio = useCallback(
    async (montoUsd: number) => {
      if (!idJugador) return null;
      setCargando(true);
      setError(null);
      try {
        const claveIdempotencia = `fondeo-web-${idJugador.slice(0, 8)}-${Date.now()}`;
        const respuesta = await billeteraGateway.acreditarFicticio({
          idJugador,
          montoUsd,
          claveIdempotencia,
        });
        setSaldo(respuesta.saldo);
        return respuesta;
      } catch (err) {
        const mensaje = extraerMensajeError(err);
        setError(mensaje);
        throw err;
      } finally {
        setCargando(false);
      }
    },
    [billeteraGateway, idJugador],
  );

  const recargarEnMesa = useCallback(
    async (idPartida: string, posicion: number, montoUsd: number) => {
      if (!idJugador) return null;
      setCargando(true);
      setError(null);
      try {
        const respuesta = await billeteraGateway.recargaExpress({
          idPartida,
          posicion,
          idJugador,
          montoUsd,
        });
        await recargarSaldo();
        return respuesta;
      } catch (err) {
        const mensaje = extraerMensajeError(err);
        setError(mensaje);
        throw err;
      } finally {
        setCargando(false);
      }
    },
    [billeteraGateway, idJugador, recargarSaldo],
  );

  return {
    saldo,
    cargando,
    error,
    recargarSaldo,
    acreditarFicticio,
    recargarEnMesa,
  };
}
