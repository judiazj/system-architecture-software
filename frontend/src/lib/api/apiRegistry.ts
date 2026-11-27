import { BilleteraHttpGateway } from "./billeteraGateway";
import { FetchHttpClient } from "./httpClient";
import { JuegoHttpGateway } from "./juegoGateway";
import { MesaHttpGateway } from "./mesaGateway";
import type {
  IBilleteraGateway,
  IJuegoGateway,
  IMesaGateway,
  IPuntuacionGateway,
  IReglasGateway,
} from "./ports";
import { PuntuacionHttpGateway } from "./puntuacionGateway";
import { ReglasHttpGateway } from "./reglasGateway";

export interface ApiGateways {
  readonly mesa: IMesaGateway;
  readonly juego: IJuegoGateway;
  readonly billetera: IBilleteraGateway;
  readonly puntuacion: IPuntuacionGateway;
  readonly reglas: IReglasGateway;
}

const httpClient = new FetchHttpClient();

/** Raíz de composición del cliente HTTP (DIP): inyecta adaptadores detrás de interfaces de puerto. */
export const apiGateways: ApiGateways = {
  mesa: new MesaHttpGateway(httpClient),
  juego: new JuegoHttpGateway(httpClient),
  billetera: new BilleteraHttpGateway(httpClient),
  puntuacion: new PuntuacionHttpGateway(httpClient),
  reglas: new ReglasHttpGateway(httpClient),
};
