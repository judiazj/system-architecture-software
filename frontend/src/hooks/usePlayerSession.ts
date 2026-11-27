"use client";

import { useCallback, useSyncExternalStore } from "react";
import type { PartidaReciente, PerfilJugador } from "@/types";

const STORAGE_PERFIL_KEY = "cartas:perfil-activo:v1";
const STORAGE_PERFILES_KEY = "cartas:perfiles-guardados:v1";
const STORAGE_RECIENTES_KEY = "cartas:partidas-recientes:v1";

export const PERFILES_DEMO_INICIALES: readonly PerfilJugador[] = [
  { idJugador: "11111111-1111-4111-8111-111111111111", alias: "JulianDiaz" },
  { idJugador: "22222222-2222-4222-8222-222222222222", alias: "AlejandroC" },
  { idJugador: "33333333-3333-4333-8333-333333333333", alias: "SofiaM" },
  { idJugador: "44444444-4444-4444-8444-444444444444", alias: "CamilaR" },
];

interface SessionSnapshot {
  readonly perfilActivo: PerfilJugador;
  readonly perfiles: readonly PerfilJugador[];
  readonly partidasRecientes: readonly PartidaReciente[];
}

const SERVER_SNAPSHOT: SessionSnapshot = {
  perfilActivo: PERFILES_DEMO_INICIALES[0],
  perfiles: PERFILES_DEMO_INICIALES,
  partidasRecientes: [],
};

let clientSnapshotCache: SessionSnapshot | null = null;
const listeners = new Set<() => void>();

function leerJsonLocal<T>(clave: string, fallback: T): T {
  if (typeof window === "undefined") return fallback;
  try {
    const raw = window.localStorage.getItem(clave);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function leerSnapshotCliente(): SessionSnapshot {
  if (clientSnapshotCache) return clientSnapshotCache;
  const guardados = leerJsonLocal<PerfilJugador[]>(STORAGE_PERFILES_KEY, [
    ...PERFILES_DEMO_INICIALES,
  ]);
  const perfiles = guardados.length > 0 ? guardados : [...PERFILES_DEMO_INICIALES];
  const perfilActivo = leerJsonLocal<PerfilJugador>(STORAGE_PERFIL_KEY, perfiles[0]);
  const partidasRecientes = leerJsonLocal<PartidaReciente[]>(STORAGE_RECIENTES_KEY, []);
  clientSnapshotCache = { perfilActivo, perfiles, partidasRecientes };
  return clientSnapshotCache;
}

function emitirCambio(siguiente: SessionSnapshot): void {
  clientSnapshotCache = siguiente;
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void): () => void {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function usePlayerSession() {
  const snapshot = useSyncExternalStore(subscribe, leerSnapshotCliente, () => SERVER_SNAPSHOT);

  const seleccionarPerfil = useCallback((perfil: PerfilJugador) => {
    const actual = leerSnapshotCliente();
    window.localStorage.setItem(STORAGE_PERFIL_KEY, JSON.stringify(perfil));
    emitirCambio({ ...actual, perfilActivo: perfil });
  }, []);

  const crearPerfil = useCallback((alias: string) => {
    const limpio = alias.trim().slice(0, 30);
    if (!limpio) return null;
    const nuevo: PerfilJugador = {
      idJugador: crypto.randomUUID(),
      alias: limpio,
    };
    const actual = leerSnapshotCliente();
    const perfiles = [nuevo, ...actual.perfiles];
    window.localStorage.setItem(STORAGE_PERFILES_KEY, JSON.stringify(perfiles));
    window.localStorage.setItem(STORAGE_PERFIL_KEY, JSON.stringify(nuevo));
    emitirCambio({ ...actual, perfiles, perfilActivo: nuevo });
    return nuevo;
  }, []);

  const registrarPartidaReciente = useCallback((item: PartidaReciente) => {
    const actual = leerSnapshotCliente();
    const filtradas = actual.partidasRecientes.filter((p) => p.idPartida !== item.idPartida);
    const partidasRecientes = [item, ...filtradas].slice(0, 8);
    window.localStorage.setItem(STORAGE_RECIENTES_KEY, JSON.stringify(partidasRecientes));
    emitirCambio({ ...actual, partidasRecientes });
  }, []);

  return {
    perfilActivo: snapshot.perfilActivo,
    perfiles: snapshot.perfiles,
    partidasRecientes: snapshot.partidasRecientes,
    seleccionarPerfil,
    crearPerfil,
    registrarPartidaReciente,
  };
}
