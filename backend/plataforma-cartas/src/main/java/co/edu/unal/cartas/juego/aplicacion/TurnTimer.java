package co.edu.unal.cartas.juego.aplicacion;

import co.edu.unal.cartas.juego.api.ITurnClock;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.TurnoExpirado;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** TurnTimer (RD-11, R11): mantiene la fecha límite absoluta de 15 s por mesa y emite {@link TurnoExpirado}. */
@Service
public final class TurnTimer implements ITurnClock {

    private record RelojMesa(int posicion, long versionTurno, Instant venceEn) {
    }

    private final Map<UUID, RelojMesa> relojes = new ConcurrentHashMap<>();
    private final IDomainEventPublisher eventos;

    public TurnTimer(IDomainEventPublisher eventos) {
        this.eventos = eventos;
    }

    @Override
    public Instant iniciarTurno(UUID idPartida, int posicion, long versionTurno) {
        Instant vencimiento = Instant.now().plusSeconds(DURACION_TURNO_SEGUNDOS);
        relojes.put(idPartida, new RelojMesa(posicion, versionTurno, vencimiento));
        return vencimiento;
    }

    @Override
    public Optional<Instant> vencimientoDe(UUID idPartida) {
        RelojMesa reloj = relojes.get(idPartida);
        return reloj == null ? Optional.empty() : Optional.of(reloj.venceEn());
    }

    @Override
    public boolean verificarVencimiento(UUID idPartida, Instant ahora) {
        RelojMesa reloj = relojes.get(idPartida);
        if (reloj == null || ahora.isBefore(reloj.venceEn())) {
            return false;
        }
        relojes.remove(idPartida, reloj);
        eventos.publicar(new TurnoExpirado(idPartida, reloj.posicion(), reloj.versionTurno()));
        return true;
    }

    @Override
    public void cancelar(UUID idPartida) {
        relojes.remove(idPartida);
    }
}
