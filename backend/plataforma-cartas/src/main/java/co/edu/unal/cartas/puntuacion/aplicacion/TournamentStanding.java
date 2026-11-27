package co.edu.unal.cartas.puntuacion.aplicacion;

import co.edu.unal.cartas.puntuacion.api.IStanding;
import co.edu.unal.cartas.puntuacion.api.VidaClasificacionVista;
import co.edu.unal.cartas.puntuacion.dominio.RepositorioVidas;
import co.edu.unal.cartas.puntuacion.dominio.Vida;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** TournamentStanding (RD-34, RD-35, RD-36): evalúa acumulados frente al límite 51/101 y último en pie. */
@Service
public final class TournamentStanding implements IStanding {

    private final RepositorioVidas vidas;

    public TournamentStanding(RepositorioVidas vidas) {
        this.vidas = vidas;
    }

    @Override
    public void inicializarVidas(UUID idPartida, Set<Integer> posiciones) {
        for (int posicion : posiciones) {
            vidas.guardar(idPartida, Vida.inicial(posicion));
        }
    }

    @Override
    public Set<Integer> eliminados(Map<Integer, Integer> acumuladoPorPosicion, int limitePuntos) {
        return acumuladoPorPosicion.entrySet().stream()
                .filter(e -> e.getValue() >= limitePuntos)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    /** RD-35: la recompra hereda el puntaje más alto estrictamente por debajo del límite. */
    @Override
    public int peorPuntajeVivo(Map<Integer, Integer> acumuladoPorPosicion, int limitePuntos) {
        return acumuladoPorPosicion.values().stream()
                .filter(p -> p < limitePuntos)
                .max(Integer::compare)
                .orElse(0);
    }

    @Override
    public List<VidaClasificacionVista> clasificacion(UUID idPartida, int limitePuntos) {
        return vidas.ultimasVidasPorAsiento(idPartida).stream()
                .sorted(Comparator.comparingInt(Vida::posicion))
                .map(v -> new VidaClasificacionVista(
                        v.posicion(),
                        v.numeroVida(),
                        v.puntajeInicial(),
                        v.acumulado(),
                        !v.estaViva() || v.acumulado() >= limitePuntos,
                        v.recomprasUsadas()))
                .toList();
    }
}
