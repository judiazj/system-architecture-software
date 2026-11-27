import { describe, expect, it } from "vitest";
import { ApiClientError, extraerMensajeError } from "../errorFormatter";

describe("errorFormatter", () => {
  it("prioriza el mensaje accionable de ErrorApi del backend (CC-07)", () => {
    const err = new ApiClientError("Fallback", 400, {
      status: 400,
      error: "Solicitud inválida",
      mensaje: "El sobrante (7 pts) supera el umbral permitido de 5 pts",
      ruta: "/api/v1/mesas/1/juego/cierre",
      timestamp: "2026-11-26T00:00:00Z",
    });

    expect(extraerMensajeError(err)).toBe(
      "El sobrante (7 pts) supera el umbral permitido de 5 pts",
    );
  });

  it("traduce errores de red 'Failed to fetch' a un mensaje guía en español", () => {
    expect(extraerMensajeError(new TypeError("Failed to fetch"))).toContain(
      "No se pudo conectar con el backend",
    );
  });

  it("maneja errores desconocidos sin lanzar excepciones", () => {
    expect(extraerMensajeError({ detalle: 123 })).toContain("error inesperado");
  });
});
