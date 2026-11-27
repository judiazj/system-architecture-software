package co.edu.unal.cartas.reglas.api;

import java.util.Objects;

/**
 * Patrón Template Method de validación compartido por los plug-ins: el orden de los pasos es fijo
 * (agrupaciones → sobrante vs. umbral → tipo de cierre) y cada modalidad define puntuación y fin de partida.
 */
public abstract class ReglaBase implements ReglaJuego {

    protected final ParametrosRegla parametros;
    private final IHandEvaluator evaluador;

    protected ReglaBase(ParametrosRegla parametros, IHandEvaluator evaluador) {
        this.parametros = Objects.requireNonNull(parametros, "Los parámetros de regla son obligatorios");
        this.evaluador = Objects.requireNonNull(evaluador, "El evaluador de manos es obligatorio");
    }

    @Override
    public final ResultadoValidacion validarCierre(DeclaracionCierre declaracion, CartaRegular retrato) {
        EvaluacionDeclaracion evaluacion = evaluador.evaluar(declaracion, retrato);
        if (!evaluacion.agrupacionesValidas()) {
            return ResultadoValidacion.rechazado(evaluacion.motivo());
        }
        if (evaluacion.puntosSobrantes() > parametros.umbralSobrante()) {
            return ResultadoValidacion.rechazado(
                    "El sobrante (" + evaluacion.puntosSobrantes() + " pts) supera el umbral permitido de "
                            + parametros.umbralSobrante() + " pts");
        }
        return ResultadoValidacion.aceptado(tipoDeCierre(evaluacion), evaluacion.puntosSobrantes());
    }

    protected TipoCierre tipoDeCierre(EvaluacionDeclaracion evaluacion) {
        if (evaluacion.empintado()) {
            return TipoCierre.EMPINTADO;
        }
        return evaluacion.puntosSobrantes() == 0 ? TipoCierre.PERFECTO : TipoCierre.TOQUE;
    }
}
