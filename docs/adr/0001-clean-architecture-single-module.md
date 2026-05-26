# ADR-0001: Clean Architecture en módulo único con separación por paquetes

**Estado:** Aceptado
**Fecha:** 2026-05-26
**Autores:** Gustavo Adolfo Ordóñez Aguilar, Nicolás Sánchez

## Contexto

El proyecto MicroInternships requiere una arquitectura que permita evolucionar el MVP a producto en producción sin reescrituras costosas. El equipo es pequeño (dos estudiantes) y la entrega del proyecto integrador es académica con fechas estrictas. Las opciones evaluadas fueron:

1. Arquitectura plana (Activity → API directo, sin capas)
2. MVVM clásico con repositorios pero sin separación de dominio
3. Clean Architecture multi-módulo Gradle (`:core:domain`, `:core:data`, `:feature:home`, …)
4. Clean Architecture **single-module con separación por paquetes**

## Decisión

Se adopta la opción **4: Clean Architecture en un único módulo Gradle con separación estricta por paquetes**:

```
com.nicolas.microinternships/
├── core/
│   ├── domain/    ← modelos puros, repos como interfaces, use cases
│   ├── data/      ← Room, DataStore, impl de repos
│   └── ui/        ← tema, componentes compartidos, estados UI
├── feature/       ← una carpeta por pantalla (home, add, detail, profile, auth/*)
├── navigation/    ← grafo Compose Navigation
└── di/            ← módulos Hilt
```

La capa `domain` no depende de Android ni de ninguna librería externa. La capa `data` implementa las interfaces de `domain`. Las capas `feature` solo consumen use cases (no toca repos directamente). La inyección se hace con Hilt.

## Consecuencias

**Positivas:**
- Reglas de negocio testeables sin Robolectric (puro JUnit).
- Sustitución trivial del backend: hoy Room, mañana Firestore/REST sin tocar la capa de presentación.
- Onboarding rápido: cualquier dev nuevo abre una `feature/*` y ve todo el contexto local.
- Tiempos de build razonables (un solo módulo evita el costo de coordinación inter-modular).

**Negativas:**
- Sin barreras de Gradle, un dev distraído podría importar `data` desde `feature` (se mitiga con revisión de código y eventualmente con `detekt`/`konsist`).
- Si el equipo crece o el proyecto se vuelve grande, migrar a multi-módulo será un refactor (no destructivo: mismos paquetes).

**Neutras:**
- El costo de migrar a multi-módulo más adelante es bajo porque las fronteras ya están dibujadas por paquete.

## Alternativas descartadas

- **Multi-módulo Gradle:** demasiado overhead para un equipo de dos personas con deadline académico de un semestre. Aporta beneficios reales solo a partir de 5+ desarrolladores trabajando en features paralelas.
- **MVVM sin dominio:** funciona para CRUDs simples pero acopla validaciones a ViewModels, complica las pruebas y empuja la complejidad a `Activity`/`Composable`.

## Referencias

- Uncle Bob, "The Clean Architecture" (2012)
- Android Developers, "Guide to app architecture"
