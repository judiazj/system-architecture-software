export type Palo = "DIAMANTE" | "CORAZON" | "PICA" | "TREBOL";

export type ColorPalo = "ROJO" | "NEGRO";

export type ValorCarta =
  | "DOS"
  | "TRES"
  | "CUATRO"
  | "CINCO"
  | "SEIS"
  | "SIETE"
  | "OCHO"
  | "NUEVE"
  | "DIEZ"
  | "J"
  | "Q"
  | "K"
  | "AS";

export interface CartaVisual {
  readonly codigo: string;
  readonly esJoker: boolean;
  readonly valor: ValorCarta | null;
  readonly palo: Palo | null;
  readonly copia: number;
  readonly etiquetaValor: string;
  readonly simboloPalo: string;
  readonly color: ColorPalo;
  readonly puntos: number;
  readonly ordenValor: number;
  readonly jerarquiaPalo: number;
}
