package co.edu.unal.cartas.mesa.aplicacion;

import co.edu.unal.cartas.mesa.api.AsientoVista;
import co.edu.unal.cartas.mesa.api.ITableSetup;
import co.edu.unal.cartas.mesa.api.PartidaVista;
import co.edu.unal.cartas.mesa.api.TipoMesaVista;
import co.edu.unal.cartas.mesa.dominio.Asiento;
import co.edu.unal.cartas.mesa.dominio.Partida;
import co.edu.unal.cartas.mesa.dominio.RepositorioPartidas;
import co.edu.unal.cartas.mesa.dominio.RepositorioTiposMesa;
import co.edu.unal.cartas.mesa.dominio.TipoMesa;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.PartidaCreada;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** TableSetup (CU-05, RF01, RD-37): crea partidas a partir del catálogo de tipos de mesa. */
@Service
public final class TableSetup implements ITableSetup {

    private final RepositorioTiposMesa tipos;
    private final RepositorioPartidas partidas;
    private final IDomainEventPublisher eventos;

    public TableSetup(RepositorioTiposMesa tipos, RepositorioPartidas partidas, IDomainEventPublisher eventos) {
        this.tipos = tipos;
        this.partidas = partidas;
        this.eventos = eventos;
    }

    @Override
    public List<TipoMesaVista> listarTiposMesa() {
        return tipos.listarActivos().stream().map(TableSetup::aVista).toList();
    }

    @Override
    public Optional<TipoMesaVista> buscarTipoMesa(String codigoTipoMesa) {
        return tipos.buscar(codigoTipoMesa).map(TableSetup::aVista);
    }

    @Override
    public PartidaVista crearPartida(String codigoTipoMesa, UUID idAdministrador, String aliasAdministrador) {
        TipoMesa tipo = tipos.buscar(codigoTipoMesa)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de mesa inexistente: " + codigoTipoMesa));
        UUID idPartida = UUID.randomUUID();
        Partida partida = new Partida(idPartida, tipo, idAdministrador);
        partidas.guardar(partida);
        eventos.publicar(new PartidaCreada(idPartida, tipo.codigo(), idAdministrador));
        return aVista(partida);
    }

    @Override
    public Optional<PartidaVista> consultarPartida(UUID idPartida) {
        return partidas.buscar(idPartida).map(TableSetup::aVista);
    }

    @Override
    public PartidaVista marcarEnCurso(UUID idPartida) {
        Partida partida = obtenerPartida(idPartida);
        partida.iniciar();
        partidas.guardar(partida);
        return aVista(partida);
    }

    @Override
    public PartidaVista marcarFinalizada(UUID idPartida) {
        Partida partida = obtenerPartida(idPartida);
        partida.finalizar();
        partidas.guardar(partida);
        return aVista(partida);
    }

    private Partida obtenerPartida(UUID idPartida) {
        return partidas.buscar(idPartida)
                .orElseThrow(() -> new IllegalArgumentException("Partida inexistente: " + idPartida));
    }

    static TipoMesaVista aVista(TipoMesa t) {
        return new TipoMesaVista(
                t.codigo(), t.modalidad(), t.nombre(), t.entrada(), t.valorToken(),
                t.limitePuntos(), t.umbralSobrante(), t.rondasColchon(), t.colchon());
    }

    static PartidaVista aVista(Partida p) {
        List<AsientoVista> asientos = p.asientos().stream().map(TableSetup::aVista).toList();
        return new PartidaVista(
                p.idPartida(), p.tipoMesa().codigo(), p.tipoMesa().modalidad(),
                p.estado().name(), p.idAdministrador(), aVista(p.tipoMesa()), asientos);
    }

    private static AsientoVista aVista(Asiento a) {
        return new AsientoVista(a.posicion(), a.idJugador(), a.alias(), a.estado().name(), a.timeouts());
    }
}
