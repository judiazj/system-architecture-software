"use client";

import {
  ClockCircleOutlined,
  EyeOutlined,
  FireOutlined,
  LockOutlined,
  SafetyOutlined,
  WarningOutlined,
} from "@ant-design/icons";
import { Badge, Card, Col, Progress, Row, Select, Space, Tag, Tooltip, Typography } from "antd";
import { PlayingCard } from "@/components/cards/PlayingCard";
import type { AsientoVista, PartidaVista, VistaPrivadaMesa } from "@/types";

const { Text } = Typography;

interface TableSeatRingProps {
  readonly partida: PartidaVista;
  readonly vista: VistaPrivadaMesa;
  readonly segundosRestantes: number;
  readonly ocupado: boolean;
  readonly puedeRobarMazo: boolean;
  readonly puedeTomarDescarte: boolean;
  readonly puedeJalarRetrato: boolean;
  readonly onRobarMazo: () => Promise<void>;
  readonly onTomarDescarte: () => Promise<void>;
  readonly onJalarRetrato: () => Promise<void>;
  readonly onCambiarPerspectivaAsiento: (posicion: number) => void;
}

function colorEstadoAsiento(estado: AsientoVista["estado"]): string {
  switch (estado) {
    case "ACTIVO":
      return "green";
    case "ELIMINADO":
      return "volcano";
    case "EXPULSADO":
      return "red";
    case "DESCONECTADO":
      return "orange";
    default:
      return "default";
  }
}

export function TableSeatRing({
  partida,
  vista,
  segundosRestantes,
  ocupado,
  puedeRobarMazo,
  puedeTomarDescarte,
  puedeJalarRetrato,
  onRobarMazo,
  onTomarDescarte,
  onJalarRetrato,
  onCambiarPerspectivaAsiento,
}: TableSeatRingProps) {
  const porcentajeTiempo = Math.round((segundosRestantes / 15) * 100);

  return (
    <Card
      style={{
        background: "linear-gradient(160deg, #0b3b34 0%, #0f4c43 55%, #082f2a 100%)",
        border: "1px solid #115e59",
      }}
      styles={{ body: { padding: 20 } }}
    >
      {/* Cabecera de la ronda */}
      <Row justify="space-between" align="middle" gutter={[12, 12]} style={{ marginBottom: 16 }}>
        <Col>
          <Space wrap>
            <Tag color="gold" style={{ fontWeight: 700, fontSize: 13 }}>
              Ronda #{vista.numeroRonda}
            </Tag>
            <Tag color={vista.fase === "EN_JUEGO" ? "green" : vista.fase === "ULTIMA_OPORTUNIDAD" ? "orange" : "blue"}>
              Fase: {vista.fase.replace("_", " ")}
            </Tag>
            <Tag color="cyan">Versión turno: v{vista.versionTurno}</Tag>
            {vista.roboObligatorioDelMazo && (
              <Tag icon={<WarningOutlined />} color="warning">
                Robo obligatorio del mazo (RD-11/RD-13)
              </Tag>
            )}
          </Space>
        </Col>
        <Col>
          <Space wrap>
            <Tooltip title="Cada asiento solo consulta su propia vista privada (ESC-06). Útil para pruebas locales en un solo navegador.">
              <Space size={6}>
                <EyeOutlined style={{ color: "#99f6e4" }} />
                <Text style={{ color: "#ccfbf1", fontSize: 12 }}>Perspectiva:</Text>
                <Select
                  size="small"
                  style={{ width: 175 }}
                  value={vista.posicionSolicitante}
                  onChange={onCambiarPerspectivaAsiento}
                  options={partida.asientos.map((a) => ({
                    value: a.posicion,
                    label: `Asiento #${a.posicion} · ${a.alias}`,
                  }))}
                />
              </Space>
            </Tooltip>
          </Space>
        </Col>
      </Row>

      {/* Asientos alrededor de la mesa */}
      <Row gutter={[12, 12]} style={{ marginBottom: 20 }}>
        {partida.asientos.map((asiento) => {
          const enTurno = vista.posicionEnTurno === asiento.posicion && vista.fase !== "CERRADA";
          const esObservado = vista.posicionSolicitante === asiento.posicion;
          const cartasEnMano = vista.tamanoManoPorAsiento[String(asiento.posicion)] ?? 0;
          const tokens = vista.tokensEnRonda[String(asiento.posicion)] ?? 0;

          return (
            <Col key={asiento.posicion} xs={12} sm={8} lg={4}>
              <Badge.Ribbon
                text={enTurno ? "EN TURNO" : esObservado ? "TU VISTA" : ""}
                color={enTurno ? "gold" : "cyan"}
                style={{ display: enTurno || esObservado ? "block" : "none" }}
              >
                <div
                  style={{
                    background: enTurno ? "rgba(254, 243, 199, 0.16)" : "rgba(255,255,255,0.08)",
                    border: enTurno
                      ? "1.5px solid #f59e0b"
                      : esObservado
                        ? "1.5px solid #2dd4bf"
                        : "1px solid rgba(255,255,255,0.16)",
                    borderRadius: 12,
                    padding: "10px 12px",
                    color: "#ffffff",
                  }}
                >
                  <div style={{ fontWeight: 700, fontSize: 13 }}>
                    #{asiento.posicion} {asiento.alias}
                  </div>
                  <Space size={4} wrap style={{ marginTop: 6 }}>
                    <Tag color={colorEstadoAsiento(asiento.estado)} style={{ margin: 0, fontSize: 11 }}>
                      {asiento.estado}
                    </Tag>
                    <Tag color="geekblue" style={{ margin: 0, fontSize: 11 }}>
                      {cartasEnMano} cartas
                    </Tag>
                    <Tag color="gold" style={{ margin: 0, fontSize: 11 }}>
                      {tokens} tok
                    </Tag>
                  </Space>
                  {asiento.timeouts > 0 && (
                    <div style={{ marginTop: 4, fontSize: 11, color: "#fca5a5" }}>
                      Timeouts: {asiento.timeouts}/2
                    </div>
                  )}
                  {enTurno && (
                    <div style={{ marginTop: 6 }}>
                      <Progress
                        percent={porcentajeTiempo}
                        size="small"
                        showInfo={false}
                        strokeColor={segundosRestantes <= 5 ? "#ef4444" : "#f59e0b"}
                        railColor="rgba(255,255,255,0.2)"
                      />
                      <Text style={{ color: "#fde68a", fontSize: 11 }}>
                        <ClockCircleOutlined /> {segundosRestantes}s restantes
                      </Text>
                    </div>
                  )}
                </div>
              </Badge.Ribbon>
            </Col>
          );
        })}
      </Row>

      {/* Centro de la mesa: Mazo, Pozo de Descarte y Retrato */}
      <Row gutter={[16, 16]} justify="center" align="middle">
        <Col xs={24} md={8}>
          <div
            style={{
              background: "rgba(0,0,0,0.22)",
              borderRadius: 14,
              padding: 16,
              display: "flex",
              flexDirection: "column",
              alignItems: "center",
              gap: 10,
            }}
          >
            <Text style={{ color: "#99f6e4", fontWeight: 600, fontSize: 12 }}>
              MAZO ({vista.cartasRestantesMazo} cartas)
            </Text>
            <button
              type="button"
              disabled={!puedeRobarMazo || ocupado}
              onClick={() => void onRobarMazo()}
              style={{
                width: 92,
                height: 132,
                borderRadius: 10,
                border: puedeRobarMazo ? "2px solid #2dd4bf" : "1.5px solid rgba(255,255,255,0.25)",
                background:
                  "repeating-linear-gradient(135deg, #115e59, #115e59 8px, #0f766e 8px, #0f766e 16px)",
                color: "#fff",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                justifyContent: "center",
                cursor: puedeRobarMazo && !ocupado ? "pointer" : "default",
                opacity: puedeRobarMazo ? 1 : 0.72,
                boxShadow: puedeRobarMazo ? "0 0 18px rgba(45,212,191,0.45)" : "none",
              }}
            >
              <span style={{ fontSize: 22, fontWeight: 800 }}>{vista.cartasRestantesMazo}</span>
              <span style={{ fontSize: 11 }}>{puedeRobarMazo ? "Robar" : "Mazo"}</span>
            </button>
          </div>
        </Col>

        <Col xs={24} md={8}>
          <div
            style={{
              background: "rgba(0,0,0,0.22)",
              borderRadius: 14,
              padding: 16,
              display: "flex",
              flexDirection: "column",
              alignItems: "center",
              gap: 10,
            }}
          >
            <Space size={4}>
              <Text style={{ color: "#99f6e4", fontWeight: 600, fontSize: 12 }}>
                POZO DE DESCARTE
              </Text>
              {vista.roboObligatorioDelMazo && (
                <Tooltip title="Bloqueado por timeout o desconexión previa (RD-11 / RD-13)">
                  <LockOutlined style={{ color: "#fbbf24" }} />
                </Tooltip>
              )}
            </Space>
            {vista.cartaTopeDescarte ? (
              <PlayingCard
                codigo={vista.cartaTopeDescarte}
                codigoRetrato={vista.codigoRetrato}
                size="lg"
                etiquetaSuperior={puedeTomarDescarte ? "TOMAR" : undefined}
                deshabilitada={!puedeTomarDescarte || ocupado}
                onClick={puedeTomarDescarte ? () => void onTomarDescarte() : undefined}
              />
            ) : (
              <div
                style={{
                  width: 92,
                  height: 132,
                  borderRadius: 10,
                  border: "1.5px dashed rgba(255,255,255,0.3)",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  color: "rgba(255,255,255,0.55)",
                  fontSize: 12,
                }}
              >
                Vacío
              </div>
            )}
          </div>
        </Col>

        <Col xs={24} md={8}>
          <div
            style={{
              background: "rgba(0,0,0,0.22)",
              borderRadius: 14,
              padding: 16,
              display: "flex",
              flexDirection: "column",
              alignItems: "center",
              gap: 10,
            }}
          >
            <Space size={4}>
              <FireOutlined style={{ color: "#fbbf24" }} />
              <Text style={{ color: "#fde68a", fontWeight: 600, fontSize: 12 }}>
                RETRATO (Su gemela es comodín)
              </Text>
            </Space>
            <PlayingCard
              codigo={vista.codigoRetrato}
              size="lg"
              etiquetaSuperior={
                vista.retratoDisponibleParaJale
                  ? puedeJalarRetrato
                    ? "JALAR"
                    : "RETRATO"
                  : "JALADO"
              }
              deshabilitada={!puedeJalarRetrato || ocupado}
              onClick={puedeJalarRetrato ? () => void onJalarRetrato() : undefined}
            />
          </div>
        </Col>
      </Row>

      {/* Compromiso criptográfico del barajado (ADR-08) */}
      <div
        style={{
          marginTop: 16,
          paddingTop: 10,
          borderTop: "1px solid rgba(255,255,255,0.12)",
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          flexWrap: "wrap",
          gap: 8,
        }}
      >
        <Space size={6}>
          <SafetyOutlined style={{ color: "#5eead4" }} />
          <Text style={{ color: "rgba(255,255,255,0.8)", fontSize: 11 }}>
            Compromiso SHA-256 del barajado (ADR-08):
          </Text>
          <Text
            code
            copyable
            style={{ color: "#99f6e4", background: "rgba(0,0,0,0.3)", fontSize: 11 }}
          >
            {vista.compromisoHash}
          </Text>
        </Space>
      </div>
    </Card>
  );
}
