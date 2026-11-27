package co.edu.unal.cartas.juego.api;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;

import java.util.List;

/** Resultado del barajado criptográfico verificable de 108 cartas (RD-02, RD-08, ADR-08). */
public record MazoPreparado(
        List<Carta> mazoRestante,
        CartaRegular retrato,
        String compromisoHash,
        String salHex
) {

    public MazoPreparado {
        mazoRestante = List.copyOf(mazoRestante);
    }
}
