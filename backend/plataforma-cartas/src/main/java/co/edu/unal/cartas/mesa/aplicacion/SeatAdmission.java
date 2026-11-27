package co.edu.unal.cartas.mesa.aplicacion;

import co.edu.unal.cartas.billetera.api.IFundsHold;
import co.edu.unal.cartas.mesa.api.ISeatAdmission;
import co.edu.unal.cartas.mesa.dominio.Asiento;
import co.edu.unal.cartas.mesa.dominio.EstadoAsiento;
import co.edu.unal.cartas.mesa.dominio.Partida;
import co.edu.unal.cartas.mesa.dominio.RepositorioPartidas;
import co.edu.unal.cartas.mesa.dominio.RepositorioTiposMesa;
import co.edu.unal.cartas.mesa.dominio.TipoMesa;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/** SeatAdmission (CU-06, G1, RD-40): admite al jugador solo si Billetera congela entrada + colchón. */
@Service
public final class SeatAdmission implements ISeatAdmission {

    private final RepositorioTiposMesa tipos;
    private final RepositorioPartidas partidas;
    private final IFundsHold fondos;

    public SeatAdmission(RepositorioTiposMesa tipos, RepositorioPartidas partidas, IFundsHold fondos) {
        this.tipos = tipos;
        this.partidas = partidas;
        this.fondos = fondos;
    }

    @Override
    public boolean admitir(UUID idPartida, String codigoTipoMesa, int posicion, UUID idJugador) {
        return admitir(idPartida, codigoTipoMesa, posicion, idJugador, "Jugador-" + posicion);
    }

    @Override
    public boolean admitir(UUID idPartida, String codigoTipoMesa, int posicion, UUID idJugador, String alias) {
        TipoMesa tipo = tipos.buscar(codigoTipoMesa)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de mesa inexistente: " + codigoTipoMesa));
        Optional<Partida> encontrada = partidas.buscar(idPartida);
        boolean congelado = fondos.congelarGarantia(idPartida, posicion, idJugador, tipo.entrada(), tipo.colchon());
        if (!congelado) {
            return false;
        }
        encontrada.ifPresent(partida -> {
            partida.agregarAsiento(new Asiento(posicion, idJugador, alias, EstadoAsiento.ACTIVO, 0));
            partidas.guardar(partida);
        });
        return true;
    }
}
