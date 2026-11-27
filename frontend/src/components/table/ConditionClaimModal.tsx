"use client";

import { useState } from "react";
import { CheckCircleOutlined, StarOutlined } from "@ant-design/icons";
import { Alert, Button, Modal, Select, Space, Tag, Typography } from "antd";
import { PlayingCard } from "@/components/cards/PlayingCard";
import {
  buscarCondicionMeta,
  CONDICIONES_RECLAMABLES,
} from "@/lib/domain/condicionesCatalog";
import type { CodigoCondicion, VistaPrivadaMesa } from "@/types";

const { Text } = Typography;

interface ConditionClaimModalProps {
  readonly open: boolean;
  readonly vista: VistaPrivadaMesa;
  readonly ocupado: boolean;
  readonly onCancel: () => void;
  readonly onReclamar: (condicion: CodigoCondicion, cartas: string[]) => Promise<void>;
}

export function ConditionClaimModal({
  open,
  vista,
  ocupado,
  onCancel,
  onReclamar,
}: ConditionClaimModalProps) {
  const [condicion, setCondicion] = useState<CodigoCondicion>("TERNA_RUSA");
  const [cartasSeleccionadas, setCartasSeleccionadas] = useState<string[]>([]);

  const meta = buscarCondicionMeta(condicion);
  const yaAdjudicadaA = vista.condicionesAdjudicadas[condicion];

  const toggleCarta = (codigo: string) => {
    setCartasSeleccionadas((prev) =>
      prev.includes(codigo) ? prev.filter((c) => c !== codigo) : [...prev, codigo],
    );
  };

  const handleEnviar = async () => {
    if (cartasSeleccionadas.length === 0) return;
    await onReclamar(condicion, cartasSeleccionadas);
    onCancel();
  };

  return (
    <Modal
      open={open}
      onCancel={onCancel}
      width={780}
      title={
        <Space>
          <StarOutlined style={{ color: "#d97706" }} />
          <span>Reclamar Condición de Ronda (RD-24 a RD-32)</span>
        </Space>
      }
      footer={
        <Space>
          <Button onClick={onCancel}>Cancelar</Button>
          <Button
            type="primary"
            icon={<CheckCircleOutlined />}
            loading={ocupado}
            disabled={cartasSeleccionadas.length === 0 || yaAdjudicadaA !== undefined}
            onClick={() => void handleEnviar()}
          >
            Reclamar {meta?.nombre ?? condicion} ({cartasSeleccionadas.length} cartas)
          </Button>
        </Space>
      }
    >
      <Space direction="vertical" style={{ width: "100%" }} size="middle">
        <Alert
          type="info"
          showIcon
          message="El jugador elige manualmente qué cartas mostrar (RD-25)"
          description="El servidor valida las cartas mostradas y adjudica cada condición una sola vez por ronda. Tras mostrarse, las cartas permanecen ocultas en tu mano."
        />

        <div>
          <Text strong style={{ display: "block", marginBottom: 6 }}>
            Condición a reclamar:
          </Text>
          <Select
            style={{ width: "100%" }}
            value={condicion}
            onChange={(val) => setCondicion(val as CodigoCondicion)}
            options={[
              {
                label: "Fase Inicial (primera vuelta)",
                options: CONDICIONES_RECLAMABLES.filter((c) => c.fase === "INICIAL").map((c) => ({
                  value: c.codigo,
                  label: `${c.nombre} (${c.tokens} tok)${
                    vista.condicionesAdjudicadas[c.codigo] !== undefined
                      ? ` · Adjudicada a #${vista.condicionesAdjudicadas[c.codigo]}`
                      : ""
                  }`,
                })),
              },
              {
                label: "Fase de Desarrollo (en turno propio)",
                options: CONDICIONES_RECLAMABLES.filter((c) => c.fase === "DESARROLLO").map((c) => ({
                  value: c.codigo,
                  label: `${c.nombre} (${c.tokens} tok)${c.admiteComodin ? " · Admite comodines" : ""}${
                    vista.condicionesAdjudicadas[c.codigo] !== undefined
                      ? ` · Adjudicada a #${vista.condicionesAdjudicadas[c.codigo]}`
                      : ""
                  }`,
                })),
              },
            ]}
          />
        </div>

        {meta && (
          <Space wrap>
            <Tag color="gold">{meta.tokens} token(s)</Tag>
            <Tag color={meta.admiteComodin ? "purple" : "default"}>
              {meta.admiteComodin ? "Admite comodines (Novena/Décima)" : "Solo cartas naturales"}
            </Tag>
            <Text type="secondary" style={{ fontSize: 12 }}>
              {meta.descripcion}
            </Text>
          </Space>
        )}

        {yaAdjudicadaA !== undefined && (
          <Alert
            type="warning"
            showIcon
            message={`Esta condición ya fue adjudicada al Asiento #${yaAdjudicadaA} en esta ronda (RD-24).`}
          />
        )}

        <div>
          <Text strong style={{ display: "block", marginBottom: 8 }}>
            Selecciona las cartas de tu mano a mostrar ({cartasSeleccionadas.length} seleccionadas):
          </Text>
          <div style={{ display: "flex", flexWrap: "wrap", gap: 8 }}>
            {vista.misCartas.map((codigo) => (
              <PlayingCard
                key={codigo}
                codigo={codigo}
                codigoRetrato={vista.codigoRetrato}
                size="sm"
                seleccionada={cartasSeleccionadas.includes(codigo)}
                onClick={() => toggleCarta(codigo)}
              />
            ))}
          </div>
        </div>
      </Space>
    </Modal>
  );
}
