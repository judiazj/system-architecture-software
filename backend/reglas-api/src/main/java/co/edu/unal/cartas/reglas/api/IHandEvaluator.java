package co.edu.unal.cartas.reglas.api;

/** Puerto del evaluador neutral de declaraciones de cierre (RD-19). */
public interface IHandEvaluator {

    EvaluacionDeclaracion evaluar(DeclaracionCierre declaracion, CartaRegular retrato);
}
