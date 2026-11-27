package co.edu.unal.cartas.unit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba integrada del arranque Spring Boot 4 + perfil dev + Swagger/OpenAPI 3 + endpoints REST v1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ApiYSwaggerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void swaggerOpenApiJsonExponeTodosLosEndpointsDelMvp() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Plataforma Digital de Cartas y Micro-Apuestas")))
                .andExpect(content().string(containsString("/api/v1/mesas/tipos")))
                .andExpect(content().string(containsString("/api/v1/billetera/saldos/{idJugador}")))
                .andExpect(content().string(containsString("/api/v1/reglas/modalidades")));
    }

    @Test
    void endpointsCatalogoMesasYModalidadesMicrokernelRespondenOk() throws Exception {
        mockMvc.perform(get("/api/v1/mesas/tipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/v1/reglas/modalidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modalidades", hasSize(2)));
    }

    @Test
    void dryRunValidarCierreBloqueaSobranteMayorQueCinco() throws Exception {
        String body = """
                {
                  "modalidad": "NORMAL",
                  "umbralSobrante": 5,
                  "limitePuntos": null,
                  "codigoRetrato": "Q-CORAZON-1",
                  "agrupaciones": [
                    {"tipo": "MISMO_VALOR", "cartas": ["DOS-DIAMANTE-1", "DOS-CORAZON-1", "DOS-PICA-1"]},
                    {"tipo": "MISMO_VALOR", "cartas": ["NUEVE-DIAMANTE-1", "NUEVE-CORAZON-1", "NUEVE-PICA-1"]},
                    {"tipo": "MISMO_VALOR", "cartas": ["J-DIAMANTE-1", "J-PICA-1", "J-TREBOL-1"]}
                  ],
                  "sueltas": ["SEIS-PICA-1"],
                  "descarte": "AS-TREBOL-1",
                  "gemelaComoComodin": false
                }
                """;
        mockMvc.perform(post("/api/v1/reglas/validar-cierre")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(false));
    }
}
