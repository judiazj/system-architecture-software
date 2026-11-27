package co.edu.unal.cartas.reglas.api;

import java.util.Set;

/** Puerto del registro del microkernel que resuelve plug-ins por modalidad sin acoplarlos (GOV-04). */
public interface IGameRuleResolver {

    ReglaJuego resolver(String modalidad, ParametrosRegla parametros);

    Set<String> modalidadesRegistradas();
}
