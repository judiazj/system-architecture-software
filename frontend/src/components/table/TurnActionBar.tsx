"use client";

import {
  CheckSquareOutlined,
  ClockCircleOutlined,
  DisconnectOutlined,
  DownloadOutlined,
  FireOutlined,
  PlayCircleOutlined,
  SendOutlined,
  StarOutlined,
  SwapOutlined,
} from "@ant-design/icons";
import { Alert, Button, Card, Space, Tooltip, Typography } from "antd";
import { formatearCartaLegible } from "@/lib/domain/cardParser";
import type { PartidaVista, VistaPrivadaMesa } from "@/types";

const { Text } = Typography;

interface TurnActionBarProps {
  readonly partida: PartidaVista;
  readonly vista: VistaPrivadaMesa;
  readonly cartaSeleccionada: string | null;
  readonly ocupado: boolean;
  readonly onRobarMazo: () => Promise<void>;
  readonly onTomarDescarte: () => Promise<void>;
  readonly onJalarRetrato: () => Promise<void>;
  readonly onDescartar: (codigo: string) => Promise<void>;
  readonly onAbrirCondiciones: () => void;
  readonly onAbrirCierre: () => void;
  readonly onUltimaOportunidad: (robarYReemplazar: boolean, descarte: string | null) => Promise<void>;
  readonly onSimularTimeout: () => Promise<void>;
  readonly onSimularDesconexion: () => Promise<void>;
  readonly onIniciarSiguienteRonda: () => Promise<void>;
}

export function TurnActionBar({
  partida,
  vista,
  cartaSeleccionada,
  ocupado,
  onRobarMazo,
  onTomarDescarte,
  onJalarRetrato,
  onDescartar,
  onAbrirCondiciones,
  onAbrirCierre,
  onUltimaOportunidad,
  onSimularTimeout,
  onSimularDesconexion,
  onIniciarSiguienteRonda,
}: TurnActionBarProps) {
  const esMiTurno = vista.posicionEnTurno === vista.posicionSolicitante;
  const turnoAlias =
    partida.asientos.find((a) => a.posicion === vista.posicionEnTurno)?.alias ??
    `Asiento #${vista.posicionEnTurno}`;

  if (vista.fase === "CERRADA") {
    const finalizada = partida.estado === "FINALIZADA";
    return (
      <Card>
        <Space orientation="vertical" style={{ width: "100%" }} size="middle">
          <Alert
            type="success"
            showIcon
            title={
              finalizada
                ? "Partida finalizada · Liquidación por pares y pago de bolsa (menos 5% rake) completados"
                : `Ronda #${vista.numeroRonda} cerrada y liquidada`
            }
            description={
              finalizada
                ? "Revisa la pestaña de Clasificación y Billetera para ver el saldo final y los resultados."
                : "En modalidad Apuntado, revisa eliminaciones o recompras disponibles y luego inicia la siguiente ronda."
            }
          />
          {!finalizada && (
            <Button
              type="primary"
              size="large"
              icon={<PlayCircleOutlined />}
              loading={ocupado}
              onClick={() => void onIniciarSiguienteRonda()}
            >
              Iniciar Ronda #{vista.numeroRonda + 1}
            </Button>
          )}
        </Space>
      </Card>
    );
  }

  if (vista.fase === "ULTIMA_OPORTUNIDAD") {
    return (
      <Card
        title="Fase de Última Oportunidad (Apuntado · RD-22)"
        style={{ borderColor: "#f59e0b" }}
      >
        <Space orientation="vertical" style={{ width: "100%" }} size="middle">
          <Alert
            type="warning"
            showIcon
            title={
              esMiTurno
                ? "Es tu última oportunidad: puedes robar 1 carta del mazo y descartar una de tu mano para reducir tu puntaje, o pasar."
                : `Esperando decisión de última oportunidad de ${turnoAlias} (Asiento #${vista.posicionEnTurno}).`
            }
          />
          {esMiTurno && (
            <Space wrap>
              <Button
                type="primary"
                icon={<SwapOutlined />}
                disabled={!cartaSeleccionada || ocupado}
                loading={ocupado}
                onClick={() => void onUltimaOportunidad(true, cartaSeleccionada)}
              >
                {cartaSeleccionada
                  ? `Robar del mazo y reemplazar ${formatearCartaLegible(cartaSeleccionada)}`
                  : "Selecciona 1 carta para reemplazar"}
              </Button>
              <Button
                disabled={ocupado}
                loading={ocupado}
                onClick={() => void onUltimaOportunidad(false, null)}
              >
                Pasar (mantener mano actual)
              </Button>
            </Space>
          )}
        </Space>
      </Card>
    );
  }

  const puedeRobarMazo = esMiTurno && !vista.haRobadoEnTurno;
  const puedeTomarDescarte =
    esMiTurno &&
    !vista.haRobadoEnTurno &&
    !vista.roboObligatorioDelMazo &&
    Boolean(vista.cartaTopeDescarte);
  const puedeJalar = esMiTurno && !vista.haRobadoEnTurno && vista.retratoDisponibleParaJale;
  const puedeDescartarOCerrar = esMiTurno && vista.haRobadoEnTurno;

  return (
    <Card size="small">
      <Space orientation="vertical" style={{ width: "100%" }} size="small">
        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            flexWrap: "wrap",
            gap: 8,
          }}
        >
          <Text strong>
            {esMiTurno
              ? vista.haRobadoEnTurno
                ? "Tu turno (11 cartas): selecciona 1 carta para descartar o declara cierre."
                : "Tu turno (10 cartas): roba del mazo, toma el descarte o jala el Retrato."
              : `Turno actual: ${turnoAlias} (Asiento #${vista.posicionEnTurno})`}
          </Text>

          <Space size="small" wrap>
            <Tooltip title="Dispara POST /timeout en el servidor para validar RD-11 y RD-12 (expulsión al 2.º timeout)">
              <Button
                size="small"
                icon={<ClockCircleOutlined />}
                disabled={ocupado}
                onClick={() => void onSimularTimeout()}
              >
                Procesar timeout
              </Button>
            </Tooltip>
            <Tooltip title="Simula desconexión del asiento en turno (RD-13: obliga robo del mazo y cuenta timeout)">
              <Button
                size="small"
                danger
                icon={<DisconnectOutlined />}
                disabled={ocupado}
                onClick={() => void onSimularDesconexion()}
              >
                Desconexión
              </Button>
            </Tooltip>
          </Space>
        </div>

        <Space wrap>
          <Button
            type={puedeRobarMazo ? "primary" : "default"}
            icon={<DownloadOutlined />}
            disabled={!puedeRobarMazo || ocupado}
            loading={ocupado}
            onClick={() => void onRobarMazo()}
          >
            Robar del Mazo
          </Button>

          <Tooltip
            title={
              vista.roboObligatorioDelMazo
                ? "Bloqueado por timeout o desconexión anterior (RD-11 / RD-13)"
                : !vista.cartaTopeDescarte
                  ? "No hay carta en el pozo de descarte"
                  : "Tomar la carta superior del pozo de descarte (RD-09)"
            }
          >
            <Button
              icon={<SwapOutlined />}
              disabled={!puedeTomarDescarte || ocupado}
              loading={ocupado}
              onClick={() => void onTomarDescarte()}
            >
              Tomar Descarte
              {vista.cartaTopeDescarte ? ` (${formatearCartaLegible(vista.cartaTopeDescarte)})` : ""}
            </Button>
          </Tooltip>

          <Tooltip title="Solo válido con 9 cartas de la misma pinta del Retrato (RD-10)">
            <Button
              icon={<FireOutlined />}
              disabled={!puedeJalar || ocupado}
              loading={ocupado}
              onClick={() => void onJalarRetrato()}
            >
              Jalar Retrato
            </Button>
          </Tooltip>

          <Button
            type={puedeDescartarOCerrar && cartaSeleccionada ? "primary" : "default"}
            icon={<SendOutlined />}
            disabled={!puedeDescartarOCerrar || !cartaSeleccionada || ocupado}
            loading={ocupado}
            onClick={() => {
              if (cartaSeleccionada) void onDescartar(cartaSeleccionada);
            }}
          >
            {cartaSeleccionada
              ? `Descartar ${formatearCartaLegible(cartaSeleccionada)}`
              : "Descartar seleccionada"}
          </Button>

          <Button
            icon={<StarOutlined />}
            disabled={!esMiTurno || ocupado}
            onClick={onAbrirCondiciones}
          >
            Reclamar Condición
          </Button>

          <Button
            type="primary"
            style={
              puedeDescartarOCerrar
                ? { background: "#d97706", borderColor: "#d97706" }
                : undefined
            }
            icon={<CheckSquareOutlined />}
            disabled={!puedeDescartarOCerrar || ocupado}
            onClick={onAbrirCierre}
          >
            Declarar Cierre (Tocar / Ganar)
          </Button>
        </Space>
      </Space>
    </Card>
  );
}
