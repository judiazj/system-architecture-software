import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { PlayingCard } from "../PlayingCard";

describe("PlayingCard", () => {
  it("renderiza valor, pinta y puntos de una carta regular y responde al clic", async () => {
    const user = userEvent.setup();
    const onClick = vi.fn();

    render(<PlayingCard codigo="AS-DIAMANTE-1" onClick={onClick} />);

    const button = screen.getByRole("button");
    expect(button).toHaveTextContent("A");
    expect(button).toHaveTextContent("♦");
    expect(button).toHaveTextContent("10p");

    await user.click(button);
    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it("muestra la etiqueta GEMELA cuando la carta es la gemela del Retrato (RD-07)", () => {
    render(<PlayingCard codigo="Q-CORAZON-2" codigoRetrato="Q-CORAZON-1" />);
    expect(screen.getByText("GEMELA")).toBeInTheDocument();
  });

  it("marca aria-pressed cuando está seleccionada y respeta deshabilitada", async () => {
    const user = userEvent.setup();
    const onClick = vi.fn();

    render(<PlayingCard codigo="JOKER-1" seleccionada deshabilitada onClick={onClick} />);

    const button = screen.getByRole("button");
    expect(button).toHaveAttribute("aria-pressed", "true");
    expect(button).toBeDisabled();

    await user.click(button);
    expect(onClick).not.toHaveBeenCalled();
  });
});
