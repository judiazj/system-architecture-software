package co.edu.unal.cartas.mesa.aplicacion;

import co.edu.unal.cartas.billetera.api.IFundsHold;
import co.edu.unal.cartas.mesa.api.ISeatRevocation;
import co.edu.unal.cartas.mesa.dominio.Asiento;
import co.edu.unal.cartas.mesa.dominio.EstadoAsiento;
import co.edu.unal.cartas.mesa.dominio.Partida;
import co.edu.unal.cartas.mesa.dominio.RepositorioPartidas;
import co.edu.unal.cartas.transversal.eventos.SolvenciaInsuficiente;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/** SeatRevocation (RD-15, RD-43, CU-25, CU-28): retira o expulsa un asiento liberando el colchón restante. */
@Service
public final class SeatRevocation implements ISeatRevocation {

    private final RepositorioPartidas partidas;
    private final IFundsHold fondos;

    public SeatRevocation(RepositorioPartidas partidas, IFundsHold fondos) {
        this.partidas = partidas;
        this.fondos = fondos;
    }

    @Override
    public BigDecimal retirarVoluntariamente(UUID idPartida, int posicion) {
        return revocar(idPartida, posicion, EstadoAsiento.RETIRADO);
    }

    @Override
    public BigDecimal expulsar(UUID idPartida, int posicion, String motivo) {
        return revocar(idPartida, posicion, EstadoAsiento.EXPULSADO);
    }

    @EventListener
    public void alDetectarSolvenciaInsuficiente(SolvenciaInsuficiente evento) {
        revocar(evento.idPartida(), evento.posicion(), EstadoAsiento.EXPULSADO);
    }

    private BigDecimal revocar(UUID idPartida, int posicion, EstadoAsiento estadoDestino) {
        Partida partida = partidas.buscar(idPartida)
                .orElseThrow(() -> new IllegalArgumentException("Partida inexistente: " + idPartida));
        Optional<Asiento> asiento = partida.actualizarEstadoAsiento(posicion, estadoDestino);
        if (asiento.isEmpty()) {
            throw new IllegalArgumentException("No existe asiento ocupado en la posición " + posicion);
        }
        partidas.guardar(partida);
        return fondos.liberarGarantia(idPartida, posicion, asiento.get().idJugador());
    }
}
