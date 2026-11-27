package co.edu.unal.cartas.billetera.dominio;

/** Transferencia diferencial calculada entre dos asientos tras una ronda (RD-38). */
public record Transferencia(int posicionOrigen, int posicionDestino, Dinero monto) {
}
