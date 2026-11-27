package co.edu.unal.cartas.juego.api;

import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto principal de comandos del turno (ITableCommands).
 * Todos los comandos de turno verifican {@code versionTurno} para controlar connascence de tiempo (CC-04).
 */
public interface ITableCommands {

    ResultadoComando iniciarRonda(UUID idPartida);

    ResultadoComando robarDelMazo(UUID idPartida, int posicion, long versionTurno);

    ResultadoComando tomarDescarte(UUID idPartida, int posicion, long versionTurno);

    ResultadoComando descartar(UUID idPartida, int posicion, long versionTurno, String codigoCarta);

    ResultadoComando jalarRetrato(UUID idPartida, int posicion, long versionTurno);

    ResultadoComando reclamarCondicion(
            UUID idPartida, int posicion, long versionTurno, CodigoCondicion condicion, List<String> codigosCartas);

    ResultadoComando declararCierre(
            UUID idPartida, int posicion, long versionTurno, DeclaracionCierre declaracion);

    ResultadoComando ultimaOportunidad(
            UUID idPartida, int posicion, long versionTurno, boolean robarYReemplazar, String codigoCartaDescarte);

    ResultadoComando procesarTimeout(UUID idPartida, int posicion, long versionTurno);

    ResultadoComando procesarDesconexion(UUID idPartida, int posicion);

    Optional<VistaPrivadaMesa> vistaPrivada(UUID idPartida, int posicion);
}
