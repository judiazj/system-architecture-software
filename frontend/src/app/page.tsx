"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  ArrowRightOutlined,
  HistoryOutlined,
  LoginOutlined,
  ReloadOutlined,
} from "@ant-design/icons";
import { Alert, App, Button, Card, Input, Layout, Space, Table, Tag, Typography } from "antd";
import { AppHeader } from "@/components/layout/AppHeader";
import { MicrokernelBadgePanel } from "@/components/lobby/MicrokernelBadgePanel";
import { PlayerProfileCard } from "@/components/lobby/PlayerProfileCard";
import { TableCatalogGrid } from "@/components/lobby/TableCatalogGrid";
import { usePlayerSession } from "@/hooks/usePlayerSession";
import { useWallet } from "@/hooks/useWallet";
import { apiGateways } from "@/lib/api/apiRegistry";
import { extraerMensajeError } from "@/lib/domain/errorFormatter";
import type { TipoMesaVista } from "@/types";

const { Content } = Layout;
const { Title, Text } = Typography;

export default function LobbyPage() {
  const router = useRouter();
  const { message } = App.useApp();

  const session = usePlayerSession();
  const wallet = useWallet(session.perfilActivo.idJugador);

  const [tiposMesa, setTiposMesa] = useState<TipoMesaVista[]>([]);
  const [modalidades, setModalidades] = useState<string[]>([]);
  const [cargandoCatalogo, setCargandoCatalogo] = useState(true);
  const [errorCatalogo, setErrorCatalogo] = useState<string | null>(null);
  const [creandoCodigo, setCreandoCodigo] = useState<string | null>(null);
  const [idPartidaManual, setIdPartidaManual] = useState("");

  const cargarCatalogo = useCallback(async () => {
    setCargandoCatalogo(true);
    setErrorCatalogo(null);
    try {
      const [tipos, mods] = await Promise.all([
        apiGateways.mesa.listarTiposMesa(),
        apiGateways.reglas.modalidadesRegistradas(),
      ]);
      setTiposMesa(tipos);
      setModalidades(mods.modalidades);
    } catch (err) {
      setErrorCatalogo(extraerMensajeError(err));
    } finally {
      setCargandoCatalogo(false);
    }
  }, []);

  useEffect(() => {
    let cancelado = false;
    Promise.all([
      apiGateways.mesa.listarTiposMesa(),
      apiGateways.reglas.modalidadesRegistradas(),
    ])
      .then(([tipos, mods]) => {
        if (!cancelado) {
          setTiposMesa(tipos);
          setModalidades(mods.modalidades);
          setErrorCatalogo(null);
        }
      })
      .catch((err) => {
        if (!cancelado) {
          setErrorCatalogo(extraerMensajeError(err));
        }
      })
      .finally(() => {
        if (!cancelado) {
          setCargandoCatalogo(false);
        }
      });
    return () => {
      cancelado = true;
    };
  }, []);

  const handleFondearRapido = async () => {
    try {
      await wallet.acreditarFicticio(100);
      message.success("Acreditados $100.00 USD ficticios.");
    } catch (err) {
      message.error(extraerMensajeError(err));
    }
  };

  const handleCrearPartida = async (tipo: TipoMesaVista) => {
    setCreandoCodigo(tipo.codigo);
    try {
      const creada = await apiGateways.mesa.crearPartida({
        codigoTipoMesa: tipo.codigo,
        idAdministrador: session.perfilActivo.idJugador,
        aliasAdministrador: session.perfilActivo.alias,
      });
      session.registrarPartidaReciente({
        idPartida: creada.idPartida,
        codigoTipoMesa: creada.codigoTipoMesa,
        modalidad: creada.modalidad,
        creadaEn: new Date().toLocaleTimeString("es-CO"),
      });
      message.success(`Sala ${tipo.nombre} creada. Entrando a la mesa...`);
      router.push(`/mesa/${creada.idPartida}`);
    } catch (err) {
      message.error(extraerMensajeError(err));
    } finally {
      setCreandoCodigo(null);
    }
  };

  const handleEntrarPorId = () => {
    const limpio = idPartidaManual.trim();
    if (!limpio) {
      message.warning("Ingresa el UUID de una partida existente.");
      return;
    }
    router.push(`/mesa/${limpio}`);
  };

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <AppHeader
        perfil={session.perfilActivo}
        saldo={wallet.saldo}
        cargandoSaldo={wallet.cargando}
        onFondearRapido={() => void handleFondearRapido()}
      />

      <Content style={{ padding: "24px", maxWidth: 1360, width: "100%", margin: "0 auto" }}>
        <Space direction="vertical" style={{ width: "100%" }} size="large">
          <MicrokernelBadgePanel modalidades={modalidades} cargando={cargandoCatalogo} />

          <PlayerProfileCard
            perfilActivo={session.perfilActivo}
            perfiles={session.perfiles}
            saldo={wallet.saldo}
            cargandoSaldo={wallet.cargando}
            onSeleccionarPerfil={session.seleccionarPerfil}
            onCrearPerfil={session.crearPerfil}
            onRecargarSaldo={wallet.recargarSaldo}
            onAcreditarFicticio={wallet.acreditarFicticio}
          />

          {errorCatalogo && (
            <Alert
              type="error"
              showIcon
              message="No se pudo cargar el catálogo de mesas desde el backend"
              description={errorCatalogo}
              action={
                <Button size="small" icon={<ReloadOutlined />} onClick={() => void cargarCatalogo()}>
                  Reintentar
                </Button>
              }
            />
          )}

          {/* Catálogo de Tipos de Mesa (RD-37) */}
          <div>
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                flexWrap: "wrap",
                gap: 12,
                marginBottom: 14,
              }}
            >
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  Catálogo de Mesas Disponibles (RD-37)
                </Title>
                <Text type="secondary" style={{ fontSize: 13 }}>
                  Crea una nueva sala en modalidad Juego Normal (Cierre Clásico 4-3-3) o Apuntado a
                  51 / 101 puntos.
                </Text>
              </div>

              <Space.Compact style={{ width: 380, maxWidth: "100%" }}>
                <Input
                  placeholder="Unirse con UUID de partida existente..."
                  value={idPartidaManual}
                  onChange={(e) => setIdPartidaManual(e.target.value)}
                  onPressEnter={handleEntrarPorId}
                />
                <Button type="default" icon={<LoginOutlined />} onClick={handleEntrarPorId}>
                  Entrar
                </Button>
              </Space.Compact>
            </div>

            <TableCatalogGrid
              tiposMesa={tiposMesa}
              cargando={cargandoCatalogo}
              creandoCodigo={creandoCodigo}
              saldoDisponible={Number(wallet.saldo.disponible)}
              onCrearPartida={handleCrearPartida}
            />
          </div>

          {/* Partidas recientes */}
          {session.partidasRecientes.length > 0 && (
            <Card
              size="small"
              title={
                <Space>
                  <HistoryOutlined />
                  <span>Partidas Recientes en este Navegador</span>
                </Space>
              }
            >
              <Table
                size="small"
                pagination={false}
                rowKey="idPartida"
                dataSource={session.partidasRecientes}
                columns={[
                  {
                    title: "ID Partida",
                    dataIndex: "idPartida",
                    render: (id: string) => <Text code>{id}</Text>,
                  },
                  {
                    title: "Tipo de Mesa",
                    dataIndex: "codigoTipoMesa",
                  },
                  {
                    title: "Modalidad",
                    dataIndex: "modalidad",
                    render: (mod: string) => (
                      <Tag color={mod === "APUNTADO" ? "gold" : "teal"}>{mod}</Tag>
                    ),
                  },
                  {
                    title: "Hora",
                    dataIndex: "creadaEn",
                  },
                  {
                    title: "Acción",
                    align: "right",
                    render: (_, row) => (
                      <Button
                        size="small"
                        type="link"
                        icon={<ArrowRightOutlined />}
                        onClick={() => router.push(`/mesa/${row.idPartida}`)}
                      >
                        Abrir mesa
                      </Button>
                    ),
                  },
                ]}
              />
            </Card>
          )}
        </Space>
      </Content>
    </Layout>
  );
}
