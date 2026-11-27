package co.edu.unal.cartas.mesa.infra.persistencia;

import co.edu.unal.cartas.mesa.dominio.RepositorioTiposMesa;
import co.edu.unal.cartas.mesa.dominio.TipoMesa;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Catálogo inicial de tipos de mesa alineado 1:1 con V3__catalogos.sql (RD-37). */
@Repository
public class RepositorioTiposMesaCatalogo implements RepositorioTiposMesa {

    private final Map<String, TipoMesa> catalogo = new LinkedHashMap<>();

    public RepositorioTiposMesaCatalogo() {
        registrar(new TipoMesa("NORMAL-BASICA", "NORMAL", "Normal básica",
                new BigDecimal("2.00"), new BigDecimal("0.50"), null, 5, 1));
        registrar(new TipoMesa("NORMAL-ALTA", "NORMAL", "Normal alta",
                new BigDecimal("10.00"), new BigDecimal("1.00"), null, 5, 1));
        registrar(new TipoMesa("APUNTADO-51", "APUNTADO", "Apuntado a 51",
                new BigDecimal("5.00"), new BigDecimal("0.50"), 51, 5, 3));
        registrar(new TipoMesa("APUNTADO-101", "APUNTADO", "Apuntado a 101",
                new BigDecimal("10.00"), new BigDecimal("1.00"), 101, 5, 3));
    }

    private void registrar(TipoMesa tipo) {
        catalogo.put(tipo.codigo(), tipo);
    }

    @Override
    public Optional<TipoMesa> buscar(String codigo) {
        return Optional.ofNullable(catalogo.get(codigo));
    }

    @Override
    public List<TipoMesa> listarActivos() {
        return List.copyOf(catalogo.values());
    }
}
