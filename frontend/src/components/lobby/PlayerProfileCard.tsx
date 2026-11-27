"use client";

import { useState } from "react";
import {
  DollarOutlined,
  PlusOutlined,
  ReloadOutlined,
  SwapOutlined,
  UserAddOutlined,
} from "@ant-design/icons";
import {
  App,
  Button,
  Card,
  Col,
  Divider,
  Input,
  InputNumber,
  Row,
  Select,
  Space,
  Statistic,
  Tag,
  Typography,
} from "antd";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import type { PerfilJugador, SaldoVista } from "@/types";

const { Text } = Typography;

interface PlayerProfileCardProps {
  readonly perfilActivo: PerfilJugador;
  readonly perfiles: readonly PerfilJugador[];
  readonly saldo: SaldoVista;
  readonly cargandoSaldo: boolean;
  readonly onSeleccionarPerfil: (perfil: PerfilJugador) => void;
  readonly onCrearPerfil: (alias: string) => PerfilJugador | null;
  readonly onRecargarSaldo: () => Promise<void>;
  readonly onAcreditarFicticio: (montoUsd: number) => Promise<unknown>;
}

export function PlayerProfileCard({
  perfilActivo,
  perfiles,
  saldo,
  cargandoSaldo,
  onSeleccionarPerfil,
  onCrearPerfil,
  onRecargarSaldo,
  onAcreditarFicticio,
}: PlayerProfileCardProps) {
  const { message } = App.useApp();
  const [nuevoAlias, setNuevoAlias] = useState("");
  const [montoFondeo, setMontoFondeo] = useState<number>(100);
  const [fondeando, setFondeando] = useState(false);

  const handleCrearPerfil = () => {
    const creado = onCrearPerfil(nuevoAlias);
    if (!creado) {
      message.warning("Ingresa un alias válido (máximo 30 caracteres).");
      return;
    }
    setNuevoAlias("");
    message.success(`Perfil "${creado.alias}" creado y seleccionado.`);
  };

  const handleFondear = async () => {
    if (!montoFondeo || montoFondeo <= 0) {
      message.warning("Ingresa un monto positivo en USD.");
      return;
    }
    setFondeando(true);
    try {
      await onAcreditarFicticio(montoFondeo);
      message.success(`Acreditados $${montoFondeo.toFixed(2)} USD ficticios al libro contable.`);
    } catch (err) {
      message.error(extraerMensajeError(err));
    } finally {
      setFondeando(false);
    }
  };

  return (
    <Card
      title={
        <Space>
          <SwapOutlined />
          <span>Jugador Activo &amp; Billetera (USD Ficticio MVP)</span>
        </Space>
      }
      extra={
        <Button
          size="small"
          icon={<ReloadOutlined />}
          loading={cargandoSaldo}
          onClick={() => void onRecargarSaldo()}
        >
          Actualizar saldo
        </Button>
      }
    >
      <Row gutter={[20, 16]} align="middle">
        <Col xs={24} lg={10}>
          <Space direction="vertical" style={{ width: "100%" }} size="small">
            <Text type="secondary" style={{ fontSize: 12 }}>
              Cambiar perfil local (útil para pruebas con varios jugadores):
            </Text>
            <Select
              style={{ width: "100%" }}
              value={perfilActivo.idJugador}
              onChange={(id) => {
                const encontrado = perfiles.find((p) => p.idJugador === id);
                if (encontrado) onSeleccionarPerfil(encontrado);
              }}
              options={perfiles.map((p) => ({
                value: p.idJugador,
                label: `${p.alias} (${p.idJugador.slice(0, 8)}…)`,
              }))}
            />
            <Space.Compact style={{ width: "100%" }}>
              <Input
                placeholder="Nuevo alias de jugador..."
                maxLength={30}
                value={nuevoAlias}
                onChange={(e) => setNuevoAlias(e.target.value)}
                onPressEnter={handleCrearPerfil}
              />
              <Button icon={<UserAddOutlined />} onClick={handleCrearPerfil}>
                Crear
              </Button>
            </Space.Compact>
          </Space>
        </Col>

        <Col xs={24} sm={12} lg={7}>
          <Row gutter={12}>
            <Col span={12}>
              <Statistic
                title="Saldo Disponible"
                value={Number(saldo.disponible)}
                precision={2}
                prefix="$"
                valueStyle={{ color: "#15803d", fontSize: 20, fontWeight: 700 }}
              />
            </Col>
            <Col span={12}>
              <Statistic
                title="Colchón Congelado"
                value={Number(saldo.congelado)}
                precision={2}
                prefix="$"
                valueStyle={{ color: "#b45309", fontSize: 20, fontWeight: 700 }}
              />
            </Col>
          </Row>
          <div style={{ marginTop: 6 }}>
            <Tag color="default" style={{ fontSize: 11 }}>
              ID: {perfilActivo.idJugador}
            </Tag>
          </div>
        </Col>

        <Col xs={24} sm={12} lg={7}>
          <Divider type="vertical" style={{ display: "none" }} />
          <Space direction="vertical" style={{ width: "100%" }} size="small">
            <Text type="secondary" style={{ fontSize: 12 }}>
              Fondeo ficticio idempotente (RD-05, ADR-04):
            </Text>
            <Space.Compact style={{ width: "100%" }}>
              <InputNumber
                min={1}
                max={10000}
                step={25}
                prefix="$"
                value={montoFondeo}
                onChange={(v) => setMontoFondeo(Number(v ?? 0))}
                style={{ width: "100%" }}
              />
              <Button
                type="primary"
                icon={<PlusOutlined />}
                loading={fondeando}
                onClick={() => void handleFondear()}
              >
                Acreditar
              </Button>
            </Space.Compact>
            <Space size={4} wrap>
              {[50, 100, 250].map((monto) => (
                <Button
                  key={monto}
                  size="small"
                  icon={<DollarOutlined />}
                  disabled={fondeando}
                  onClick={() => {
                    setMontoFondeo(monto);
                    void onAcreditarFicticio(monto)
                      .then(() => message.success(`Acreditados $${monto}.00 USD.`))
                      .catch((e) => message.error(extraerMensajeError(e)));
                  }}
                >
                  +${monto}
                </Button>
              ))}
            </Space>
          </Space>
        </Col>
      </Row>
    </Card>
  );
}
