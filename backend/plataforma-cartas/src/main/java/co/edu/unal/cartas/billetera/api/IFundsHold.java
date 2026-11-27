package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto para congelar y liberar entrada, colchón de garantía y recompras (G1, RD-40, RD-43). */
public interface IFundsHold {

    boolean congelarGarantia(UUID idPartida, int posicion, UUID idJugador, BigDecimal entrada, BigDecimal colchon);

    boolean congelarRecompra(UUID idPartida, int posicion, UUID idJugador, int numeroVida, BigDecimal montoRecompra);

    BigDecimal liberarGarantia(UUID idPartida, int posicion, UUID idJugador);

    BigDecimal saldoGarantia(UUID idPartida, int posicion);
}
