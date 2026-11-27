"use client";

import { useState } from "react";
import {
  CheckCircleOutlined,
  DeleteOutlined,
  PlusOutlined,
  ReloadOutlined,
  SafetyCertificateOutlined,
  TrophyOutlined,
} from "@ant-design/icons";
import {
  Alert,
  Button,
  Card,
  Checkbox,
  Divider,
  Modal,
  Radio,
  Select,
  Space,
  Tag,
  Typography,
} from "antd";
import { PlayingCard } from "@/components/cards/PlayingCard";
import { useCloseBuilder } from "@/hooks/useCloseBuilder";
import type { DeclararCierreRequest, PartidaVista, TipoAgrupacion, VistaPrivadaMesa } from "@/types";

const { Text } = Typography;

type DestinoAsignacion = { tipo: "GRUPO"; id: string } | { tipo: "SUELTAS" } | { tipo: "DESCARTE" };

interface CloseDeclarationModalProps {
  readonly open: boolean;
  readonly partida: PartidaVista;
  readonly vista: VistaPrivadaMesa;
  readonly ocupado: boolean;
  readonly onCancel: () => void;
  readonly onConfirmarCierre: (
    payload: Omit<DeclararCierreRequest, "posicion" | "versionTurno">,
  ) => Promise<void>;
}

export function CloseDeclarationModal({
  open,
  partida,
  vista,
  ocupado,
  onCancel,
  onConfirmarCierre,
}: CloseDeclarationModalProps) {
  const builder = useCloseBuilder(vista.misCartas);
  const [destino, setDestino] = useState<DestinoAsignacion>({ tipo: "GRUPO", id: "g-1" });

  const asignarCartaSegunDestino = (codigo: string) => {
    if (destino.tipo === "DESCARTE") {
      builder.asignarADescarte(codigo);
    } else if (destino.tipo === "SUELTAS") {
      builder.asignarASueltas(codigo);
    } else {
      builder.asignarAGrupo(destino.id, codigo);
    }
  };

  const handleValidarDryRun = async () => {
    await builder.validarConServidor({
      modalidad: partida.modalidad,
      umbralSobrante: partida.tipoMesa.umbralSobrante,
      limitePuntos: partida.tipoMesa.limitePuntos,
      codigoRetrato: vista.codigoRetrato,
    });
  };

  const handleConfirmar = async () => {
    if (!builder.validacion?.valido || !builder.descarte) return;
    await onConfirmarCierre({
      agrupaciones: builder.agrupacionesNoVacias,
      sueltas: builder.sueltas,
      descarte: builder.descarte,
      gemelaComoComodin: builder.gemelaComoComodin,
    });
    onCancel();
  };

  const etiquetaBotonConfirmar = () => {
    if (!builder.validacion?.valido) return "Confirmar Cierre (requiere validación válida)";
    if (builder.validacion.tipoCierre === "EMPINTADO") return "Confirmar EMPINTADO (+3 tokens)";
    if (builder.validacion.tipoCierre === "PERFECTO") return "Confirmar GANAR · PERFECTO (+2 tokens)";
    return `Confirmar TOCAR (sobrante ${builder.validacion.puntosSobrantes} pts)`;
  };

  return (
    <Modal
      open={open}
      onCancel={onCancel}
      width={920}
      title={
        <Space wrap>
          <TrophyOutlined style={{ color: "#d97706" }} />
          <span>Declaración de Cierre de Ronda (RD-19 · RF20)</span>
          <Tag color="teal">Umbral sobrante ≤ {partida.tipoMesa.umbralSobrante} pts</Tag>
        </Space>
      }
      footer={
        <Space wrap style={{ width: "100%", justifyContent: "space-between" }}>
          <Button icon={<ReloadOutlined />} onClick={builder.limpiar}>
            Reiniciar organización
          </Button>
          <Space>
            <Button onClick={onCancel}>Cancelar</Button>
            <Button
              type="default"
              icon={<SafetyCertificateOutlined />}
              loading={builder.validando}
              disabled={!builder.declaracionCompleta}
              onClick={() => void handleValidarDryRun()}
            >
              Validar con Motor de Reglas
            </Button>
            <Button
              type="primary"
              icon={<CheckCircleOutlined />}
              loading={ocupado}
              disabled={!builder.validacion?.valido}
              onClick={() => void handleConfirmar()}
            >
              {etiquetaBotonConfirmar()}
            </Button>
          </Space>
        </Space>
      }
    >
      <Space direction="vertical" style={{ width: "100%" }} size="middle">
        <Alert
          type="info"
          showIcon
          message="Organiza manualmente tus 11 cartas: 10 en agrupaciones/sueltas + 1 descarte"
          description="El motor del servidor evalúa tu declaración exacta sin buscar particiones automáticamente (RD-19). Los cierres inválidos se bloquean sin penalización."
        />

        {/* Selector de destino activo */}
        <Card size="small" style={{ background: "#f8fafc" }}>
          <Space wrap align="center" style={{ width: "100%", justifyContent: "space-between" }}>
            <Space wrap>
              <Text strong>Destino al hacer clic en una carta:</Text>
              <Radio.Group
                size="small"
                optionType="button"
                buttonStyle="solid"
                value={destino.tipo === "GRUPO" ? destino.id : destino.tipo}
                onChange={(e) => {
                  const v = String(e.target.value);
                  if (v === "SUELTAS") setDestino({ tipo: "SUELTAS" });
                  else if (v === "DESCARTE") setDestino({ tipo: "DESCARTE" });
                  else setDestino({ tipo: "GRUPO", id: v });
                }}
              >
                {builder.agrupaciones.map((g, idx) => (
                  <Radio.Button key={g.id} value={g.id}>
                    Grupo {idx + 1} ({g.cartas.length})
                  </Radio.Button>
                ))}
                <Radio.Button value="SUELTAS">
                  Sueltas ({builder.sueltas.length} · {builder.puntosSueltasEstimados} pts)
                </Radio.Button>
                <Radio.Button value="DESCARTE">
                  Descarte #11 ({builder.descarte ? "1/1" : "0/1"})
                </Radio.Button>
              </Radio.Group>
            </Space>

            <Checkbox
              checked={builder.gemelaComoComodin}
              onChange={(e) => builder.actualizarGemelaComoComodin(e.target.checked)}
            >
              Usar gemela del Retrato como comodín (RD-07)
            </Checkbox>
          </Space>
        </Card>

        {/* Cartas sin asignar */}
        <div>
          <Text strong style={{ display: "block", marginBottom: 8 }}>
            Cartas por asignar ({builder.cartasSinAsignar.length} de {vista.misCartas.length}):
          </Text>
          <div style={{ display: "flex", flexWrap: "wrap", gap: 8, minHeight: 92 }}>
            {builder.cartasSinAsignar.length === 0 ? (
              <Tag color="green" style={{ alignSelf: "center", padding: "6px 12px" }}>
                Todas las 11 cartas están asignadas. Pulsa &quot;Validar con Motor de Reglas&quot;.
              </Tag>
            ) : (
              builder.cartasSinAsignar.map((codigo) => (
                <PlayingCard
                  key={codigo}
                  codigo={codigo}
                  codigoRetrato={vista.codigoRetrato}
                  size="sm"
                  onClick={() => asignarCartaSegunDestino(codigo)}
                />
              ))
            )}
          </div>
        </div>

        <Divider style={{ margin: "4px 0" }} />

        {/* Agrupaciones declaradas */}
        <Space direction="vertical" style={{ width: "100%" }} size="small">
          <Space style={{ width: "100%", justifyContent: "space-between" }}>
            <Text strong>Agrupaciones declaradas (clic en una carta para devolverla):</Text>
            <Button
              size="small"
              icon={<PlusOutlined />}
              onClick={() => builder.agregarGrupo("MISMO_VALOR")}
            >
              Agregar grupo
            </Button>
          </Space>

          {builder.agrupaciones.map((grupo, idx) => (
            <Card
              key={grupo.id}
              size="small"
              style={{
                borderColor:
                  destino.tipo === "GRUPO" && destino.id === grupo.id ? "#0f766e" : undefined,
              }}
              title={
                <Space>
                  <Text strong>Grupo {idx + 1}</Text>
                  <Select
                    size="small"
                    style={{ width: 170 }}
                    value={grupo.tipo}
                    onChange={(tipo) => builder.cambiarTipoGrupo(grupo.id, tipo as TipoAgrupacion)}
                    options={[
                      { value: "MISMO_VALOR", label: "Mismo valor (RD-16)" },
                      { value: "ESCALERA", label: "Escalera circular (RD-17)" },
                    ]}
                  />
                  <Tag>{grupo.cartas.length} cartas</Tag>
                </Space>
              }
              extra={
                <Space>
                  <Button
                    size="small"
                    type={destino.tipo === "GRUPO" && destino.id === grupo.id ? "primary" : "default"}
                    onClick={() => setDestino({ tipo: "GRUPO", id: grupo.id })}
                  >
                    Seleccionar destino
                  </Button>
                  {builder.agrupaciones.length > 1 && (
                    <Button
                      size="small"
                      danger
                      icon={<DeleteOutlined />}
                      onClick={() => builder.eliminarGrupo(grupo.id)}
                    />
                  )}
                </Space>
              }
            >
              <div style={{ display: "flex", flexWrap: "wrap", gap: 8, minHeight: 40 }}>
                {grupo.cartas.length === 0 ? (
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    Vacío — selecciona este grupo como destino y haz clic en las cartas de arriba.
                  </Text>
                ) : (
                  grupo.cartas.map((codigo) => (
                    <PlayingCard
                      key={codigo}
                      codigo={codigo}
                      codigoRetrato={vista.codigoRetrato}
                      size="sm"
                      onClick={() => builder.quitarCartaDeTodo(codigo)}
                    />
                  ))
                )}
              </div>
            </Card>
          ))}
        </Space>

        {/* Sueltas y Descarte */}
        <Space align="start" wrap style={{ width: "100%" }}>
          <Card
            size="small"
            style={{
              minWidth: 320,
              flex: 1,
              borderColor: destino.tipo === "SUELTAS" ? "#0f766e" : undefined,
            }}
            title={
              <Space>
                <span>Cartas Sueltas</span>
                <Tag color={builder.puntosSueltasEstimados <= partida.tipoMesa.umbralSobrante ? "green" : "red"}>
                  {builder.puntosSueltasEstimados} pts / máx {partida.tipoMesa.umbralSobrante}
                </Tag>
              </Space>
            }
            extra={
              <Button
                size="small"
                type={destino.tipo === "SUELTAS" ? "primary" : "default"}
                onClick={() => setDestino({ tipo: "SUELTAS" })}
              >
                Destino
              </Button>
            }
          >
            <div style={{ display: "flex", flexWrap: "wrap", gap: 8, minHeight: 40 }}>
              {builder.sueltas.length === 0 ? (
                <Text type="secondary" style={{ fontSize: 12 }}>
                  0 sueltas (mano perfecta)
                </Text>
              ) : (
                builder.sueltas.map((codigo) => (
                  <PlayingCard
                    key={codigo}
                    codigo={codigo}
                    codigoRetrato={vista.codigoRetrato}
                    size="sm"
                    onClick={() => builder.quitarCartaDeTodo(codigo)}
                  />
                ))
              )}
            </div>
          </Card>

          <Card
            size="small"
            style={{
              minWidth: 220,
              borderColor: destino.tipo === "DESCARTE" ? "#0f766e" : undefined,
            }}
            title="Carta #11 (Descarte)"
            extra={
              <Button
                size="small"
                type={destino.tipo === "DESCARTE" ? "primary" : "default"}
                onClick={() => setDestino({ tipo: "DESCARTE" })}
              >
                Destino
              </Button>
            }
          >
            <div style={{ display: "flex", justifyContent: "center", minHeight: 40 }}>
              {builder.descarte ? (
                <PlayingCard
                  codigo={builder.descarte}
                  codigoRetrato={vista.codigoRetrato}
                  size="sm"
                  etiquetaSuperior="DESCARTE"
                  onClick={() => builder.quitarCartaDeTodo(builder.descarte!)}
                />
              ) : (
                <Text type="secondary" style={{ fontSize: 12 }}>
                  Elige la carta #11 a descartar
                </Text>
              )}
            </div>
          </Card>
        </Space>

        {/* Resultado autoritativo del servidor (dry-run) */}
        {builder.errorValidacion && (
          <Alert type="error" showIcon message="Error al validar" description={builder.errorValidacion} />
        )}

        {builder.validacion && (
          <Alert
            type={builder.validacion.valido ? "success" : "error"}
            showIcon
            message={
              builder.validacion.valido
                ? `Declaración VÁLIDA · Tipo de cierre: ${builder.validacion.tipoCierre} (sobrante ${builder.validacion.puntosSobrantes} pts)`
                : "Declaración INVÁLIDA · Cierre bloqueado sin penalización (RD-19)"
            }
            description={
              builder.validacion.valido
                ? "El plug-in de reglas aprobó la combinación. Ya puedes confirmar el cierre."
                : builder.validacion.motivoRechazo ?? "Revisa tus agrupaciones o reduce el sobrante."
            }
          />
        )}
      </Space>
    </Modal>
  );
}
