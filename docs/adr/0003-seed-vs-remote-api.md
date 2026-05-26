# ADR-0003: Datos sembrados localmente en lugar de API remota

**Estado:** Aceptado
**Fecha:** 2026-05-26
**Autores:** Gustavo Adolfo Ordóñez Aguilar, Nicolás Sánchez

## Contexto

Una iteración anterior del MVP utilizaba `JSONPlaceholder` (`https://jsonplaceholder.typicode.com/todos`) como fuente de datos para alimentar la pantalla de listado. Esta decisión tenía un problema crítico: los datos devueltos eran **Lorem ipsum en latín** con título "todo" y campo `completed`, sin ninguna relación con el dominio de micro pasantías. Esto producía dos efectos negativos:

1. **Disonancia de producto:** la app se presentaba como "MicroInternships — plataforma de micro pasantías" pero la pantalla principal mostraba "delectus aut autem", "quis ut nam facilis", etc.
2. **Dependencia de red:** sin Internet la app quedaba en estado `Error` permanente, incluso en una sustentación académica donde la red puede ser inestable.

## Decisión

Se reemplaza el cableado a `JSONPlaceholder` por un **`DatabaseSeeder`** que pre-carga la base Room local con datos realistas en español colombiano la primera vez que se ejecuta la app:

- **4 usuarios sembrados** representando estudiantes reales de UDES, UNAB y UIS (universidades santandereanas).
- **12 micro pasantías** con títulos, descripciones, categorías y pagos en COP coherentes con el contexto estudiantil (Diseño de logo $50.000, Tutoría de Cálculo $40.000, Edición de TikTok $35.000, etc.).

Retrofit + OkHttp permanecen en el classpath para demostrar la decisión arquitectónica de tener la integración con red lista, pero ya no se invocan en runtime.

## Consecuencias

**Positivas:**
- La demo es **coherente como producto**: lo que el README promete es lo que el usuario ve.
- **Funciona offline**: clave para sustentaciones presenciales y para reviewers que no tienen acceso al backend.
- **Datos pedagógicamente útiles**: cada categoría tiene al menos una tarea de ejemplo, las pruebas manuales son ricas.
- **El flujo end-to-end es realista**: usuario sembrado → login con `demo123` → ve las 12 tareas → publica una propia → la nueva tarea convive con las semilla en la misma fuente Room.

**Negativas:**
- No demuestra integración real con un backend en producción.
- Si los datos semilla cambian, requiere bump de `database version` o limpiar storage.

**Neutras:**
- La interfaz `TareaRepository` se mantiene idéntica, así que migrar a una API real (`TareaRepositoryRemoteImpl`) solo requiere swap en el módulo Hilt.

## Alternativas descartadas

- **Mock server local con MockWebServer:** añade complejidad sin beneficio sobre el seed para un MVP single-device.
- **Mantener JSONPlaceholder + filtro:** filtrar Lorem ipsum no soluciona la falta de campos del dominio (categoría, pago en COP, publicador).

## Referencias

- ADR-0001 (Clean Architecture)
- Archivo `core/data/local/seed/DatabaseSeeder.kt`
