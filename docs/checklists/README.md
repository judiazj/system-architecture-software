# Checklists de ingeniería (Richards y Ford, 2025, cap. 24)

Tres listas cortas para lo que el pipeline **no** verifica y suele olvidarse. Lo que sí se automatiza (GOV-01 a GOV-07, CC ≤ 10, PMD, pruebas, esquema) no se repite aquí: lo garantiza `.github/workflows/`.

| Lista | Cuándo se usa | Quién la marca |
| --- | --- | --- |
| [Developer Code-Completion](code-completion.md) | Antes de abrir un pull request | Autor del cambio |
| [Unit & Functional Testing](unit-functional-testing.md) | Al escribir o revisar las pruebas de un cambio | Autor y revisor |
| [Software Release](software-release.md) | Antes de etiquetar una versión o desplegar | Responsable de la release |

Reglas de uso: una lista no supera 12 ítems; un ítem que el pipeline empiece a verificar sale de la lista; cada ítem marcado enlaza su evidencia (commit, prueba, captura o reporte).
