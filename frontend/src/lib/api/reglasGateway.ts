import type {
  ModalidadesRegistradasResponse,
  ResultadoValidacion,
  ValidarCierreDryRunRequest,
} from "@/types";
import type { HttpClient } from "./httpClient";
import type { IReglasGateway } from "./ports";

export class ReglasHttpGateway implements IReglasGateway {
  constructor(private readonly http: HttpClient) {}

  modalidadesRegistradas(): Promise<ModalidadesRegistradasResponse> {
    return this.http.get<ModalidadesRegistradasResponse>("/api/v1/reglas/modalidades");
  }

  validarCierreDryRun(request: ValidarCierreDryRunRequest): Promise<ResultadoValidacion> {
    return this.http.post<ResultadoValidacion, ValidarCierreDryRunRequest>(
      "/api/v1/reglas/validar-cierre",
      request,
    );
  }
}
