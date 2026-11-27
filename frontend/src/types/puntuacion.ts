export interface VidaClasificacionVista {
  readonly posicion: number;
  readonly numeroVida: number;
  readonly puntajeInicial: number;
  readonly acumulado: number;
  readonly eliminado: boolean;
  readonly recomprasUsadas: number;
}

export interface RecompraRequest {
  posicion: number;
  idJugador: string;
  entradaMesa: number;
  limitePuntos: number;
  rondaActual: number;
}

export interface ResultadoRecompra {
  readonly aceptada: boolean;
  readonly numeroVida: number;
  readonly puntajeHeredado: number;
  readonly motivo: string | null;
}
