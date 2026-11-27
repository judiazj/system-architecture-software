package co.edu.unal.cartas.puntuacion.aplicacion;

import co.edu.unal.cartas.billetera.api.IFundsHold;
import co.edu.unal.cartas.puntuacion.api.IRebuy;
import co.edu.unal.cartas.puntuacion.api.IStanding;
import co.edu.unal.cartas.puntuacion.api.ResultadoRecompra;
import co.edu.unal.cartas.puntuacion.dominio.RepositorioVidas;
import co.edu.unal.cartas.puntuacion.dominio.Vida;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.RecompraRealizada;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Rebuy (RD-35, RD-36, CU-24): reincorpora a un jugador eliminado en Apuntado cobrando el 50 % de la entrada,
 * heredando el peor puntaje vivo y respetando el máximo de 2 recompras y el mínimo de 2 jugadores vivos.
 */
@Service
public final class Rebuy implements IRebuy {

    private static final int MIN_VIVOS_PARA_RECOMPRA = 2;

    private final RepositorioVidas vidas;
    private final IStanding standing;
    private final IFundsHold fondos;
    private final IDomainEventPublisher eventos;

    public Rebuy(RepositorioVidas vidas, IStanding standing, IFundsHold fondos, IDomainEventPublisher eventos) {
        this.vidas = vidas;
        this.standing = standing;
        this.fondos = fondos;
        this.eventos = eventos;
    }

    @Override
    public synchronized ResultadoRecompra recomprar(
            UUID idPartida, int posicion, UUID idJugador, BigDecimal entradaMesa, int limitePuntos, int rondaActual) {
        Optional<Vida> actualOpt = vidas.ultimaVida(idPartida, posicion);
        if (actualOpt.isEmpty() || actualOpt.get().estaViva()) {
            return ResultadoRecompra.rechazada("El jugador no se encuentra eliminado en esta partida");
        }
        Vida actual = actualOpt.get();
        if (actual.numeroVida() >= Vida.MAX_VIDAS) {
            return ResultadoRecompra.rechazada("Se alcanzó el máximo permitido de 2 recompras por jugador (RD-35)");
        }
        List<Vida> ultimas = vidas.ultimasVidasPorAsiento(idPartida);
        long vivos = ultimas.stream().filter(Vida::estaViva).count();
        if (vivos < MIN_VIVOS_PARA_RECOMPRA) {
            return ResultadoRecompra.rechazada(
                    "Las recompras están bloqueadas: queda un solo jugador vivo (RD-36)");
        }
        BigDecimal costoRecompra = entradaMesa.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_EVEN);
        int nuevaVidaNumero = actual.numeroVida() + 1;
        if (!fondos.congelarRecompra(idPartida, posicion, idJugador, nuevaVidaNumero, costoRecompra)) {
            return ResultadoRecompra.rechazada("Saldo disponible insuficiente para pagar la recompra");
        }
        Map<Integer, Integer> acumuladosVivos = ultimas.stream()
                .filter(Vida::estaViva)
                .collect(Collectors.toMap(Vida::posicion, Vida::acumulado));
        int puntajeHeredado = standing.peorPuntajeVivo(acumuladosVivos, limitePuntos);
        Vida nuevaVida = new Vida(posicion, nuevaVidaNumero, puntajeHeredado, puntajeHeredado, rondaActual + 1, null);
        vidas.guardar(idPartida, nuevaVida);
        eventos.publicar(new RecompraRealizada(idPartida, posicion, nuevaVidaNumero, puntajeHeredado));
        return ResultadoRecompra.ok(nuevaVidaNumero, puntajeHeredado);
    }
}
