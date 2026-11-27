"use client";

import { ApiOutlined, CheckCircleOutlined, ClusterOutlined } from "@ant-design/icons";
import { Card, Space, Tag, Typography } from "antd";

const { Text } = Typography;

interface MicrokernelBadgePanelProps {
  readonly modalidades: readonly string[];
  readonly cargando: boolean;
}

export function MicrokernelBadgePanel({ modalidades, cargando }: MicrokernelBadgePanelProps) {
  return (
    <Card size="small" style={{ background: "#f8fafc" }}>
      <Space wrap align="center" style={{ width: "100%", justifyContent: "space-between" }}>
        <Space wrap>
          <ClusterOutlined style={{ color: "#0f766e", fontSize: 16 }} />
          <Text strong>Microkernel SPI de Reglas (ADR-02 / ADR-11):</Text>
          {cargando ? (
            <Tag>Consultando plug-ins...</Tag>
          ) : modalidades.length > 0 ? (
            modalidades.map((mod) => (
              <Tag key={mod} icon={<CheckCircleOutlined />} color="processing">
                Plug-in {mod}
              </Tag>
            ))
          ) : (
            <Tag color="warning">Sin respuesta del servidor</Tag>
          )}
        </Space>
        <Space>
          <ApiOutlined style={{ color: "#64748b" }} />
          <Text type="secondary" style={{ fontSize: 12 }}>
            Validación 100% autoritativa en servidor · Cero duplicación de reglas en cliente
          </Text>
        </Space>
      </Space>
    </Card>
  );
}
