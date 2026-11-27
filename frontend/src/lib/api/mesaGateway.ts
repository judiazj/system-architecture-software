import type {
  AbandonarMesaResponse,
  CrearPartidaRequest,
  PartidaVista,
  TipoMesaVista,
  UnirsePartidaRequest,
  UnirsePartidaResponse,
} from "@/types";
import type { HttpClient } from "./httpClient";
import type { IMesaGateway } from "./ports";

export class MesaHttpGateway implements IMesaGateway {
  constructor(private readonly http: HttpClient) {}

  listarTiposMesa(): Promise<TipoMesaVista[]> {
    return this.http.get<TipoMesaVista[]>("/api/v1/mesas/tipos");
  }

  crearPartida(request: CrearPartidaRequest): Promise<PartidaVista> {
    return this.http.post<PartidaVista, CrearPartidaRequest>("/api/v1/mesas", request);
  }

  consultarPartida(idPartida: string): Promise<PartidaVista | null> {
    return this.http.getOptional<PartidaVista>(`/api/v1/mesas/${idPartida}`);
  }

  unirseAAsiento(idPartida: string, request: UnirsePartidaRequest): Promise<UnirsePartidaResponse> {
    return this.http.post<UnirsePartidaResponse, UnirsePartidaRequest>(
      `/api/v1/mesas/${idPartida}/asientos`,
      request,
    );
  }

  abandonarMesa(idPartida: string, posicion: number): Promise<AbandonarMesaResponse> {
    return this.http.delete<AbandonarMesaResponse>(
      `/api/v1/mesas/${idPartida}/asientos/${posicion}`,
    );
  }
}
