"use client";

import { useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { CopyOutlined, ReloadOutlined } from "@ant-design/icons";
import { Alert, App, Button, Col, Layout, Row, Skeleton, Space, Tag, Typography } from "antd";
import { AppHeader } from "@/components/layout/AppHeader";
import { CloseDeclarationModal } from "@/components/table/CloseDeclarationModal";
import { ConditionClaimModal } from "@/components/table/ConditionClaimModal";
import { PlayerHandPanel } from "@/components/table/PlayerHandPanel";
import { ScoringAndWalletSidebar } from "@/components/table/ScoringAndWalletSidebar";
import { TableSeatRing } from "@/components/table/TableSeatRing";
import { TurnActionBar } from "@/components/table/TurnActionBar";
import { WaitingRoomPanel } from "@/components/table/WaitingRoomPanel";
import { PERFILES_DEMO_INICIALES, usePlayerSession } from "@/hooks/usePlayerSession";
import { useTableSession } from "@/hooks/useTableSession";
import { useWallet } from "@/hooks/useWallet";
import { apiGateways } from "@/lib/api/apiRegistry";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import type { CodigoCondicion, DeclararCierreRequest, ResultadoComando } from "@/types";

const { Content } = Layout;
const { Text } = Typography;

export function MesaArenaClient() {
  const params = useParams<{ idPartida: string }>();
  const router = useRouter();
  const { message } = App.useApp();

  const idPartida = params.idPartida;
  const session = usePlayerSession();
  const wallet = useWallet(session.perfilActivo.idJugador);
  const table = useTableSession(idPartida, session.perfilActivo.idJugador);

  const [cartaSeleccionada, setCartaSeleccionada] = useState<string | null>(null);
  const [modalCierreAbierto, setModalCierreAbierto] = useState(false);
  const [modalCondicionAbierto, setModalCondicionAbierto] = useState(false);

  const notificarResultado = (res: ResultadoComando, mensajeExito: string) => {
    if (res.aceptado) {
      message.success(mensajeExito);
      setCartaSeleccionada(null);
    } else {
      message.warning(res.motivo ?? "Comando rechazado por el servidor.");
    }
  };

  const handleFondearRapido = async () => {
    try {
      await wallet.acreditarFicticio(100);
      message.success("Acreditados $100.00 USD ficticios.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleUnirse = async (posicion: number) => {
    try {
      const res = await table.unirseAAsiento(
        posicion,
        session.perfilActivo.idJugador,
        session.perfilActivo.alias,
      );
      if (res.admitido) {
        message.success(`Admitido en el Asiento #${posicion}. Garantía congelada.`);
        await wallet.recargarSaldo();
      } else {
        message.error(res.motivo ?? "Saldo insuficiente para cubrir entrada + colchón.");
      }
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleAgregarDemo = async () => {
    if (!table.partida) return;
    const usadosIds = new Set(table.partida.asientos.map((a) => a.idJugador));
    const posicionesOcupadas = new Set(table.partida.asientos.map((a) => a.posicion));
    const siguientePos = [1, 2, 3, 4, 5, 6].find((p) => !posicionesOcupadas.has(p));
    if (!siguientePos) return;

    const candidato =
      PERFILES_DEMO_INICIALES.find((p) => !usadosIds.has(p.idJugador)) ?? {
        idJugador: crypto.randomUUID(),
        alias: `JugadorDemo${siguientePos}`,
      };

    const garantia =
      Number(table.partida.tipoMesa.entradaUsd) + Number(table.partida.tipoMesa.colchonUsd);

    try {
      await apiGateways.billetera.acreditarFicticio({
        idJugador: candidato.idJugador,
        montoUsd: Math.max(200, garantia + 50),
        claveIdempotencia: `demo-seat-${idPartida.slice(0, 8)}-${siguientePos}-${Date.now()}`,
      });
      const res = await table.unirseAAsiento(siguientePos, candidato.idJugador, candidato.alias);
      if (res.admitido) {
        message.success(`"${candidato.alias}" fondeado y sentado en Asiento #${siguientePos}.`);
        await wallet.recargarSaldo();
      }
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleAbandonar = async (posicion: number) => {
    try {
      const res = await table.abandonarMesa(posicion);
      message.info(
        `Asiento #${posicion} retirado. Colchón liberado: $${Number(res.colchonLiberadoUsd).toFixed(2)} USD.`,
      );
      await wallet.recargarSaldo();
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleIniciarRonda = async () => {
    try {
      const res = await table.iniciarRonda();
      notificarResultado(res, "Ronda iniciada con barajado verificable SHA-256.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleRobarMazo = async () => {
    try {
      const res = await table.robarDelMazo();
      notificarResultado(res, "Carta robada del mazo.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleTomarDescarte = async () => {
    try {
      const res = await table.tomarDescarte();
      notificarResultado(res, "Carta tomada del pozo de descarte.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleJalarRetrato = async () => {
    try {
      const res = await table.jalarRetrato();
      notificarResultado(res, "¡Retrato jalado! Ahora descarta una carta o declara cierre.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleDescartar = async (codigo: string) => {
    try {
      const res = await table.descartar(codigo);
      notificarResultado(res, "Carta descartada. Turno avanzado.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleReclamarCondicion = async (condicion: CodigoCondicion, cartas: string[]) => {
    try {
      const res = await table.reclamarCondicion(condicion, cartas);
      notificarResultado(res, `Condición ${condicion} adjudicada correctamente.`);
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleDeclararCierre = async (
    payload: Omit<DeclararCierreRequest, "posicion" | "versionTurno">,
  ) => {
    try {
      const res = await table.declararCierre(payload);
      notificarResultado(res, "¡Cierre de ronda declarado y validado por el motor!");
      await wallet.recargarSaldo();
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleUltimaOportunidad = async (robarYReemplazar: boolean, descarte: string | null) => {
    try {
      const res = await table.ultimaOportunidad(robarYReemplazar, descarte);
      notificarResultado(
        res,
        robarYReemplazar ? "Carta reemplazada en última oportunidad." : "Última oportunidad pasada.",
      );
      await wallet.recargarSaldo();
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleTimeout = async () => {
    try {
      const res = await table.procesarTimeout();
      notificarResultado(res, "Timeout de 15 s procesado por el servidor (RD-11 / RD-12).");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleDesconexion = async () => {
    if (!table.vista) return;
    try {
      const res = await table.procesarDesconexion(table.vista.posicionEnTurno);
      notificarResultado(res, "Desconexión procesada: turno cedido con robo obligatorio del mazo.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleRecomprar = async (posicion: number, idJugador: string) => {
    try {
      const res = await table.recomprar(posicion, idJugador);
      if (res.aceptada) {
        message.success(
          `Recompra aceptada · Vida #${res.numeroVida} con puntaje heredado ${res.puntajeHeredado}.`,
        );
        await wallet.recargarSaldo();
      } else {
        message.warning(res.motivo ?? "No fue posible ejecutar la recompra.");
      }
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleRecargaExpress = async (posicion: number, montoUsd: number) => {
    try {
      const res = await wallet.recargarEnMesa(idPartida, posicion, montoUsd);
      if (res?.aceptada) {
        message.success(
          `Recarga express de $${montoUsd.toFixed(2)} aplicada (${res.recargasUsadas}/2 usadas).`,
        );
      } else {
        message.warning("Recarga express rechazada (verifica saldo disponible o límite de 2).");
      }
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const asientoVistaActual = table.partida?.asientos.find(
    (a) => a.posicion === table.vista?.posicionSolicitante,
  );

  const esMiTurno = Boolean(
    table.vista &&
      table.vista.fase === "EN_JUEGO" &&
      table.vista.posicionEnTurno === table.vista.posicionSolicitante,
  );

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <AppHeader
        perfil={session.perfilActivo}
        saldo={wallet.saldo}
        cargandoSaldo={wallet.cargando}
        onFondearRapido={() => void handleFondearRapido()}
        mostrarBotonLobby
      />

      <Content style={{ padding: "20px 24px", maxWidth: 1440, width: "100%", margin: "0 auto" }}>
        {table.cargandoInicial ? (
          <Skeleton active paragraph={{ rows: 10 }} />
        ) : table.errorCarga || !table.partida ? (
          <Alert
            type="error"
            showIcon
            message="No fue posible cargar la mesa"
            description={table.errorCarga ?? "Partida no encontrada."}
            action={
              <Space>
                <Button onClick={() => void table.sincronizar()}>Reintentar</Button>
                <Button type="primary" onClick={() => router.push("/")}>
                  Volver al Lobby
                </Button>
              </Space>
            }
          />
        ) : (
          <Space direction="vertical" style={{ width: "100%" }} size="middle">
            {/* Barra de identificación de mesa */}
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                flexWrap: "wrap",
                gap: 10,
              }}
            >
              <Space wrap>
                <Tag color="teal" style={{ fontSize: 13, padding: "2px 8px" }}>
                  {table.partida.tipoMesa.nombre}
                </Tag>
                <Tag color={table.partida.estado === "FINALIZADA" ? "purple" : "green"}>
                  Estado: {table.partida.estado}
                </Tag>
                <Text type="secondary" style={{ fontSize: 12 }}>
                  ID Partida:
                </Text>
                <Text code copyable={{ icon: <CopyOutlined /> }}>
                  {table.partida.idPartida}
                </Text>
              </Space>

              <Button
                size="small"
                icon={<ReloadOutlined />}
                loading={table.ocupado}
                onClick={() => void table.sincronizar()}
              >
                Sincronizar estado
              </Button>
            </div>

            <Row gutter={[16, 16]} align="top">
              <Col xs={24} xl={17}>
                <Space direction="vertical" style={{ width: "100%" }} size="middle">
                  {!table.vista ? (
                    <WaitingRoomPanel
                      partida={table.partida}
                      perfilActivo={session.perfilActivo}
                      saldoDisponible={Number(wallet.saldo.disponible)}
                      ocupado={table.ocupado}
                      onUnirse={handleUnirse}
                      onAbandonar={handleAbandonar}
                      onAgregarJugadorDemo={handleAgregarDemo}
                      onIniciarRonda={handleIniciarRonda}
                    />
                  ) : (
                    <>
                      <TableSeatRing
                        partida={table.partida}
                        vista={table.vista}
                        segundosRestantes={table.segundosRestantes}
                        ocupado={table.ocupado}
                        puedeRobarMazo={esMiTurno && !table.vista.haRobadoEnTurno}
                        puedeTomarDescarte={
                          esMiTurno &&
                          !table.vista.haRobadoEnTurno &&
                          !table.vista.roboObligatorioDelMazo &&
                          Boolean(table.vista.cartaTopeDescarte)
                        }
                        puedeJalarRetrato={
                          esMiTurno &&
                          !table.vista.haRobadoEnTurno &&
                          table.vista.retratoDisponibleParaJale
                        }
                        onRobarMazo={handleRobarMazo}
                        onTomarDescarte={handleTomarDescarte}
                        onJalarRetrato={handleJalarRetrato}
                        onCambiarPerspectivaAsiento={(pos) => {
                          table.seleccionarAsientoObservado(pos);
                          setCartaSeleccionada(null);
                        }}
                      />

                      <TurnActionBar
                        partida={table.partida}
                        vista={table.vista}
                        cartaSeleccionada={cartaSeleccionada}
                        ocupado={table.ocupado}
                        onRobarMazo={handleRobarMazo}
                        onTomarDescarte={handleTomarDescarte}
                        onJalarRetrato={handleJalarRetrato}
                        onDescartar={handleDescartar}
                        onAbrirCondiciones={() => setModalCondicionAbierto(true)}
                        onAbrirCierre={() => setModalCierreAbierto(true)}
                        onUltimaOportunidad={handleUltimaOportunidad}
                        onSimularTimeout={handleTimeout}
                        onSimularDesconexion={handleDesconexion}
                        onIniciarSiguienteRonda={handleIniciarRonda}
                      />

                      <PlayerHandPanel
                        posicion={table.vista.posicionSolicitante}
                        alias={asientoVistaActual?.alias ?? `Asiento #${table.vista.posicionSolicitante}`}
                        cartas={table.vista.misCartas}
                        codigoRetrato={table.vista.codigoRetrato}
                        cartaSeleccionada={cartaSeleccionada}
                        onSeleccionarCarta={setCartaSeleccionada}
                      />
                    </>
                  )}
                </Space>
              </Col>

              <Col xs={24} xl={7}>
                <ScoringAndWalletSidebar
                  partida={table.partida}
                  vista={table.vista}
                  clasificacion={table.clasificacion}
                  perfilActivo={session.perfilActivo}
                  asientoActivo={table.asientoDelJugador}
                  saldo={wallet.saldo}
                  estadoWs={table.estadoWs}
                  ocupado={table.ocupado}
                  onRecomprar={handleRecomprar}
                  onRecargaExpress={handleRecargaExpress}
                  onAbandonarMesa={handleAbandonar}
                />
              </Col>
            </Row>
          </Space>
        )}

        {table.partida && table.vista && (
          <>
            <CloseDeclarationModal
              key={modalCierreAbierto ? `cierre-${table.vista.versionTurno}` : "cierre-cerrado"}
              open={modalCierreAbierto}
              partida={table.partida}
              vista={table.vista}
              ocupado={table.ocupado}
              onCancel={() => setModalCierreAbierto(false)}
              onConfirmarCierre={handleDeclararCierre}
            />
            <ConditionClaimModal
              key={modalCondicionAbierto ? `cond-${table.vista.versionTurno}` : "cond-cerrado"}
              open={modalCondicionAbierto}
              vista={table.vista}
              ocupado={table.ocupado}
              onCancel={() => setModalCondicionAbierto(false)}
              onReclamar={handleReclamarCondicion}
            />
          </>
        )}
      </Content>
    </Layout>
  );
}
