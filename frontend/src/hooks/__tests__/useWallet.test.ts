import { act, renderHook, waitFor } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import type { IBilleteraGateway } from "@/lib/api/ports";
import { useWallet } from "../useWallet";

describe("useWallet (inyección de IBilleteraGateway)", () => {
  it("consulta saldo inicial y acredita saldo ficticio con clave de idempotencia", async () => {
    const gateway: IBilleteraGateway = {
      consultarSaldo: vi.fn().mockResolvedValue({ disponible: 25, congelado: 10 }),
      acreditarFicticio: vi.fn().mockResolvedValue({
        registrado: true,
        saldo: { disponible: 125, congelado: 10 },
      }),
      recargaExpress: vi.fn().mockResolvedValue({ aceptada: true, recargasUsadas: 1 }),
    };

    const { result } = renderHook(() => useWallet("11111111-1111-4111-8111-111111111111", gateway));

    await waitFor(() => {
      expect(result.current.saldo).toEqual({ disponible: 25, congelado: 10 });
    });

    await act(async () => {
      await result.current.acreditarFicticio(100);
    });

    expect(gateway.acreditarFicticio).toHaveBeenCalledWith(
      expect.objectContaining({
        idJugador: "11111111-1111-4111-8111-111111111111",
        montoUsd: 100,
        claveIdempotencia: expect.stringMatching(/^fondeo-web-11111111-/),
      }),
    );
    expect(result.current.saldo.disponible).toBe(125);
  });

  it("ejecuta recarga express y vuelve a consultar saldo", async () => {
    const consultarSaldo = vi
      .fn()
      .mockResolvedValueOnce({ disponible: 100, congelado: 20 })
      .mockResolvedValueOnce({ disponible: 80, congelado: 40 });

    const gateway: IBilleteraGateway = {
      consultarSaldo,
      acreditarFicticio: vi.fn(),
      recargaExpress: vi.fn().mockResolvedValue({ aceptada: true, recargasUsadas: 1 }),
    };

    const { result } = renderHook(() => useWallet("u-1", gateway));

    await waitFor(() => {
      expect(result.current.saldo.disponible).toBe(100);
    });

    await act(async () => {
      const res = await result.current.recargarEnMesa("p-1", 1, 20);
      expect(res?.aceptada).toBe(true);
    });

    expect(gateway.recargaExpress).toHaveBeenCalledWith({
      idPartida: "p-1",
      posicion: 1,
      idJugador: "u-1",
      montoUsd: 20,
    });
    expect(result.current.saldo).toEqual({ disponible: 80, congelado: 40 });
  });
});
