import type { ErrorApi } from "@/types";

export class ApiClientError extends Error {
  readonly status: number;
  readonly apiError?: ErrorApi;

  constructor(message: string, status: number, apiError?: ErrorApi) {
    super(message);
    this.name = "ApiClientError";
    this.status = status;
    this.apiError = apiError;
  }
}

export function extraerMensajeError(err: unknown): string {
  if (err instanceof ApiClientError) {
    return err.apiError?.mensaje || err.message;
  }
  if (err instanceof Error) {
    if (err.message.includes("Failed to fetch")) {
      return "No se pudo conectar con el backend. Verifica que el servidor esté corriendo en http://localhost:8080.";
    }
    return err.message;
  }
  return "Ocurrió un error inesperado al procesar la solicitud.";
}
