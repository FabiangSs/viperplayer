# Phase-Based Delivery Methodology — ViPER Player

Every phase must end with all of the following. A phase is not complete until every item is done.

1. Changes applied in the repository.
2. Review of modified files.
3. Syntax and consistency check.
4. Commit with a descriptive message.
5. Push to the remote repository.
6. Automatic trigger of the corresponding GitHub Actions workflow.
7. Technical delivery report.

## Required report structure (INFORME DE ENTREGA)

- Fase: number and name.
- Objetivo.
- Archivos modificados.
- Funcionalidades agregadas.
- Correcciones.
- Pruebas realizadas.
- Compilacion (GitHub Actions result/link).
- Git: commit, branch, push confirmation.
- Pendientes.
- Riesgos.
- Proxima fase.

## Terms (not equivalent)

- Implementado: code exists.
- Probado: tests ran and passed.
- Compilado: a build produced artifacts.
- Validado en dispositivo fisico: ran on real hardware.

## Rules

- No force push.
- No overwrite existing user changes.
- No heavy local builds; real builds run in GitHub Actions.
- No fake APKs or invented test results.
- No private credentials in the repository.