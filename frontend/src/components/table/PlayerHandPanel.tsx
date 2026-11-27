"use client";

import { useMemo, useState } from "react";
import { LockOutlined, SortAscendingOutlined } from "@ant-design/icons";
import { Card, Segmented, Space, Tag, Typography } from "antd";
import { PlayingCard } from "@/components/cards/PlayingCard";
import {
  ordenarCodigosMano,
  parsearCarta,
  type CriterioOrdenMano,
} from "@/lib/domain/cardParser";

const { Text } = Typography;

interface PlayerHandPanelProps {
  readonly posicion: number;
  readonly alias: string;
  readonly cartas: readonly string[];
  readonly codigoRetrato: string;
  readonly cartaSeleccionada: string | null;
  readonly onSeleccionarCarta: (codigo: string | null) => void;
}

export function PlayerHandPanel({
  posicion,
  alias,
  cartas,
  codigoRetrato,
  cartaSeleccionada,
  onSeleccionarCarta,
}: PlayerHandPanelProps) {
  const [orden, setOrden] = useState<CriterioOrdenMano>("VALOR");

  const cartasOrdenadas = useMemo(() => ordenarCodigosMano(cartas, orden), [cartas, orden]);

  const puntosTotales = useMemo(
    () => cartas.reduce((sum, codigo) => sum + parsearCarta(codigo).puntos, 0),
    [cartas],
  );

  return (
    <Card
      title={
        <Space wrap>
          <LockOutlined style={{ color: "#0f766e" }} />
          <span>
            Mano Privada · Asiento #{posicion} ({alias})
          </span>
          <Tag color="teal">{cartas.length} cartas</Tag>
          <Tag color="default">{puntosTotales} pts nominales</Tag>
        </Space>
      }
      extra={
        <Space size="small">
          <SortAscendingOutlined style={{ color: "#64748b" }} />
          <Segmented
            size="small"
            value={orden}
            onChange={(val) => setOrden(val as CriterioOrdenMano)}
            options={[
              { label: "Por valor", value: "VALOR" },
              { label: "Por pinta", value: "PINTA" },
            ]}
          />
        </Space>
      }
    >
      <div
        style={{
          display: "flex",
          flexWrap: "wrap",
          gap: 10,
          paddingTop: 12,
          paddingBottom: 6,
          justifyContent: "center",
        }}
      >
        {cartasOrdenadas.map((codigo) => {
          const seleccionada = cartaSeleccionada === codigo;
          return (
            <PlayingCard
              key={codigo}
              codigo={codigo}
              codigoRetrato={codigoRetrato}
              seleccionada={seleccionada}
              onClick={() => onSeleccionarCarta(seleccionada ? null : codigo)}
            />
          );
        })}
      </div>
      <div style={{ textAlign: "center", marginTop: 8 }}>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Haz clic en una carta para seleccionarla y descartarla. Las cartas con borde ámbar son la
          gemela comodín del Retrato (RD-07).
        </Text>
      </div>
    </Card>
  );
}
