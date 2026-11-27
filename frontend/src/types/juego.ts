import type { AgrupacionDto, CodigoCondicion } from "./reglas";

export type FaseRonda = "EN_JUEGO" | "ULTIMA_OPORTUNIDAD" | "CERRADA";

export interface VistaPrivadaMesa {
  readonly idPartida: string;
  readonly modalidad: string;
  readonly numeroRonda: number;
  readonly fase: FaseRonda;
  readonly posicionSolicitante: number;
  readonly posicionEnTurno: number;
  readonly versionTurno: number;
  readonly haRobadoEnTurno: boolean;
  readonly roboObligatorioDelMazo: boolean;
  readonly codigoRetrato: string;
  readonly retratoDisponibleParaJale: boolean;
  readonly cartaTopeDescarte: string | null;
  readonly cartasRestantesMazo: number;
  readonly compromisoHash: string;
  readonly misCartas: string[];
  readonly tamanoManoPorAsiento: Record<string, number>;
  readonly condicionesAdjudicadas: Record<string, number>;
  readonly tokensEnRonda: Record<string, number>;
}

export interface ResultadoComando {
  readonly aceptado: boolean;
  readonly motivo: string | null;
  readonly versionTurno: number;
}

export interface TurnoRequest {
  posicion: number;
  versionTurno: number;
}

export interface DescarteRequest extends TurnoRequest {
  codigoCarta: string;
}

export interface ReclamoCondicionRequest extends TurnoRequest {
  condicion: CodigoCondicion;
  codigosCartas: string[];
}

export interface DeclararCierreRequest extends TurnoRequest {
  agrupaciones: AgrupacionDto[];
  sueltas: string[];
  descarte: string;
  gemelaComoComodin: boolean;
}

export interface UltimaOportunidadRequest extends TurnoRequest {
  robarYReemplazar: boolean;
  codigoCartaDescarte: string | null;
}
