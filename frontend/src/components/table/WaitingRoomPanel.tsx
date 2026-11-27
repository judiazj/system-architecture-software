"use client";

import {
  CheckCircleOutlined,
  PlayCircleOutlined,
  RobotOutlined,
  UserAddOutlined,
  UserDeleteOutlined,
} from "@ant-design/icons";
import { Alert, Button, Card, Col, Row, Space, Tag, Typography } from "antd";
import type { AsientoVista, PartidaVista, PerfilJugador } from "@/types";

const { Text, Title } = Typography;

const POSICIONES = [1, 2, 3, 4, 5, 6] as const;

interface WaitingRoomPanelProps {
  readonly partida: PartidaVista;
  readonly perfilActivo: PerfilJugador;
  readonly saldoDisponible: number;
  readonly ocupado: boolean;
  readonly onUnirse: (posicion: number) => Promise<void>;
  readonly onAbandonar: (posicion: number) => Promise<void>;
  readonly onAgregarJugadorDemo: () => Promise<void>;
  readonly onIniciarRonda: () => Promise<void>;
}

export function WaitingRoomPanel({
  partida,
  perfilActivo,
  saldoDisponible,
  ocupado,
  onUnirse,
  onAbandonar,
  onAgregarJugadorDemo,
  onIniciarRonda,
}: WaitingRoomPanelProps) {
  const asientosPorPos = new Map<number, AsientoVista>();
  partida.asientos.forEach((a) => asientosPorPos.set(a.posicion, a));

  const miAsiento = partida.asientos.find((a) => a.idJugador === perfilActivo.idJugador);
  const activos = partida.asientos.filter((a) => a.estado === "ACTIVO");
  const garantiaRequerida = Number(partida.tipoMesa.entradaUsd) + Number(partida.tipoMesa.colchonUsd);
  const puedeIniciar = activos.length >= 2;

  return (
    <Card
      title={
        <Space>
          <Title level={4} style={{ margin: 0 }}>
            Sala de Espera · {partida.tipoMesa.nombre}
          </Title>
          <Tag color={partida.modalidad === "APUNTADO" ? "gold" : "teal"}>
            {partida.modalidad === "APUNTADO"
              ? `Apuntado a ${partida.tipoMesa.limitePuntos}`
              : "Cierre Clásico 4-3-3"}
          </Tag>
        </Space>
      }
      extra={
        <Space wrap>
          <Button
            icon={<RobotOutlined />}
            disabled={ocupado || partida.asientos.length >= 6}
            onClick={() => void onAgregarJugadorDemo()}
          >
            Sentar jugador demo (auto-fondeo)
          </Button>
          <Button
            type="primary"
            size="large"
            icon={<PlayCircleOutlined />}
            disabled={!puedeIniciar}
            loading={ocupado}
            onClick={() => void onIniciarRonda()}
          >
            Iniciar Ronda ({activos.length}/6)
          </Button>
        </Space>
      }
    >
      <Space direction="vertical" style={{ width: "100%" }} size="middle">
        <Alert
          type={saldoDisponible >= garantiaRequerida || miAsiento ? "info" : "warning"}
          showIcon
          message={
            miAsiento
              ? `Estás sentado en el Asiento #${miAsiento.posicion}. Se requieren mínimo 2 jugadores activos para repartir cartas.`
              : `Unirse congela Entrada ($${Number(partida.tipoMesa.entradaUsd).toFixed(2)}) + Colchón ($${Number(partida.tipoMesa.colchonUsd).toFixed(2)}) = $${garantiaRequerida.toFixed(2)} USD (G1, RD-40).`
          }
          description={
            !miAsiento && saldoDisponible < garantiaRequerida
              ? `Tu saldo disponible actual es $${saldoDisponible.toFixed(2)} USD. Usa el botón "+$100 USD" arriba para acreditar saldo ficticio antes de sentarte.`
              : undefined
          }
        />

        <Row gutter={[14, 14]}>
          {POSICIONES.map((pos) => {
            const asiento = asientosPorPos.get(pos);
            const esMio = asiento?.idJugador === perfilActivo.idJugador;

            return (
              <Col key={pos} xs={24} sm={12} md={8}>
                <Card
                  size="small"
                  style={{
                    borderColor: esMio ? "#0f766e" : asiento ? "#94a3b8" : "#e2e8f0",
                    background: esMio ? "#f0fdfa" : asiento ? "#ffffff" : "#f8fafc",
                  }}
                >
                  <Space direction="vertical" style={{ width: "100%" }} size="small">
                    <Space style={{ width: "100%", justifyContent: "space-between" }}>
                      <Text strong>Asiento #{pos}</Text>
                      {asiento ? (
                        <Tag color={asiento.estado === "ACTIVO" ? "green" : "default"}>
                          {asiento.estado}
                        </Tag>
                      ) : (
                        <Tag>Disponible</Tag>
                      )}
                    </Space>

                    {asiento ? (
                      <>
                        <Space>
                          <CheckCircleOutlined style={{ color: "#15803d" }} />
                          <Text strong>{asiento.alias}</Text>
                          {esMio && <Tag color="cyan">Tú</Tag>}
                        </Space>
                        {esMio && (
                          <Button
                            danger
                            size="small"
                            icon={<UserDeleteOutlined />}
                            loading={ocupado}
                            onClick={() => void onAbandonar(pos)}
                          >
                            Abandonar y liberar colchón
                          </Button>
                        )}
                      </>
                    ) : (
                      <Button
                        type="dashed"
                        block
                        icon={<UserAddOutlined />}
                        disabled={Boolean(miAsiento) || ocupado}
                        onClick={() => void onUnirse(pos)}
                      >
                        Sentarme como {perfilActivo.alias}
                      </Button>
                    )}
                  </Space>
                </Card>
              </Col>
            );
          })}
        </Row>
      </Space>
    </Card>
  );
}
