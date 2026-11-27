# ADR-08: Barajar con un generador criptográfico verificable

## Estado

Accepted. Renumerado desde ADR-07 al consolidar la serie principal ADR-01 a ADR-05.

## Contexto

El barajado manual es manipulable y el dinero exige equidad demostrable (RD-08, RF37). Los jugadores deben poder comprobar, al terminar la partida, que el orden del mazo no cambió después del reparto.

Alternativas evaluadas:

1. `java.util.Random`: predecible.
2. `SecureRandom` sin compromiso: seguro, pero no verificable.
3. `SecureRandom` con esquema de compromiso y revelación (commit-reveal).
4. Aleatoriedad externa (baliza pública o VRF): verificable, pero con dependencia externa y latencia.

## Decisión

Se adopta la alternativa 3: Fisher-Yates con `SecureRandom`. Antes del reparto se publica SHA-256(orden del mazo ‖ sal) y al final de la partida se revelan el orden y la sal.

## Consecuencias

- **Positivas:** verificable por cualquier jugador con costo casi nulo.
- **Negativas:** el servidor conoce el orden durante la partida, así que no protege frente a un operador malicioso en tiempo real; la sal debe custodiarse en OpenBao.

## Cumplimiento (Compliance)

- Prueba que recalcula el hash de cada partida finalizada y lo compara con el publicado.
- Prueba estadística de uniformidad (chi-cuadrado sobre 100.000 barajados) en CI.
- ArchUnit prohíbe `java.util.Random` en el módulo Juego.

## Notas

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
