export interface SaldoVista {
  readonly disponible: number;
  readonly congelado: number;
}

export interface AbonoFicticioRequest {
  idJugador: string;
  montoUsd: number;
  claveIdempotencia: string;
}

export interface AbonoFicticioResponse {
  readonly registrado: boolean;
  readonly saldo: SaldoVista;
}

export interface RecargaExpressRequest {
  idPartida: string;
  posicion: number;
  idJugador: string;
  montoUsd: number;
}

export interface RecargaExpressResponse {
  readonly aceptada: boolean;
  readonly recargasUsadas: number;
}
