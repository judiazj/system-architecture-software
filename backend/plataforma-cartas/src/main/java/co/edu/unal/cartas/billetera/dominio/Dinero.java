package co.edu.unal.cartas.billetera.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Objeto de valor monetario en USD (escala 2, redondeo HALF_EVEN; CC-02, RD-05). Nunca usa double. */
public record Dinero(BigDecimal monto) {

    public static final Dinero CERO = new Dinero(BigDecimal.ZERO);

    public Dinero {
        Objects.requireNonNull(monto, "El monto monetario es obligatorio");
        monto = monto.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Dinero usd(String valor) {
        return new Dinero(new BigDecimal(valor));
    }

    public Dinero sumar(Dinero otro) {
        return new Dinero(this.monto.add(otro.monto));
    }

    public Dinero restar(Dinero otro) {
        return new Dinero(this.monto.subtract(otro.monto));
    }

    public Dinero por(int multiplicador) {
        return new Dinero(this.monto.multiply(BigDecimal.valueOf(multiplicador)));
    }

    public Dinero porcentaje(int porcentaje) {
        BigDecimal resultado = this.monto
                .multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);
        return new Dinero(resultado);
    }

    public Dinero negar() {
        return new Dinero(this.monto.negate());
    }

    public boolean esPositivo() {
        return monto.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean esMayorOIgualQue(Dinero otro) {
        return this.monto.compareTo(otro.monto) >= 0;
    }
}
