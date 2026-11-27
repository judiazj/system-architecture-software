package co.edu.unal.cartas.juego.aplicacion;

import co.edu.unal.cartas.juego.api.IDeck;
import co.edu.unal.cartas.juego.api.MazoPreparado;
import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.Joker;
import co.edu.unal.cartas.reglas.api.Palo;
import co.edu.unal.cartas.reglas.api.Valor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DeckManagementComponent (RD-02, RD-07, RD-08, RD-14, ADR-08, GOV-06):
 * construye las 108 cartas físicas, baraja con SecureRandom + Fisher-Yates,
 * genera compromiso SHA-256(orden || sal) y extrae un Retrato no Joker.
 */
@Service
public final class DeckManagement implements IDeck {

    private static final int BYTES_SAL = 32;
    private static final int COPIAS_REGULARES = 2;
    private static final int TOTAL_JOKERS = 4;

    private final SecureRandom generadorSeguro = new SecureRandom();

    @Override
    public MazoPreparado prepararMazoBarajado() {
        List<Carta> baraja = construirBarajaCompleta();
        barajarFisherYates(baraja);
        String salHex = generarSalHex();
        String compromisoHash = calcularCompromisoSha256(baraja, salHex);
        CartaRegular retrato = extraerRetratoNatural(baraja);
        return new MazoPreparado(baraja, retrato, compromisoHash, salHex);
    }

    @Override
    public List<Carta> rebarajarDescartes(List<Carta> descartes) {
        List<Carta> copia = new ArrayList<>(descartes);
        barajarFisherYates(copia);
        return List.copyOf(copia);
    }

    @Override
    public int sortearPosicionInicial(List<Integer> posicionesActivas) {
        if (posicionesActivas == null || posicionesActivas.isEmpty()) {
            throw new IllegalArgumentException("Se requiere al menos un asiento activo para sortear");
        }
        return posicionesActivas.get(generadorSeguro.nextInt(posicionesActivas.size()));
    }

    private List<Carta> construirBarajaCompleta() {
        List<Carta> cartas = new ArrayList<>(108);
        for (Palo palo : Palo.values()) {
            for (Valor valor : Valor.values()) {
                for (int copia = 1; copia <= COPIAS_REGULARES; copia++) {
                    cartas.add(new CartaRegular(valor, palo, copia));
                }
            }
        }
        for (int n = 1; n <= TOTAL_JOKERS; n++) {
            cartas.add(new Joker(n));
        }
        return cartas;
    }

    private void barajarFisherYates(List<Carta> cartas) {
        for (int i = cartas.size() - 1; i > 0; i--) {
            int j = generadorSeguro.nextInt(i + 1);
            Carta temporal = cartas.get(i);
            cartas.set(i, cartas.get(j));
            cartas.set(j, temporal);
        }
    }

    /** RD-07 [SUP]: si el Retrato extraído es un Joker, vuelve al mazo y se extrae otra carta. */
    private CartaRegular extraerRetratoNatural(List<Carta> baraja) {
        for (int i = 0; i < baraja.size(); i++) {
            if (baraja.get(i) instanceof CartaRegular regular) {
                baraja.remove(i);
                return regular;
            }
        }
        throw new IllegalStateException("La baraja no contiene cartas regulares para el Retrato");
    }

    private String generarSalHex() {
        byte[] sal = new byte[BYTES_SAL];
        generadorSeguro.nextBytes(sal);
        return HexFormat.of().formatHex(sal);
    }

    public static String calcularCompromisoSha256(List<Carta> ordenCartas, String salHex) {
        try {
            String orden = ordenCartas.stream().map(Carta::codigo).collect(Collectors.joining(","));
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((orden + "|" + salHex).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en la JVM", e);
        }
    }
}
