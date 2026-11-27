import { act, renderHook } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import type { IReglasGateway } from "@/lib/api/ports";
import { useCloseBuilder } from "../useCloseBuilder";

const MANO_11 = [
  "SIETE-DIAMANTE-1",
  "SIETE-CORAZON-1",
  "SIETE-PICA-1",
  "SIETE-TREBOL-1",
  "CUATRO-DIAMANTE-1",
  "CINCO-DIAMANTE-1",
  "SEIS-DIAMANTE-1",
  "K-PICA-1",
  "K-TREBOL-1",
  "K-CORAZON-1",
  "DOS-TREBOL-1",
];

function crearReglasMock(overrides?: Partial<IReglasGateway>): IReglasGateway {
  return {
    modalidadesRegistradas: vi.fn().mockResolvedValue({ modalidades: ["NORMAL", "APUNTADO"] }),
    validarCierreDryRun: vi.fn().mockResolvedValue({
      valido: true,
      tipoCierre: "PERFECTO",
      puntosSobrantes: 0,
      motivoRechazo: null,
    }),
    ...overrides,
  };
}

describe("useCloseBuilder (RD-19 / RF20)", () => {
  it("asigna las 11 cartas sin duplicados, marca declaracionCompleta y delega validación dry-run", async () => {
    const reglasMock = crearReglasMock();
    const { result } = renderHook(() => useCloseBuilder(MANO_11, reglasMock));

    expect(result.current.cartasSinAsignar).toHaveLength(11);
    expect(result.current.declaracionCompleta).toBe(false);

    act(() => {
      MANO_11.slice(0, 4).forEach((c) => result.current.asignarAGrupo("g-1", c));
      MANO_11.slice(4, 7).forEach((c) => result.current.asignarAGrupo("g-3", c));
      MANO_11.slice(7, 10).forEach((c) => result.current.asignarAGrupo("g-2", c));
      result.current.asignarADescarte(MANO_11[10]);
    });

    expect(result.current.cartasSinAsignar).toHaveLength(0);
    expect(result.current.descarte).toBe("DOS-TREBOL-1");
    expect(result.current.declaracionCompleta).toBe(true);

    await act(async () => {
      await result.current.validarConServidor({
        modalidad: "NORMAL",
        umbralSobrante: 5,
        limitePuntos: null,
        codigoRetrato: "Q-CORAZON-1",
      });
    });

    expect(reglasMock.validarCierreDryRun).toHaveBeenCalledTimes(1);
    expect(result.current.validacion?.valido).toBe(true);
    expect(result.current.validacion?.tipoCierre).toBe("PERFECTO");

    // Cualquier edición posterior invalida el resultado previo (RF20)
    act(() => {
      result.current.actualizarGemelaComoComodin(true);
    });
    expect(result.current.validacion).toBeNull();
  });

  it("refleja el rechazo del servidor cuando la declaración es inválida (sin penalización)", async () => {
    const reglasMock = crearReglasMock({
      validarCierreDryRun: vi.fn().mockResolvedValue({
        valido: false,
        tipoCierre: null,
        puntosSobrantes: -1,
        motivoRechazo: "El sobrante supera el umbral de la mesa",
      }),
    });

    const { result } = renderHook(() => useCloseBuilder(MANO_11, reglasMock));

    act(() => {
      MANO_11.slice(0, 8).forEach((c) => result.current.asignarAGrupo("g-1", c));
      result.current.asignarASueltas(MANO_11[8]);
      result.current.asignarASueltas(MANO_11[9]);
      result.current.asignarADescarte(MANO_11[10]);
    });

    expect(result.current.puntosSueltasEstimados).toBe(20);

    await act(async () => {
      await result.current.validarConServidor({
        modalidad: "APUNTADO",
        umbralSobrante: 5,
        limitePuntos: 101,
        codigoRetrato: "Q-CORAZON-1",
      });
    });

    expect(result.current.validacion?.valido).toBe(false);
    expect(result.current.validacion?.motivoRechazo).toContain("umbral");
  });
});
