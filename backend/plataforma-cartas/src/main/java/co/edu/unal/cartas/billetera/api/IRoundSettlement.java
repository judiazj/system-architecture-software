package co.edu.unal.cartas.billetera.api;

/** Puerto de liquidación idempotente de condiciones de ronda (RD-38, R03, ADR-09). */
public interface IRoundSettlement {

    boolean liquidarRonda(SolicitudLiquidacion solicitud);
}
