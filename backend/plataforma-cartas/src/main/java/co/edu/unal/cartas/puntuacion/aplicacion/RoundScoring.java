package co.edu.unal.cartas.puntuacion.aplicacion;

import co.edu.unal.cartas.puntuacion.api.IRoundScoring;
import co.edu.unal.cartas.puntuacion.dominio.RepositorioVidas;
import co.edu.unal.cartas.puntuacion.dominio.Vida;
import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.PuntajeRondaCalculado;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * RoundScoringComponent (RD-33, ADR-10): aplica la puntuación del plug-in activo,
 * actualiza el acumulado materializado de cada vida y publica {@link PuntajeRondaCalculado}.
 */
@Service
public final class RoundScoring implements IRoundScoring {

    private final IGameRuleResolver reglas;
    private final RepositorioVidas vidas;
    private final IDomainEventPublisher eventos;

    public RoundScoring(IGameRuleResolver reglas, RepositorioVidas vidas, IDomainEventPublisher eventos) {
        this.reglas = reglas;
        this.vidas = vidas;
        this.eventos = eventos;
    }

    @Override
    public Map<Integer, Integer> puntuar(
            UUID idPartida, int numeroRonda, String modalidad, ParametrosRegla parametros, CierreRonda cierre) {
        Map<Integer, Integer> puntos = reglas.resolver(modalidad, parametros).puntuarRonda(cierre);
        if (!puntos.isEmpty() && parametros.limitePuntos() != null) {
            actualizarVidas(idPartida, numeroRonda, parametros.limitePuntos(), puntos);
        }
        eventos.publicar(new PuntajeRondaCalculado(idPartida, numeroRonda, puntos));
        return puntos;
    }

    private void actualizarVidas(UUID idPartida, int numeroRonda, int limitePuntos, Map<Integer, Integer> puntos) {
        for (Map.Entry<Integer, Integer> entrada : puntos.entrySet()) {
            int posicion = entrada.getKey();
            Vida actual = vidas.ultimaVida(idPartida, posicion).orElseGet(() -> Vida.inicial(posicion));
            if (actual.estaViva()) {
                vidas.guardar(idPartida, actual.sumarPuntos(entrada.getValue(), numeroRonda, limitePuntos));
            }
        }
    }
}
