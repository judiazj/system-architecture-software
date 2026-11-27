import type { RecompraRequest, ResultadoRecompra, VidaClasificacionVista } from "@/types";
import type { HttpClient } from "./httpClient";
import type { IPuntuacionGateway } from "./ports";

export class PuntuacionHttpGateway implements IPuntuacionGateway {
  constructor(private readonly http: HttpClient) {}

  clasificacion(idPartida: string, limitePuntos: number): Promise<VidaClasificacionVista[]> {
    return this.http.get<VidaClasificacionVista[]>(
      `/api/v1/mesas/${idPartida}/puntuacion/clasificacion?limitePuntos=${limitePuntos}`,
    );
  }

  recomprar(idPartida: string, request: RecompraRequest): Promise<ResultadoRecompra> {
    return this.http.post<ResultadoRecompra, RecompraRequest>(
      `/api/v1/mesas/${idPartida}/puntuacion/recompra`,
      request,
    );
  }
}
