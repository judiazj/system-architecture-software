import type { CartaVisual, ColorPalo, Palo, ValorCarta } from "@/types";

interface ValorMeta {
  readonly etiqueta: string;
  readonly puntos: number;
  readonly orden: number;
}

interface PaloMeta {
  readonly simbolo: string;
  readonly color: ColorPalo;
  readonly jerarquia: number;
}

const VALORES: Record<ValorCarta, ValorMeta> = {
  DOS: { etiqueta: "2", puntos: 2, orden: 0 },
  TRES: { etiqueta: "3", puntos: 3, orden: 1 },
  CUATRO: { etiqueta: "4", puntos: 4, orden: 2 },
  CINCO: { etiqueta: "5", puntos: 5, orden: 3 },
  SEIS: { etiqueta: "6", puntos: 6, orden: 4 },
  SIETE: { etiqueta: "7", puntos: 7, orden: 5 },
  OCHO: { etiqueta: "8", puntos: 8, orden: 6 },
  NUEVE: { etiqueta: "9", puntos: 9, orden: 7 },
  DIEZ: { etiqueta: "10", puntos: 10, orden: 8 },
  J: { etiqueta: "J", puntos: 10, orden: 9 },
  Q: { etiqueta: "Q", puntos: 10, orden: 10 },
  K: { etiqueta: "K", puntos: 10, orden: 11 },
  AS: { etiqueta: "A", puntos: 10, orden: 12 },
};

const PALOS: Record<Palo, PaloMeta> = {
  DIAMANTE: { simbolo: "♦", color: "ROJO", jerarquia: 4 },
  CORAZON: { simbolo: "♥", color: "ROJO", jerarquia: 3 },
  PICA: { simbolo: "♠", color: "NEGRO", jerarquia: 2 },
  TREBOL: { simbolo: "♣", color: "NEGRO", jerarquia: 1 },
};

/**
 * Parser puramente visual de códigos físicos de carta ("AS-DIAMANTE-1", "JOKER-2").
 * No ejecuta reglas de negocio: toda validación vive en el motor autoritativo del servidor.
 */
export function parsearCarta(codigo: string): CartaVisual {
  const normalizado = codigo.trim().toUpperCase();
  if (normalizado.startsWith("JOKER-")) {
    const copia = Number.parseInt(normalizado.slice("JOKER-".length), 10) || 1;
    return {
      codigo: normalizado,
      esJoker: true,
      valor: null,
      palo: null,
      copia,
      etiquetaValor: "JKR",
      simboloPalo: "★",
      color: "ROJO",
      puntos: 0,
      ordenValor: 99,
      jerarquiaPalo: 5,
    };
  }

  const [valorRaw, paloRaw, copiaRaw] = normalizado.split("-");
  const valor = valorRaw as ValorCarta;
  const palo = paloRaw as Palo;
  const valorMeta = VALORES[valor];
  const paloMeta = PALOS[palo];

  if (!valorMeta || !paloMeta) {
    return {
      codigo: normalizado,
      esJoker: false,
      valor: null,
      palo: null,
      copia: 1,
      etiquetaValor: normalizado,
      simboloPalo: "?",
      color: "NEGRO",
      puntos: 0,
      ordenValor: -1,
      jerarquiaPalo: 0,
    };
  }

  return {
    codigo: normalizado,
    esJoker: false,
    valor,
    palo,
    copia: Number.parseInt(copiaRaw ?? "1", 10) || 1,
    etiquetaValor: valorMeta.etiqueta,
    simboloPalo: paloMeta.simbolo,
    color: paloMeta.color,
    puntos: valorMeta.puntos,
    ordenValor: valorMeta.orden,
    jerarquiaPalo: paloMeta.jerarquia,
  };
}

/** Indicador visual de gemela del Retrato (RD-07): mismo valor y pinta, copia distinta. */
export function esGemelaDelRetrato(codigoCarta: string, codigoRetrato: string | null | undefined): boolean {
  if (!codigoRetrato) return false;
  const carta = parsearCarta(codigoCarta);
  const retrato = parsearCarta(codigoRetrato);
  if (carta.esJoker || retrato.esJoker || !carta.valor || !carta.palo) return false;
  return carta.valor === retrato.valor && carta.palo === retrato.palo && carta.copia !== retrato.copia;
}

export type CriterioOrdenMano = "VALOR" | "PINTA";

export function ordenarCodigosMano(codigos: readonly string[], criterio: CriterioOrdenMano): string[] {
  return [...codigos].sort((a, b) => {
    const ca = parsearCarta(a);
    const cb = parsearCarta(b);
    if (ca.esJoker !== cb.esJoker) return ca.esJoker ? 1 : -1;
    if (criterio === "PINTA") {
      if (cb.jerarquiaPalo !== ca.jerarquiaPalo) return cb.jerarquiaPalo - ca.jerarquiaPalo;
      if (cb.ordenValor !== ca.ordenValor) return cb.ordenValor - ca.ordenValor;
      return ca.copia - cb.copia;
    }
    if (cb.ordenValor !== ca.ordenValor) return cb.ordenValor - ca.ordenValor;
    if (cb.jerarquiaPalo !== ca.jerarquiaPalo) return cb.jerarquiaPalo - ca.jerarquiaPalo;
    return ca.copia - cb.copia;
  });
}

export function formatearCartaLegible(codigo: string): string {
  const c = parsearCarta(codigo);
  if (c.esJoker) return `Joker #${c.copia}`;
  return `${c.etiquetaValor}${c.simboloPalo}`;
}
