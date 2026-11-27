package co.edu.unal.cartas;

import co.edu.unal.cartas.reglas.api.IClaimValidation;
import co.edu.unal.cartas.reglas.api.IConditionAward;
import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ITieBreak;
import co.edu.unal.cartas.reglas.condiciones.ConditionAward;
import co.edu.unal.cartas.reglas.condiciones.ConditionClaimValidator;
import co.edu.unal.cartas.reglas.condiciones.ConditionTieBreaker;
import co.edu.unal.cartas.reglas.nucleo.GameRuleResolver;
import co.edu.unal.cartas.reglas.nucleo.HandEvaluator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Composición Spring del microkernel de reglas (deriva D10, ADR-11).
 * Mantiene el paquete {@code reglas.*} 100 % libre de dependencias de Spring/Jakarta (GOV-04).
 */
@Configuration
public class ReglasConfiguracion {

    @Bean
    public IHandEvaluator handEvaluator() {
        return new HandEvaluator();
    }

    @Bean
    public IGameRuleResolver gameRuleResolver(
            IHandEvaluator handEvaluator,
            @Value("${cartas.reglas.directorio-plugins:plugins}") String directorioPlugins) {
        Path ruta = Path.of(directorioPlugins);
        if (!Files.isDirectory(ruta) && Files.isDirectory(Path.of("../plugins"))) {
            ruta = Path.of("../plugins");
        }
        return new GameRuleResolver(handEvaluator, ruta, Set.of());
    }

    @Bean
    public IClaimValidation claimValidation() {
        return new ConditionClaimValidator();
    }

    @Bean
    public ITieBreak tieBreak() {
        return new ConditionTieBreaker();
    }

    @Bean
    public IConditionAward conditionAward() {
        return new ConditionAward();
    }
}
