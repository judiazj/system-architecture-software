package co.edu.unal.cartas.mesa.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto de retiro o expulsión de un asiento con liberación del colchón restante (RD-15, RD-43, CU-25, CU-28). */
public interface ISeatRevocation {

    BigDecimal retirarVoluntariamente(UUID idPartida, int posicion);

    BigDecimal expulsar(UUID idPartida, int posicion, String motivo);
}
