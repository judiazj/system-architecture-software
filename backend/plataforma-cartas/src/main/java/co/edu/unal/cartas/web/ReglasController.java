package co.edu.unal.cartas.web;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaCodigo;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ResultadoValidacion;
import co.edu.unal.cartas.web.dto.AgrupacionDto;
import co.edu.unal.cartas.web.dto.ValidarCierreDryRunRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

/** Adaptador REST de inspección del microkernel de reglas y validación en seco (RD-19, RF20, ADR-11). */
@RestController
@RequestMapping("/api/v1/reglas")
@Tag(name = "Reglas", description = "Microkernel SPI de modalidades y pre-validación de declaraciones de cierre")
public final class ReglasController {

    private final IGameRuleResolver resolver;

    public ReglasController(IGameRuleResolver resolver) {
        this.resolver = resolver;
    }

    @GetMapping("/modalidades")
    @Operation(summary = "Listar modalidades registradas por SPI",
            description = "Muestra las modalidades descubiertas dinámicamente desde plugins/*.jar sin acoplamiento en compilación (ADR-11).")
    public Map<String, Set<String>> modalidades() {
        return Map.of("modalidades", resolver.modalidadesRegistradas());
    }

    @PostMapping("/validar-cierre")
    @Operation(summary = "Pre-validar declaración de cierre (dry-run)",
            description = "Evalúa si una combinación habilita los botones «Tocar» o «Ganar» sin mutar estado de partida (RD-19, RF20).")
    public ResultadoValidacion validarCierre(@Valid @RequestBody ValidarCierreDryRunRequest req) {
        Carta retrato = CartaCodigo.desdeCodigo(req.codigoRetrato());
        if (!(retrato instanceof CartaRegular retratoRegular)) {
            throw new IllegalArgumentException("El Retrato debe ser una carta regular (RD-07)");
        }
        DeclaracionCierre declaracion = new DeclaracionCierre(
                req.agrupaciones().stream().map(AgrupacionDto::aDominio).toList(),
                req.sueltas().stream().map(CartaCodigo::desdeCodigo).toList(),
                CartaCodigo.desdeCodigo(req.descarte()),
                req.gemelaComoComodin());
        ParametrosRegla parametros = new ParametrosRegla(req.umbralSobrante(), req.limitePuntos());
        return resolver.resolver(req.modalidad(), parametros).validarCierre(declaracion, retratoRegular);
    }
}
