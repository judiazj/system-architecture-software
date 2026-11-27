"use client";

import Link from "next/link";
import {
  ApiOutlined,
  HomeOutlined,
  PlusCircleOutlined,
  UserOutlined,
  WalletOutlined,
} from "@ant-design/icons";
import { Button, Layout, Space, Tag, Tooltip, Typography } from "antd";
import { API_BASE_URL } from "@/lib/api/httpClient";
import type { PerfilJugador, SaldoVista } from "@/types";

const { Header } = Layout;
const { Text } = Typography;

interface AppHeaderProps {
  readonly perfil: PerfilJugador;
  readonly saldo: SaldoVista;
  readonly cargandoSaldo?: boolean;
  readonly onFondearRapido?: () => void;
  readonly mostrarBotonLobby?: boolean;
}

export function AppHeader({
  perfil,
  saldo,
  cargandoSaldo,
  onFondearRapido,
  mostrarBotonLobby = false,
}: AppHeaderProps) {
  return (
    <Header
      style={{
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        paddingInline: 24,
        borderBottom: "1px solid rgba(255,255,255,0.12)",
        position: "sticky",
        top: 0,
        zIndex: 50,
      }}
    >
      <Space size="middle">
        <Link href="/" style={{ display: "flex", alignItems: "center", gap: 10 }}>
          <span
            style={{
              display: "inline-flex",
              alignItems: "center",
              justifyContent: "center",
              width: 34,
              height: 34,
              borderRadius: 10,
              background: "linear-gradient(135deg, #14b8a6, #d97706)",
              color: "#fff",
              fontWeight: 800,
              fontSize: 16,
              letterSpacing: -0.5,
            }}
          >
            A♦
          </span>
          <div style={{ lineHeight: 1.15 }}>
            <div style={{ color: "#ffffff", fontWeight: 700, fontSize: 15 }}>
              Cartas UNAL · MVP
            </div>
            <div style={{ color: "rgba(255,255,255,0.68)", fontSize: 11 }}>
              Clásica 4-3-3 &amp; Apuntado 51/101
            </div>
          </div>
        </Link>

        {mostrarBotonLobby && (
          <Link href="/">
            <Button size="small" icon={<HomeOutlined />} ghost>
              Lobby
            </Button>
          </Link>
        )}
      </Space>

      <Space size="small" wrap>
        <Tag
          icon={<UserOutlined />}
          color="cyan"
          style={{ marginInlineEnd: 0, padding: "4px 10px", fontSize: 13 }}
        >
          {perfil.alias}
        </Tag>

        <Tooltip title="Saldo disponible derivado del libro de doble partida (ADR-04)">
          <Tag
            icon={<WalletOutlined />}
            color="green"
            style={{ marginInlineEnd: 0, padding: "4px 10px", fontSize: 13 }}
          >
            Disp: ${Number(saldo.disponible).toFixed(2)}
          </Tag>
        </Tooltip>

        <Tooltip title="Fondos congelados en colchón de mesas activas (RD-40)">
          <Tag color="gold" style={{ marginInlineEnd: 0, padding: "4px 10px", fontSize: 13 }}>
            Cong: ${Number(saldo.congelado).toFixed(2)}
          </Tag>
        </Tooltip>

        {onFondearRapido && (
          <Button
            size="small"
            type="primary"
            icon={<PlusCircleOutlined />}
            loading={cargandoSaldo}
            onClick={onFondearRapido}
          >
            +$100 USD
          </Button>
        )}

        <Tooltip title="Abrir documentación OpenAPI / Swagger del Backend">
          <Button
            size="small"
            type="text"
            icon={<ApiOutlined />}
            href={`${API_BASE_URL}/swagger-ui.html`}
            target="_blank"
            style={{ color: "rgba(255,255,255,0.82)" }}
          >
            <Text style={{ color: "inherit", fontSize: 12 }}>API</Text>
          </Button>
        </Tooltip>
      </Space>
    </Header>
  );
}
