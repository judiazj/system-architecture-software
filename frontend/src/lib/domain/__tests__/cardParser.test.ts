import { describe, expect, it } from "vitest";
import {
  esGemelaDelRetrato,
  formatearCartaLegible,
  ordenarCodigosMano,
  parsearCarta,
} from "../cardParser";

describe("cardParser", () => {
  it("parsea correctamente cartas regulares con puntos y jerarquía (RD-03, RD-04)", () => {
    const asDiamante = parsearCarta("AS-DIAMANTE-1");
    expect(asDiamante).toMatchObject({
      codigo: "AS-DIAMANTE-1",
      esJoker: false,
      valor: "AS",
      palo: "DIAMANTE",
      copia: 1,
      etiquetaValor: "A",
      simboloPalo: "♦",
      color: "ROJO",
      puntos: 10,
      ordenValor: 12,
      jerarquiaPalo: 4,
    });

    const dosTrebol = parsearCarta("dos-trebol-2");
    expect(dosTrebol).toMatchObject({
      codigo: "DOS-TREBOL-2",
      valor: "DOS",
      palo: "TREBOL",
      copia: 2,
      color: "NEGRO",
      puntos: 2,
      jerarquiaPalo: 1,
    });
  });

  it("parsea Jokers con 0 puntos sueltos (RD-04)", () => {
    const joker = parsearCarta("JOKER-3");
    expect(joker.esJoker).toBe(true);
    expect(joker.puntos).toBe(0);
    expect(joker.copia).toBe(3);
    expect(formatearCartaLegible("JOKER-3")).toBe("Joker #3");
  });

  it("detecta únicamente la copia gemela del Retrato (RD-07)", () => {
    expect(esGemelaDelRetrato("Q-CORAZON-2", "Q-CORAZON-1")).toBe(true);
    expect(esGemelaDelRetrato("Q-CORAZON-1", "Q-CORAZON-1")).toBe(false);
    expect(esGemelaDelRetrato("Q-DIAMANTE-2", "Q-CORAZON-1")).toBe(false);
    expect(esGemelaDelRetrato("JOKER-1", "Q-CORAZON-1")).toBe(false);
    expect(esGemelaDelRetrato("Q-CORAZON-2", null)).toBe(false);
  });

  it("ordena una mano por valor (A > K > ... > 2) y por pinta (♦ > ♥ > ♠ > ♣)", () => {
    const mano = ["DOS-DIAMANTE-1", "JOKER-1", "AS-TREBOL-1", "AS-DIAMANTE-1", "K-CORAZON-1"];

    expect(ordenarCodigosMano(mano, "VALOR")).toEqual([
      "AS-DIAMANTE-1",
      "AS-TREBOL-1",
      "K-CORAZON-1",
      "DOS-DIAMANTE-1",
      "JOKER-1",
    ]);

    expect(ordenarCodigosMano(mano, "PINTA")).toEqual([
      "AS-DIAMANTE-1",
      "DOS-DIAMANTE-1",
      "K-CORAZON-1",
      "AS-TREBOL-1",
      "JOKER-1",
    ]);
  });

  it("formatea cartas regulares de forma legible", () => {
    expect(formatearCartaLegible("K-PICA-2")).toBe("K♠");
    expect(formatearCartaLegible("DIEZ-CORAZON-1")).toBe("10♥");
  });
});
