package co.edu.unal.cartas.fixtures.reglas.validacion;

/** Violación de GOV-03: once decisiones encadenadas dan CC = 12. */
public class ValidadorEnredado {

    public String clasificar(int puntos) {
        if (puntos == 0) { return "perfecto"; }
        if (puntos == 1) { return "uno"; }
        if (puntos == 2) { return "dos"; }
        if (puntos == 3) { return "tres"; }
        if (puntos == 4) { return "cuatro"; }
        if (puntos == 5) { return "cinco"; }
        if (puntos == 6) { return "seis"; }
        if (puntos == 7) { return "siete"; }
        if (puntos == 8) { return "ocho"; }
        if (puntos == 9) { return "nueve"; }
        if (puntos == 10) { return "diez"; }
        return "fuera de rango";
    }
}
