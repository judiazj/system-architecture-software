import { describe, expect, it } from "vitest";
import {
  buscarCondicionMeta,
  CATALOGO_CONDICIONES,
  CONDICIONES_RECLAMABLES,
} from "../condicionesCatalog";

describe("condicionesCatalog", () => {
  it("contiene exactamente las 21 condiciones alineadas con V3__catalogos.sql (D1)", () => {
    expect(CATALOGO_CONDICIONES).toHaveLength(21);
    const codigosUnicos = new Set(CATALOGO_CONDICIONES.map((c) => c.codigo));
    expect(codigosUnicos.size).toBe(21);
  });

  it("excluye condiciones de fase CIERRE de la lista reclamable manualmente", () => {
    expect(CONDICIONES_RECLAMABLES).toHaveLength(19);
    expect(CONDICIONES_RECLAMABLES.some((c) => c.fase === "CIERRE")).toBe(false);
  });

  it("permite comodines únicamente en Novena, Décima y cierres (RD-18, planning v2)", () => {
    const conComodinDesarrollo = CONDICIONES_RECLAMABLES.filter((c) => c.admiteComodin).map(
      (c) => c.codigo,
    );
    expect(conComodinDesarrollo).toEqual(["NOVENA", "DECIMA"]);
  });

  it("expone tokens correctos para condiciones especiales (RD-21, RD-32)", () => {
    expect(buscarCondicionMeta("AS_DIAMANTE_DOS")?.tokens).toBe(2);
    expect(buscarCondicionMeta("CIERRE_PERFECTO")?.tokens).toBe(2);
    expect(buscarCondicionMeta("CIERRE_EMPINTADO")?.tokens).toBe(3);
  });
});
