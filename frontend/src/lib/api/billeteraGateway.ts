import type {
  AbonoFicticioRequest,
  AbonoFicticioResponse,
  RecargaExpressRequest,
  RecargaExpressResponse,
  SaldoVista,
} from "@/types";
import type { HttpClient } from "./httpClient";
import type { IBilleteraGateway } from "./ports";

export class BilleteraHttpGateway implements IBilleteraGateway {
  constructor(private readonly http: HttpClient) {}

  consultarSaldo(idJugador: string): Promise<SaldoVista> {
    return this.http.get<SaldoVista>(`/api/v1/billetera/saldos/${idJugador}`);
  }

  acreditarFicticio(request: AbonoFicticioRequest): Promise<AbonoFicticioResponse> {
    return this.http.post<AbonoFicticioResponse, AbonoFicticioRequest>(
      "/api/v1/billetera/saldos/ficticio",
      request,
    );
  }

  recargaExpress(request: RecargaExpressRequest): Promise<RecargaExpressResponse> {
    return this.http.post<RecargaExpressResponse, RecargaExpressRequest>(
      "/api/v1/billetera/recarga-express",
      request,
    );
  }
}
