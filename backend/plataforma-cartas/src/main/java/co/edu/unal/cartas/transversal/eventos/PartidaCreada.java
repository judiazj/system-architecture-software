package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record PartidaCreada(UUID idPartida, String codigoTipoMesa, UUID idAdministrador) implements EventoDominio {
}
