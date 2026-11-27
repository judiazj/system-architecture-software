package co.edu.unal.cartas.reglas.api;

import java.util.Objects;

/** Conversor puro de códigos textuales de carta (p. ej. "AS-DIAMANTE-1", "JOKER-2") a {@link Carta}. */
public final class CartaCodigo {

    private CartaCodigo() {
    }

    public static Carta desdeCodigo(String codigo) {
        Objects.requireNonNull(codigo, "El código de la carta es obligatorio");
        String normalizado = codigo.trim().toUpperCase();
        if (normalizado.startsWith("JOKER-")) {
            int numero = Integer.parseInt(normalizado.substring("JOKER-".length()));
            return new Joker(numero);
        }
        String[] partes = normalizado.split("-");
        if (partes.length != 3) {
            throw new IllegalArgumentException("Formato de carta inválido: " + codigo);
        }
        return new CartaRegular(Valor.valueOf(partes[0]), Palo.valueOf(partes[1]), Integer.parseInt(partes[2]));
    }
}
