"use client";

import { Tooltip } from "antd";
import { esGemelaDelRetrato, parsearCarta } from "@/lib/domain/cardParser";

export type CardSize = "sm" | "md" | "lg";

interface PlayingCardProps {
  readonly codigo: string;
  readonly codigoRetrato?: string | null;
  readonly seleccionada?: boolean;
  readonly deshabilitada?: boolean;
  readonly etiquetaSuperior?: string;
  readonly size?: CardSize;
  readonly onClick?: () => void;
}

const DIMENSIONES: Record<CardSize, { w: number; h: number; rank: number; suit: number }> = {
  sm: { w: 58, h: 84, rank: 13, suit: 20 },
  md: { w: 78, h: 112, rank: 16, suit: 28 },
  lg: { w: 92, h: 132, rank: 18, suit: 34 },
};

export function PlayingCard({
  codigo,
  codigoRetrato,
  seleccionada = false,
  deshabilitada = false,
  etiquetaSuperior,
  size = "md",
  onClick,
}: PlayingCardProps) {
  const carta = parsearCarta(codigo);
  const esGemela = esGemelaDelRetrato(codigo, codigoRetrato);
  const dim = DIMENSIONES[size];
  const colorTexto = carta.esJoker ? "#7c3aed" : carta.color === "ROJO" ? "#dc2626" : "#0f172a";

  const tooltip = carta.esJoker
    ? `${carta.codigo} · Comodín (0 pts suelto)`
    : `${carta.codigo} · ${carta.puntos} pts${esGemela ? " · Gemela del Retrato (comodín opcional RD-07)" : ""}`;

  return (
    <Tooltip title={tooltip}>
      <button
        type="button"
        disabled={deshabilitada || !onClick}
        onClick={onClick}
        aria-pressed={seleccionada}
        style={{
          position: "relative",
          width: dim.w,
          height: dim.h,
          borderRadius: 10,
          border: seleccionada
            ? "2.5px solid #0f766e"
            : esGemela
              ? "2px solid #d97706"
              : carta.esJoker
                ? "2px solid #7c3aed"
                : "1.5px solid #cbd5e1",
          background: carta.esJoker
            ? "linear-gradient(160deg, #faf5ff 0%, #ede9fe 100%)"
            : esGemela
              ? "linear-gradient(160deg, #fffbeb 0%, #fef3c7 100%)"
              : "#ffffff",
          boxShadow: seleccionada
            ? "0 8px 18px rgba(15, 118, 110, 0.28)"
            : "0 2px 8px rgba(15, 23, 42, 0.12)",
          transform: seleccionada ? "translateY(-8px)" : "none",
          transition: "transform 140ms ease, box-shadow 140ms ease, border-color 140ms ease",
          cursor: onClick && !deshabilitada ? "pointer" : "default",
          opacity: deshabilitada ? 0.55 : 1,
          padding: 6,
          display: "flex",
          flexDirection: "column",
          justifyContent: "space-between",
          userSelect: "none",
          textAlign: "left",
        }}
      >
        {(etiquetaSuperior || esGemela) && (
          <span
            style={{
              position: "absolute",
              top: -9,
              right: 4,
              background: etiquetaSuperior ? "#0f766e" : "#d97706",
              color: "#fff",
              fontSize: 9,
              fontWeight: 700,
              padding: "1px 5px",
              borderRadius: 999,
              lineHeight: 1.4,
            }}
          >
            {etiquetaSuperior ?? "GEMELA"}
          </span>
        )}

        <div
          style={{
            color: colorTexto,
            fontWeight: 800,
            fontSize: dim.rank,
            lineHeight: 1,
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
          }}
        >
          <span>{carta.etiquetaValor}</span>
          <span style={{ fontSize: Math.max(10, dim.rank - 2) }}>{carta.simboloPalo}</span>
        </div>

        <div
          style={{
            color: colorTexto,
            fontSize: dim.suit,
            textAlign: "center",
            lineHeight: 1,
          }}
        >
          {carta.simboloPalo}
        </div>

        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            fontSize: 10,
            color: "#64748b",
            fontWeight: 600,
          }}
        >
          <span>#{carta.copia}</span>
          <span>{carta.puntos}p</span>
        </div>
      </button>
    </Tooltip>
  );
}
