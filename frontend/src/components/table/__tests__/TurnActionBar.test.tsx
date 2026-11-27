import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { PartidaVista, VistaPrivadaMesa } from "@/types";
import { TurnActionBar } from "../TurnActionBar";

const PARTIDA_BASE: PartidaVista = {
  idPartida: "p-1",
  codigoTipoMesa: "APUNTADO-101",
  modalidad: "APUNTADO",
  estado: "EN_CURSO",
  idAdministrador: "u-1",
  tipoMesa: {
    codigo: "APUNTADO-101",
    modalidad: "APUNTADO",
    nombre: "Apuntado a 101",
    entradaUsd: 10,
    valorTokenUsd: 1,
    limitePuntos: 101,
    umbralSobrante: 5,
    rondasColchon: 3,
    colchonUsd: 60,
  },
  asientos: [
    { posicion: 1, idJugador: "u-1", alias: "JulianDiaz", estado: "ACTIVO", timeouts: 0 },
    { posicion: 2, idJugador: "u-2", alias: "AlejandroC", estado: "ACTIVO", timeouts: 0 },
  ],
};

function crearVista(overrides?: Partial<VistaPrivadaMesa>): VistaPrivadaMesa {
  return {
    idPartida: "p-1",
    modalidad: "APUNTADO",
    numeroRonda: 1,
    fase: "EN_JUEGO",
    posicionSolicitante: 1,
    posicionEnTurno: 1,
    versionTurno: 1,
    haRobadoEnTurno: false,
    roboObligatorioDelMazo: false,
    codigoRetrato: "Q-CORAZON-1",
    retratoDisponibleParaJale: true,
    cartaTopeDescarte: "CINCO-PICA-1",
    cartasRestantesMazo: 80,
    compromisoHash: "abc123",
    misCartas: ["AS-DIAMANTE-1"],
    tamanoManoPorAsiento: { "1": 10, "2": 10 },
    condicionesAdjudicadas: {},
    tokensEnRonda: { "1": 0, "2": 0 },
    ...overrides,
  };
}

function crearCallbacks() {
  return {
    onRobarMazo: vi.fn().mockResolvedValue(undefined),
    onTomarDescarte: vi.fn().mockResolvedValue(undefined),
    onJalarRetrato: vi.fn().mockResolvedValue(undefined),
    onDescartar: vi.fn().mockResolvedValue(undefined),
    onAbrirCondiciones: vi.fn(),
    onAbrirCierre: vi.fn(),
    onUltimaOportunidad: vi.fn().mockResolvedValue(undefined),
    onSimularTimeout: vi.fn().mockResolvedValue(undefined),
    onSimularDesconexion: vi.fn().mockResolvedValue(undefined),
    onIniciarSiguienteRonda: vi.fn().mockResolvedValue(undefined),
  };
}

describe("TurnActionBar", () => {
  it("bloquea Tomar Descarte cuando roboObligatorioDelMazo está activo (RD-11 / RD-13)", async () => {
    const user = userEvent.setup();
    const callbacks = crearCallbacks();

    render(
      <TurnActionBar
        partida={PARTIDA_BASE}
        vista={crearVista({ roboObligatorioDelMazo: true, haRobadoEnTurno: false })}
        cartaSeleccionada={null}
        ocupado={false}
        {...callbacks}
      />,
    );

    const robarBtn = screen.getByRole("button", { name: /Robar del Mazo/i });
    const descarteBtn = screen.getByRole("button", { name: /Tomar Descarte/i });
    const cierreBtn = screen.getByRole("button", { name: /Declarar Cierre/i });

    expect(robarBtn).toBeEnabled();
    expect(descarteBtn).toBeDisabled();
    expect(cierreBtn).toBeDisabled();

    await user.click(robarBtn);
    expect(callbacks.onRobarMazo).toHaveBeenCalledTimes(1);
  });

  it("habilita Descartar y Declarar Cierre cuando el jugador ya robó (11 cartas)", async () => {
    const user = userEvent.setup();
    const callbacks = crearCallbacks();

    render(
      <TurnActionBar
        partida={PARTIDA_BASE}
        vista={crearVista({ haRobadoEnTurno: true })}
        cartaSeleccionada="AS-DIAMANTE-1"
        ocupado={false}
        {...callbacks}
      />,
    );

    const descartarBtn = screen.getByRole("button", { name: /Descartar A♦/i });
    const cierreBtn = screen.getByRole("button", { name: /Declarar Cierre/i });

    expect(descartarBtn).toBeEnabled();
    expect(cierreBtn).toBeEnabled();

    await user.click(descartarBtn);
    expect(callbacks.onDescartar).toHaveBeenCalledWith("AS-DIAMANTE-1");

    await user.click(cierreBtn);
    expect(callbacks.onAbrirCierre).toHaveBeenCalledTimes(1);
  });

  it("muestra controles de Última Oportunidad en Apuntado (RD-22)", async () => {
    const user = userEvent.setup();
    const callbacks = crearCallbacks();

    render(
      <TurnActionBar
        partida={PARTIDA_BASE}
        vista={crearVista({ fase: "ULTIMA_OPORTUNIDAD" })}
        cartaSeleccionada="AS-DIAMANTE-1"
        ocupado={false}
        {...callbacks}
      />,
    );

    const pasarBtn = screen.getByRole("button", { name: /Pasar/i });
    await user.click(pasarBtn);
    expect(callbacks.onUltimaOportunidad).toHaveBeenCalledWith(false, null);
  });

  it("permite iniciar la siguiente ronda cuando una ronda de Apuntado se cerró sin finalizar la partida", async () => {
    const user = userEvent.setup();
    const callbacks = crearCallbacks();

    render(
      <TurnActionBar
        partida={PARTIDA_BASE}
        vista={crearVista({ fase: "CERRADA", numeroRonda: 2 })}
        cartaSeleccionada={null}
        ocupado={false}
        {...callbacks}
      />,
    );

    const siguienteBtn = screen.getByRole("button", { name: /Iniciar Ronda #3/i });
    await user.click(siguienteBtn);
    expect(callbacks.onIniciarSiguienteRonda).toHaveBeenCalledTimes(1);
  });
});
