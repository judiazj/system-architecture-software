export type TipoAgrupacion = "MISMO_VALOR" | "ESCALERA";

export type TipoCierre = "TOQUE" | "PERFECTO" | "EMPINTADO";

export type FaseCondicion = "INICIAL" | "DESARROLLO" | "CIERRE";

export type CodigoCondicion =
  | "MAYOR"
  | "MENOR"
  | "PAR_MAYOR"
  | "PAR_MENOR"
  | "AS_DIAMANTE_UNO"
  | "AS_DIAMANTE_DOS"
  | "RETRATO"
  | "TERNA_RUSA"
  | "CUARTA_CRUZADA"
  | "CUARTA_RUSA_ROJA"
  | "CUARTA_RUSA_NEGRA"
  | "CUARTA_ESCALERA"
  | "CUARTA_NORMAL"
  | "QUINTA"
  | "SEXTA"
  | "SEPTIMA"
  | "OCTAVA"
  | "NOVENA"
  | "DECIMA"
  | "CIERRE_PERFECTO"
  | "CIERRE_EMPINTADO";

export interface AgrupacionDto {
  tipo: TipoAgrupacion;
  cartas: string[];
}

export interface ValidarCierreDryRunRequest {
  modalidad: string;
  umbralSobrante: number;
  limitePuntos: number | null;
  codigoRetrato: string;
  agrupaciones: AgrupacionDto[];
  sueltas: string[];
  descarte: string;
  gemelaComoComodin: boolean;
}

export interface ResultadoValidacion {
  readonly valido: boolean;
  readonly tipoCierre: TipoCierre | null;
  readonly puntosSobrantes: number;
  readonly motivoRechazo: string | null;
}

export interface ModalidadesRegistradasResponse {
  readonly modalidades: string[];
}

export interface ErrorApi {
  readonly status: number;
  readonly error: string;
  readonly mensaje: string;
  readonly ruta: string;
  readonly timestamp: string;
}
