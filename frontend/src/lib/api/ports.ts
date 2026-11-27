import type {
  AbandonarMesaResponse,
  AbonoFicticioRequest,
  AbonoFicticioResponse,
  CrearPartidaRequest,
  DeclararCierreRequest,
  DescarteRequest,
  ModalidadesRegistradasResponse,
  PartidaVista,
  RecargaExpressRequest,
  RecargaExpressResponse,
  ReclamoCondicionRequest,
  RecompraRequest,
  ResultadoComando,
  ResultadoRecompra,
  ResultadoValidacion,
  SaldoVista,
  TipoMesaVista,
  TurnoRequest,
  UltimaOportunidadRequest,
  UnirsePartidaRequest,
  UnirsePartidaResponse,
  ValidarCierreDryRunRequest,
  VidaClasificacionVista,
  VistaPrivadaMesa,
} from "@/types";

/** Puertos del cliente desacoplados por dominio (ISP + DIP), espejando los módulos del backend. */

export interface IMesaGateway {
  listarTiposMesa(): Promise<TipoMesaVista[]>;
  crearPartida(request: CrearPartidaRequest): Promise<PartidaVista>;
  consultarPartida(idPartida: string): Promise<PartidaVista | null>;
  unirseAAsiento(idPartida: string, request: UnirsePartidaRequest): Promise<UnirsePartidaResponse>;
  abandonarMesa(idPartida: string, posicion: number): Promise<AbandonarMesaResponse>;
}

export interface IJuegoGateway {
  iniciarRonda(idPartida: string): Promise<ResultadoComando>;
  vistaPrivada(idPartida: string, posicion: number): Promise<VistaPrivadaMesa | null>;
  robarDelMazo(idPartida: string, request: TurnoRequest): Promise<ResultadoComando>;
  tomarDescarte(idPartida: string, request: TurnoRequest): Promise<ResultadoComando>;
  descartar(idPartida: string, request: DescarteRequest): Promise<ResultadoComando>;
  jalarRetrato(idPartida: string, request: TurnoRequest): Promise<ResultadoComando>;
  reclamarCondicion(idPartida: string, request: ReclamoCondicionRequest): Promise<ResultadoComando>;
  declararCierre(idPartida: string, request: DeclararCierreRequest): Promise<ResultadoComando>;
  ultimaOportunidad(idPartida: string, request: UltimaOportunidadRequest): Promise<ResultadoComando>;
  procesarTimeout(idPartida: string, request: TurnoRequest): Promise<ResultadoComando>;
  procesarDesconexion(idPartida: string, posicion: number): Promise<ResultadoComando>;
}

export interface IBilleteraGateway {
  consultarSaldo(idJugador: string): Promise<SaldoVista>;
  acreditarFicticio(request: AbonoFicticioRequest): Promise<AbonoFicticioResponse>;
  recargaExpress(request: RecargaExpressRequest): Promise<RecargaExpressResponse>;
}

export interface IPuntuacionGateway {
  clasificacion(idPartida: string, limitePuntos: number): Promise<VidaClasificacionVista[]>;
  recomprar(idPartida: string, request: RecompraRequest): Promise<ResultadoRecompra>;
}

export interface IReglasGateway {
  modalidadesRegistradas(): Promise<ModalidadesRegistradasResponse>;
  validarCierreDryRun(request: ValidarCierreDryRunRequest): Promise<ResultadoValidacion>;
}
