package co.edu.unal.cartas.web.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración central de OpenAPI 3 / Swagger UI (disponible en /swagger-ui.html y /v3/api-docs).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI plataformaCartasOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Plataforma Digital de Cartas y Micro-Apuestas — API MVP")
                        .version("0.1.0")
                        .description("""
                                API REST y contratos de comandos del monolito modular con microkernel de reglas \
                                (Juego Normal Clásico 4-3-3 y Juego Apuntado a 51/101 puntos).
                                
                                **Tiempo real (ADR-07):** WebSocket STOMP en `/ws`, comandos en `/app/mesas/{idPartida}/*`, \
                                vistas privadas por asiento en `/user/queue/mesa` y eventos públicos en `/topic/mesas/{idPartida}`.
                                """)
                        .contact(new Contact()
                                .name("Equipo Arquitectura de Software · UNAL Medellín")
                                .email("judiazj@unal.edu.co"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Entorno local MVP")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token OIDC emitido por Keycloak (perfil producción)")));
    }
}
