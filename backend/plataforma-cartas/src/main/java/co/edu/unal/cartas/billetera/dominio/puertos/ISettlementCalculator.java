package co.edu.unal.cartas.billetera.dominio.puertos;

import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.Transferencia;

import java.util.List;
import java.util.Map;

/** Abstracción de la calculadora de liquidación diferencial por pares (RD-38, resuelve deriva D11). */
public interface ISettlementCalculator {

    List<Transferencia> calcular(Map<Integer, Integer> tokensPorPosicion, Dinero valorToken);
}
