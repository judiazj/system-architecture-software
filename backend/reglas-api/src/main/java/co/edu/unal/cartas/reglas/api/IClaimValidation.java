package co.edu.unal.cartas.reglas.api;

import java.util.List;

/** Puerto de validación de reclamos de condiciones (RD-25, RD-29). */
public interface IClaimValidation {

    boolean esValido(CodigoCondicion condicion, List<Carta> cartasMostradas, CartaRegular retrato);
}
