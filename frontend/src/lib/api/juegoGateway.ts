import type {
  DeclararCierreRequest,
  DescarteRequest,
  ReclamoCondicionRequest,
  ResultadoComando,
  TurnoRequest,
  UltimaOportunidadRequest,
  VistaPrivadaMesa,
} from "@/types";
import type { HttpClient } from "./httpClient";
import type { IJuegoGateway } from "./ports";

export class JuegoHttpGateway implements IJuegoGateway {
  constructor(private readonly http: HttpClient) {}

  iniciarRonda(idPartida: string): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando>(`/api/v1/mesas/${idPartida}/juego/iniciar`);
  }

  vistaPrivada(idPartida: string, posicion: number): Promise<VistaPrivadaMesa | null> {
    return this.http.getOptional<VistaPrivadaMesa>(
      `/api/v1/mesas/${idPartida}/juego/vista/${posicion}`,
    );
  }

  robarDelMazo(idPartida: string, request: TurnoRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, TurnoRequest>(
      `/api/v1/mesas/${idPartida}/juego/robar-mazo`,
      request,
    );
  }

  tomarDescarte(idPartida: string, request: TurnoRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, TurnoRequest>(
      `/api/v1/mesas/${idPartida}/juego/tomar-descarte`,
      request,
    );
  }

  descartar(idPartida: string, request: DescarteRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, DescarteRequest>(
      `/api/v1/mesas/${idPartida}/juego/descartar`,
      request,
    );
  }

  jalarRetrato(idPartida: string, request: TurnoRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, TurnoRequest>(
      `/api/v1/mesas/${idPartida}/juego/jalar-retrato`,
      request,
    );
  }

  reclamarCondicion(
    idPartida: string,
    request: ReclamoCondicionRequest,
  ): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, ReclamoCondicionRequest>(
      `/api/v1/mesas/${idPartida}/juego/condiciones/reclamar`,
      request,
    );
  }

  declararCierre(idPartida: string, request: DeclararCierreRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, DeclararCierreRequest>(
      `/api/v1/mesas/${idPartida}/juego/cierre`,
      request,
    );
  }

  ultimaOportunidad(
    idPartida: string,
    request: UltimaOportunidadRequest,
  ): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, UltimaOportunidadRequest>(
      `/api/v1/mesas/${idPartida}/juego/ultima-oportunidad`,
      request,
    );
  }

  procesarTimeout(idPartida: string, request: TurnoRequest): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando, TurnoRequest>(
      `/api/v1/mesas/${idPartida}/juego/timeout`,
      request,
    );
  }

  procesarDesconexion(idPartida: string, posicion: number): Promise<ResultadoComando> {
    return this.http.post<ResultadoComando>(
      `/api/v1/mesas/${idPartida}/juego/desconexion/${posicion}`,
    );
  }
}
