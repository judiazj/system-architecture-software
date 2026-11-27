"use client";

import {
  CrownOutlined,
  PlayCircleOutlined,
  SafetyCertificateOutlined,
  TrophyOutlined,
} from "@ant-design/icons";
import { Button, Card, Col, Descriptions, Empty, Row, Skeleton, Space, Tag, Typography } from "antd";
import type { TipoMesaVista } from "@/types";

const { Text } = Typography;

interface TableCatalogGridProps {
  readonly tiposMesa: readonly TipoMesaVista[];
  readonly cargando: boolean;
  readonly creandoCodigo: string | null;
  readonly saldoDisponible: number;
  readonly onCrearPartida: (tipo: TipoMesaVista) => Promise<void>;
}

export function TableCatalogGrid({
  tiposMesa,
  cargando,
  creandoCodigo,
  saldoDisponible,
  onCrearPartida,
}: TableCatalogGridProps) {
  if (cargando) {
    return (
      <Row gutter={[16, 16]}>
        {[1, 2, 3, 4].map((k) => (
          <Col key={k} xs={24} md={12} xl={6}>
            <Card>
              <Skeleton active paragraph={{ rows: 5 }} />
            </Card>
          </Col>
        ))}
      </Row>
    );
  }

  if (tiposMesa.length === 0) {
    return (
      <Card>
        <Empty description="No se encontraron tipos de mesa activos en el servidor." />
      </Card>
    );
  }

  return (
    <Row gutter={[16, 16]}>
      {tiposMesa.map((tipo) => {
        const esApuntado = tipo.modalidad === "APUNTADO";
        const garantiaTotal = Number(tipo.entradaUsd) + Number(tipo.colchonUsd);
        const alcanzaSaldo = saldoDisponible >= garantiaTotal;

        return (
          <Col key={tipo.codigo} xs={24} md={12} xl={6}>
            <Card
              hoverable
              style={{
                height: "100%",
                display: "flex",
                flexDirection: "column",
                borderTop: esApuntado ? "4px solid #d97706" : "4px solid #0f766e",
              }}
              styles={{
                body: { display: "flex", flexDirection: "column", flex: 1, gap: 12 },
              }}
              title={
                <Space>
                  {esApuntado ? (
                    <TrophyOutlined style={{ color: "#d97706" }} />
                  ) : (
                    <CrownOutlined style={{ color: "#0f766e" }} />
                  )}
                  <span>{tipo.nombre}</span>
                </Space>
              }
              extra={
                <Tag color={esApuntado ? "gold" : "teal"}>
                  {esApuntado ? `Apuntado ${tipo.limitePuntos}` : "Clásica"}
                </Tag>
              }
            >
              <Descriptions size="small" column={1} bordered>
                <Descriptions.Item label="Código">{tipo.codigo}</Descriptions.Item>
                <Descriptions.Item label="Entrada">
                  <Text strong>${Number(tipo.entradaUsd).toFixed(2)} USD</Text>
                </Descriptions.Item>
                <Descriptions.Item label="Valor Token">
                  ${Number(tipo.valorTokenUsd).toFixed(2)} USD
                </Descriptions.Item>
                <Descriptions.Item label={`Colchón (${tipo.rondasColchon}r)`}>
                  ${Number(tipo.colchonUsd).toFixed(2)} USD
                </Descriptions.Item>
                <Descriptions.Item label="Umbral sobrante">
                  ≤ {tipo.umbralSobrante} pts
                </Descriptions.Item>
              </Descriptions>

              <div style={{ marginTop: "auto" }}>
                <Space direction="vertical" style={{ width: "100%" }} size={6}>
                  <Text type={alcanzaSaldo ? "success" : "warning"} style={{ fontSize: 12 }}>
                    <SafetyCertificateOutlined /> Garantía requerida para sentarse: $
                    {garantiaTotal.toFixed(2)} USD
                  </Text>
                  <Button
                    type="primary"
                    block
                    icon={<PlayCircleOutlined />}
                    loading={creandoCodigo === tipo.codigo}
                    onClick={() => void onCrearPartida(tipo)}
                  >
                    Crear Sala {tipo.modalidad === "APUNTADO" ? `(${tipo.limitePuntos})` : "Normal"}
                  </Button>
                </Space>
              </div>
            </Card>
          </Col>
        );
      })}
    </Row>
  );
}
