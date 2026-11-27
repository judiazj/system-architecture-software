"use client";

import { useState } from "react";
import {
  DollarOutlined,
  LogoutOutlined,
  RedoOutlined,
  StarOutlined,
  TrophyOutlined,
  WalletOutlined,
  WifiOutlined,
} from "@ant-design/icons";
import {
  Button,
  Card,
  Empty,
  InputNumber,
  Popconfirm,
  Progress,
  Space,
  Statistic,
  Table,
  Tabs,
  Tag,
  Typography,
} from "antd";
import { buscarCondicionMeta } from "@/lib/domain/condicionesCatalog";
import type { EstadoConexionWs } from "@/lib/realtime/stompMesaClient";
import type {
  AsientoVista,
  PartidaVista,
  PerfilJugador,
  SaldoVista,
  VidaClasificacionVista,
  VistaPrivadaMesa,
} from "@/types";

const { Text } = Typography;

interface ScoringAndWalletSidebarProps {
  readonly partida: PartidaVista;
  readonly vista: VistaPrivadaMesa | null;
  readonly clasificacion: readonly VidaClasificacionVista[];
  readonly perfilActivo: PerfilJugador;
  readonly asientoActivo: AsientoVista | null;
  readonly saldo: SaldoVista;
  readonly estadoWs: EstadoConexionWs;
  readonly ocupado: boolean;
  readonly onRecomprar: (posicion: number, idJugador: string) => Promise<void>;
  readonly onRecargaExpress: (posicion: number, montoUsd: number) => Promise<void>;
  readonly onAbandonarMesa: (posicion: number) => Promise<void>;
}

export function ScoringAndWalletSidebar({
  partida,
  vista,
  clasificacion,
  perfilActivo,
  asientoActivo,
  saldo,
  estadoWs,
  ocupado,
  onRecomprar,
  onRecargaExpress,
  onAbandonarMesa,
}: ScoringAndWalletSidebarProps) {
  const [montoRecarga, setMontoRecarga] = useState<number>(20);
  const esApuntado = partida.tipoMesa.limitePuntos !== null;
  const limite = partida.tipoMesa.limitePuntos ?? 101;
  const aliasPorPos = new Map(partida.asientos.map((a) => [a.posicion, a]));

  const colorWs =
    estadoWs === "CONECTADO" ? "green" : estadoWs === "CONECTANDO" ? "processing" : "default";

  const filasTokens = partida.asientos.map((a) => ({
    key: a.posicion,
    posicion: a.posicion,
    alias: a.alias,
    tokens: vista?.tokensEnRonda[String(a.posicion)] ?? 0,
  }));

  const condicionesAdjudicadas = Object.entries(vista?.condicionesAdjudicadas ?? {});

  return (
    <Card
      size="small"
      title={
        <Space style={{ width: "100%", justifyContent: "space-between" }}>
          <span>Panel de Mesa</span>
          <Tag icon={<WifiOutlined />} color={colorWs} style={{ margin: 0 }}>
            STOMP: {estadoWs}
          </Tag>
        </Space>
      }
    >
      <Tabs
        size="small"
        items={[
          {
            key: "condiciones",
            label: (
              <span>
                <StarOutlined /> Condiciones
              </span>
            ),
            children: (
              <Space direction="vertical" style={{ width: "100%" }} size="middle">
                <Table
                  size="small"
                  pagination={false}
                  dataSource={filasTokens}
                  columns={[
                    {
                      title: "Asiento",
                      dataIndex: "alias",
                      render: (alias: string, row) => `#${row.posicion} ${alias}`,
                    },
                    {
                      title: "Tokens ronda",
                      dataIndex: "tokens",
                      align: "right",
                      render: (t: number) => <Tag color={t > 0 ? "gold" : "default"}>{t}</Tag>,
                    },
                  ]}
                />

                <div>
                  <Text strong style={{ display: "block", marginBottom: 6, fontSize: 12 }}>
                    Adjudicadas en ronda ({condicionesAdjudicadas.length}):
                  </Text>
                  {condicionesAdjudicadas.length === 0 ? (
                    <Empty
                      image={Empty.PRESENTED_IMAGE_SIMPLE}
                      description="Sin condiciones adjudicadas aún"
                    />
                  ) : (
                    <Space direction="vertical" style={{ width: "100%" }} size={6}>
                      {condicionesAdjudicadas.map(([codigo, pos]) => {
                        const meta = buscarCondicionMeta(codigo);
                        const asiento = aliasPorPos.get(pos);
                        return (
                          <div
                            key={codigo}
                            style={{
                              display: "flex",
                              justifyContent: "space-between",
                              alignItems: "center",
                              padding: "6px 8px",
                              borderRadius: 8,
                              background: "#f8fafc",
                              border: "1px solid #e2e8f0",
                            }}
                          >
                            <Text style={{ fontSize: 12 }}>{meta?.nombre ?? codigo}</Text>
                            <Tag color="gold" style={{ margin: 0 }}>
                              #{pos} {asiento?.alias ?? ""} (+{meta?.tokens ?? 1})
                            </Tag>
                          </div>
                        );
                      })}
                    </Space>
                  )}
                </div>
              </Space>
            ),
          },
          {
            key: "clasificacion",
            label: (
              <span>
                <TrophyOutlined /> Apuntado
              </span>
            ),
            children: !esApuntado ? (
              <Empty
                image={Empty.PRESENTED_IMAGE_SIMPLE}
                description="Esta mesa es Clásica (ronda única, sin acumulado)."
              />
            ) : (
              <Space direction="vertical" style={{ width: "100%" }} size="small">
                <Text type="secondary" style={{ fontSize: 12 }}>
                  Límite de eliminación: <strong>{limite} puntos</strong> · Recompras máx. 2 (50%
                  entrada = ${(Number(partida.tipoMesa.entradaUsd) / 2).toFixed(2)} USD).
                </Text>
                <Table
                  size="small"
                  pagination={false}
                  rowKey="posicion"
                  dataSource={[...clasificacion]}
                  locale={{ emptyText: "Inicia la ronda para inicializar vidas" }}
                  columns={[
                    {
                      title: "Jugador",
                      dataIndex: "posicion",
                      render: (pos: number, row) => (
                        <div>
                          <Text strong style={{ fontSize: 12 }}>
                            #{pos} {aliasPorPos.get(pos)?.alias ?? ""}
                          </Text>
                          <div style={{ fontSize: 11, color: "#64748b" }}>
                            Vida #{row.numeroVida} · Rec: {row.recomprasUsadas}/2
                          </div>
                        </div>
                      ),
                    },
                    {
                      title: "Puntos",
                      dataIndex: "acumulado",
                      render: (pts: number, row) => {
                        const pct = Math.min(100, Math.max(0, Math.round((pts / limite) * 100)));
                        return (
                          <div style={{ minWidth: 80 }}>
                            <Tag color={row.eliminado ? "red" : pts < 0 ? "green" : "blue"}>
                              {pts} / {limite}
                            </Tag>
                            <Progress
                              percent={pct}
                              size="small"
                              showInfo={false}
                              status={row.eliminado ? "exception" : "active"}
                            />
                          </div>
                        );
                      },
                    },
                    {
                      title: "Acción",
                      render: (_, row) => {
                        const asiento = aliasPorPos.get(row.posicion);
                        if (!row.eliminado || !asiento || row.recomprasUsadas >= 2) {
                          return (
                            <Tag color={row.eliminado ? "red" : "green"}>
                              {row.eliminado ? "Eliminado" : "Vivo"}
                            </Tag>
                          );
                        }
                        return (
                          <Button
                            size="small"
                            type="primary"
                            icon={<RedoOutlined />}
                            loading={ocupado}
                            onClick={() => void onRecomprar(row.posicion, asiento.idJugador)}
                          >
                            Recomprar
                          </Button>
                        );
                      },
                    },
                  ]}
                />
              </Space>
            ),
          },
          {
            key: "billetera",
            label: (
              <span>
                <WalletOutlined /> Billetera
              </span>
            ),
            children: (
              <Space direction="vertical" style={{ width: "100%" }} size="middle">
                <Card size="small" style={{ background: "#f8fafc" }}>
                  <Space direction="vertical" size={4} style={{ width: "100%" }}>
                    <Text type="secondary" style={{ fontSize: 12 }}>
                      Saldo de {perfilActivo.alias}
                    </Text>
                    <Space size="large">
                      <Statistic
                        title="Disponible"
                        value={Number(saldo.disponible)}
                        precision={2}
                        prefix="$"
                        valueStyle={{ fontSize: 16, color: "#15803d" }}
                      />
                      <Statistic
                        title="Congelado"
                        value={Number(saldo.congelado)}
                        precision={2}
                        prefix="$"
                        valueStyle={{ fontSize: 16, color: "#b45309" }}
                      />
                    </Space>
                  </Space>
                </Card>

                {esApuntado && asientoActivo && (
                  <Card size="small" title="Recarga Express en Mesa (RD-42)">
                    <Space direction="vertical" style={{ width: "100%" }} size="small">
                      <Text type="secondary" style={{ fontSize: 12 }}>
                        Transfiere desde tu saldo disponible al colchón (máximo 2 por Apuntado).
                      </Text>
                      <Space.Compact style={{ width: "100%" }}>
                        <InputNumber
                          min={1}
                          step={10}
                          prefix="$"
                          value={montoRecarga}
                          onChange={(v) => setMontoRecarga(Number(v ?? 0))}
                          style={{ width: "100%" }}
                        />
                        <Button
                          type="primary"
                          icon={<DollarOutlined />}
                          loading={ocupado}
                          onClick={() => void onRecargaExpress(asientoActivo.posicion, montoRecarga)}
                        >
                          Recargar
                        </Button>
                      </Space.Compact>
                    </Space>
                  </Card>
                )}

                {asientoActivo && (
                  <Popconfirm
                    title="¿Abandonar esta mesa?"
                    description="Se retirará tu asiento y el colchón no usado volverá a tu saldo disponible (RD-43)."
                    okText="Sí, abandonar"
                    cancelText="Cancelar"
                    onConfirm={() => void onAbandonarMesa(asientoActivo.posicion)}
                  >
                    <Button danger block icon={<LogoutOutlined />} loading={ocupado}>
                      Abandonar Asiento #{asientoActivo.posicion}
                    </Button>
                  </Popconfirm>
                )}
              </Space>
            ),
          },
        ]}
      />
    </Card>
  );
}
