export * from "./carta";
export * from "./mesa";
export * from "./juego";
export * from "./billetera";
export * from "./puntuacion";
export * from "./reglas";

export interface PerfilJugador {
  readonly idJugador: string;
  readonly alias: string;
}

export interface PartidaReciente {
  readonly idPartida: string;
  readonly codigoTipoMesa: string;
  readonly modalidad: string;
  readonly creadaEn: string;
}
