package co.edu.unal.cartas.juego.api;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Puerto del temporizador autoritativo de 15 segundos por turno (RD-11, R11). */
public interface ITurnClock {

    int DURACION_TURNO_SEGUNDOS = 15;

    Instant iniciarTurno(UUID idPartida, int posicion, long versionTurno);

    Optional<Instant> vencimientoDe(UUID idPartida);

    boolean verificarVencimiento(UUID idPartida, Instant ahora);

    void cancelar(UUID idPartida);
}
