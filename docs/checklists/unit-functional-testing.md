# Unit & Functional Testing Checklist

Casos críticos del dominio cubiertos en la suite automatizada (51 pruebas backend JUnit 5/ArchUnit + 28 pruebas frontend Vitest).

| ID | Caso a cubrir | Regla | Evidencia en suite automatizada | ✔ |
| --- | --- | --- | --- | --- |
| TF-01 | Valores límite del sobrante: 0, 5 y 6 con umbral 5 (≤ 5); 4 y 5 con umbral 4 (< 5). | RD-19, ESC-02 | `ReglasDeCierreTest.tf01ValoresLimiteDelSobranteYParametrosReglaD2`, `ApiYSwaggerIntegrationTest` | ✔ |
| TF-02 | Límite del Apuntado exacto: acumulado = 51 / 101 elimina; 100 no elimina; acumulado negativo sin piso. | RD-33, RD-34 | `JuegoYPuntuacionTest.tf02LimiteExactoYAcumuladosNegativos` | ✔ |
| TF-03 | Escaleras circulares J-Q-K-A y K-A-2-3; escalera de 10; escalera con comodines en los extremos. | RD-17 | `ReglasDeCierreTest.tf03EscalerasCircularesYComodinesEnExtremos` | ✔ |
| TF-04 | Grupo de 8 naturales + 2 comodines (válido) y cuarta solo de comodines. | RD-16, RD-18 | `ReglasDeCierreTest.tf04GrupoOchoNaturalesMasDosComodinesYCuartaSoloComodines` | ✔ |
| TF-05 | Gemela del Retrato usada y no usada como comodín; el Retrato mismo nunca es comodín. | RD-07 | `ReglasDeCierreTest.tf05GemelaDelRetratoOpcionalYRetratoNuncaEsComodin` | ✔ |
| TF-06 | Declaraciones mal formadas: cartas repetidas, tamaño incorrecto, cartas que no están en la mano (D3). | RD-19, deriva D3 | `ReglasDeCierreTest.tf06RechazaCartasRepetidasOTamanoIncorrecto`, `TurnOrchestratorTest` | ✔ |
| TF-07 | Condiciones: Novena/Décima con comodines; Quinta con comodín inválida; catálogo V3, jerarquía y apilamiento de cuartas. | RD-18, RD-29, RD-30 | `CondicionesYDesempateTest` (4 pruebas) + `condicionesCatalog.test.ts` | ✔ |
| TF-08 | Liquidación: ejemplo RD-38 (A +5, B −1, C −4), suma cero, reintento sin doble pago, rake 5 % HALF_EVEN, recarga express. | RD-38, RD-39, R03 | `BilleteraYLiquidacionTest` (3 pruebas) + `useWallet.test.ts` | ✔ |
| TF-09 | Turno: comando con `versionTurno` vencido; desconexión (el siguiente roba obligatoriamente del mazo). | RD-11, RD-13 | `TurnOrchestratorTest.flujoTurnoVistasPrivadasVersionTurnoDesconexionYD3` | ✔ |
| TF-10 | Barajado verificable 108 cartas con compromiso SHA-256 y rebarajado conservando tope del descarte. | RD-08, RD-14 | `JuegoYPuntuacionTest.mazoVerificableContiene108CartasYHashSha256`, `EstadoMesa.extraerDescartesParaRebarajar` | ✔ |
| TF-11 | Recompra con un solo vivo (bloqueada), recompra válida heredando peor puntaje vivo y tercera recompra (rechazada). | RD-35, RD-36 | `JuegoYPuntuacionTest.tf11RecompraConUnSoloVivoBloqueadaYTerceraRecompraRechazada` | ✔ |
| TF-12 | Caracteres especiales en el alias (tildes, ñ) y alias de 30 caracteres exactos. | RF11 | `JuegoYPuntuacionTest.tf12AliasConCaracteresEspecialesYLongitudTreinta` | ✔ |
