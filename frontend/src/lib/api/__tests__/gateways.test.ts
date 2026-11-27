import { afterEach, describe, expect, it, vi } from "vitest";
import { BilleteraHttpGateway } from "../billeteraGateway";
import { FetchHttpClient, type HttpClient } from "../httpClient";
import { JuegoHttpGateway } from "../juegoGateway";
import { MesaHttpGateway } from "../mesaGateway";
import { PuntuacionHttpGateway } from "../puntuacionGateway";
import { ReglasHttpGateway } from "../reglasGateway";
import { ApiClientError } from "@/lib/domain/errorFormatter";

function crearHttpMock() {
  const calls = {
    get: vi.fn<(path: string) => Promise<unknown>>(),
    getOptional: vi.fn<(path: string) => Promise<unknown>>(),
    post: vi.fn<(path: string, body?: unknown) => Promise<unknown>>(),
    delete: vi.fn<(path: string) => Promise<unknown>>(),
  };

  const client: HttpClient = {
    get: <T,>(path: string) => calls.get(path) as Promise<T>,
    getOptional: <T,>(path: string) => calls.getOptional(path) as Promise<T | null>,
    post: <TResponse, TBody = unknown>(path: string, body?: TBody) =>
      calls.post(path, body) as Promise<TResponse>,
    delete: <TResponse,>(path: string) => calls.delete(path) as Promise<TResponse>,
  };

  return { client, calls };
}

describe("FetchHttpClient", () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("retorna null en getOptional cuando el backend responde 404", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(new Response(null, { status: 404 }));
    const client = new FetchHttpClient("http://localhost:8080");
    await expect(client.getOptional("/api/v1/mesas/abc")).resolves.toBeNull();
  });

  it("convierte respuestas HTTP con ErrorApi en ApiClientError", async () => {
    const body = JSON.stringify({
      status: 409,
      error: "Conflicto de estado",
      mensaje: "Turno vencido o ajeno",
      ruta: "/api/v1/mesas/1/juego/descartar",
      timestamp: "2026-11-26T00:00:00Z",
    });
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response(body, { status: 409, headers: { "Content-Type": "application/json" } }),
    );

    const client = new FetchHttpClient("http://localhost:8080");
    const error = await client
      .post("/api/v1/mesas/1/juego/descartar", {})
      .catch((err: unknown) => err);

    expect(error).toBeInstanceOf(ApiClientError);
    expect(error).toMatchObject({
      status: 409,
      message: "Turno vencido o ajeno",
    });
  });
});

describe("HTTP Gateways (contrato REST v1)", () => {
  it("MesaHttpGateway invoca los endpoints exactos de /api/v1/mesas", async () => {
    const { client, calls } = crearHttpMock();
    const gateway = new MesaHttpGateway(client);

    await gateway.listarTiposMesa();
    expect(calls.get).toHaveBeenCalledWith("/api/v1/mesas/tipos");

    await gateway.crearPartida({
      codigoTipoMesa: "NORMAL-BASICA",
      idAdministrador: "u-1",
      aliasAdministrador: "Julian",
    });
    expect(calls.post).toHaveBeenCalledWith("/api/v1/mesas", {
      codigoTipoMesa: "NORMAL-BASICA",
      idAdministrador: "u-1",
      aliasAdministrador: "Julian",
    });

    await gateway.abandonarMesa("p-1", 2);
    expect(calls.delete).toHaveBeenCalledWith("/api/v1/mesas/p-1/asientos/2");
  });

  it("JuegoHttpGateway delega comandos de turno con posicion y versionTurno", async () => {
    const { client, calls } = crearHttpMock();
    const gateway = new JuegoHttpGateway(client);

    await gateway.robarDelMazo("p-1", { posicion: 1, versionTurno: 3 });
    expect(calls.post).toHaveBeenCalledWith("/api/v1/mesas/p-1/juego/robar-mazo", {
      posicion: 1,
      versionTurno: 3,
    });

    await gateway.vistaPrivada("p-1", 1);
    expect(calls.getOptional).toHaveBeenCalledWith("/api/v1/mesas/p-1/juego/vista/1");
  });

  it("BilleteraHttpGateway, PuntuacionHttpGateway y ReglasHttpGateway respetan rutas v1", async () => {
    const { client, calls } = crearHttpMock();
    const billetera = new BilleteraHttpGateway(client);
    const puntuacion = new PuntuacionHttpGateway(client);
    const reglas = new ReglasHttpGateway(client);

    await billetera.consultarSaldo("u-1");
    expect(calls.get).toHaveBeenCalledWith("/api/v1/billetera/saldos/u-1");

    await puntuacion.clasificacion("p-1", 101);
    expect(calls.get).toHaveBeenCalledWith(
      "/api/v1/mesas/p-1/puntuacion/clasificacion?limitePuntos=101",
    );

    await reglas.modalidadesRegistradas();
    expect(calls.get).toHaveBeenCalledWith("/api/v1/reglas/modalidades");
  });
});
