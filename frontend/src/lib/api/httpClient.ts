import type { ErrorApi } from "@/types";
import { ApiClientError } from "@/lib/domain/errorFormatter";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080";

export const WS_BASE_URL =
  process.env.NEXT_PUBLIC_WS_URL?.replace(/\/$/, "") ?? "ws://localhost:8080/ws";

export interface HttpClient {
  get<T>(path: string): Promise<T>;
  getOptional<T>(path: string): Promise<T | null>;
  post<TResponse, TBody = unknown>(path: string, body?: TBody): Promise<TResponse>;
  delete<TResponse>(path: string): Promise<TResponse>;
}

async function parseErrorBody(response: Response): Promise<ErrorApi | undefined> {
  try {
    const data = (await response.json()) as Partial<ErrorApi & { motivo?: string }>;
    if (data && typeof data === "object") {
      return {
        status: data.status ?? response.status,
        error: data.error ?? response.statusText,
        mensaje: data.mensaje ?? data.motivo ?? `Error HTTP ${response.status}`,
        ruta: data.ruta ?? response.url,
        timestamp: data.timestamp ?? new Date().toISOString(),
      };
    }
  } catch {
    return undefined;
  }
  return undefined;
}

/**
 * Adaptador HTTP centralizado (DIP / SRP). Traduce errores RFC 7807 / ErrorApi
 * del GlobalExceptionHandler del backend a ApiClientError accionables en español.
 */
export class FetchHttpClient implements HttpClient {
  private readonly baseUrl: string;

  constructor(baseUrl: string = API_BASE_URL) {
    this.baseUrl = baseUrl;
  }

  async get<T>(path: string): Promise<T> {
    return this.request<T>(path, { method: "GET" });
  }

  async getOptional<T>(path: string): Promise<T | null> {
    const response = await fetch(`${this.baseUrl}${path}`, {
      method: "GET",
      headers: { Accept: "application/json" },
      cache: "no-store",
    });
    if (response.status === 404) {
      return null;
    }
    if (!response.ok) {
      const apiError = await parseErrorBody(response);
      throw new ApiClientError(
        apiError?.mensaje ?? `Error HTTP ${response.status}`,
        response.status,
        apiError,
      );
    }
    return (await response.json()) as T;
  }

  async post<TResponse, TBody = unknown>(path: string, body?: TBody): Promise<TResponse> {
    return this.request<TResponse>(path, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  }

  async delete<TResponse>(path: string): Promise<TResponse> {
    return this.request<TResponse>(path, { method: "DELETE" });
  }

  private async request<T>(path: string, init: RequestInit): Promise<T> {
    const response = await fetch(`${this.baseUrl}${path}`, {
      ...init,
      headers: {
        Accept: "application/json",
        ...init.headers,
      },
      cache: "no-store",
    });

    if (!response.ok) {
      const apiError = await parseErrorBody(response);
      throw new ApiClientError(
        apiError?.mensaje ?? `Error HTTP ${response.status}`,
        response.status,
        apiError,
      );
    }

    return (await response.json()) as T;
  }
}
