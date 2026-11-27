package co.edu.unal.cartas.juego.api;

import co.edu.unal.cartas.reglas.api.Carta;

import java.util.List;

/** Puerto de gestión del mazo de 108 cartas con barajado criptográfico verificable (ADR-08, GOV-06). */
public interface IDeck {

    MazoPreparado prepararMazoBarajado();

    List<Carta> rebarajarDescartes(List<Carta> descartes);

    int sortearPosicionInicial(List<Integer> posicionesActivas);
}
