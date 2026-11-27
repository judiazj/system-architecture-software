package co.edu.unal.cartas.billetera.dominio.puertos;

import co.edu.unal.cartas.billetera.dominio.Dinero;

/** Abstracción de verificación de solvencia mínima del colchón (RD-41, resuelve deriva D11). */
public interface ISolvency {

    boolean esSolvente(Dinero colchonRestante, Dinero valorToken);
}
