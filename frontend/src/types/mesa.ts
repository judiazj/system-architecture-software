export type ModalidadCodigo = "NORMAL" | "APUNTADO" | (string & {});

export type EstadoPartida = "ABIERTA" | "EN_CURSO" | "FINALIZADA" | "CANCELADA";

export type EstadoAsiento = "ACTIVO" | "ELIMINADO" | "EXPULSADO" | "DESCONECTADO" | "RETIRADO";

export interface TipoMesaVista {
  readonly codigo: string;
  readonly modalidad: ModalidadCodigo;
  readonly nombre: string;
  readonly entradaUsd: number;
  readonly valorTokenUsd: number;
  readonly limitePuntos: number | null;
  readonly umbralSobrante: number;
  readonly rondasColchon: number;
  readonly colchonUsd: number;
}

export interface AsientoVista {
  readonly posicion: number;
  readonly idJugador: string;
  readonly alias: string;
  readonly estado: EstadoAsiento;
  readonly timeouts: number;
}

export interface PartidaVista {
  readonly idPartida: string;
  readonly codigoTipoMesa: string;
  readonly modalidad: ModalidadCodigo;
  readonly estado: EstadoPartida;
  readonly idAdministrador: string;
  readonly tipoMesa: TipoMesaVista;
  readonly asientos: AsientoVista[];
}

export interface CrearPartidaRequest {
  codigoTipoMesa: string;
  idAdministrador: string;
  aliasAdministrador: string;
}

export interface UnirsePartidaRequest {
  codigoTipoMesa: string;
  posicion: number;
  idJugador: string;
  alias: string;
}

export interface UnirsePartidaResponse {
  admitido: boolean;
  posicion?: number;
  motivo?: string;
}

export interface AbandonarMesaResponse {
  retirado: boolean;
  posicion: number;
  colchonLiberadoUsd: number;
}
