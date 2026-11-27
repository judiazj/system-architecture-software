package co.edu.unal.cartas.billetera.dominio;

import co.edu.unal.cartas.billetera.dominio.puertos.ISolvency;
import org.springframework.stereotype.Component;

/** SolvencyGuard (RD-41): comprueba que el colchón restante cubre al menos una ronda (20 × valor del token). */
@Component
public final class SolvencyGuard implements ISolvency {

    public static final int TOKENS_MAXIMOS_POR_RONDA = 20;

    @Override
    public boolean esSolvente(Dinero colchonRestante, Dinero valorToken) {
        Dinero minimoRequerido = valorToken.por(TOKENS_MAXIMOS_POR_RONDA);
        return colchonRestante.esMayorOIgualQue(minimoRequerido);
    }
}
