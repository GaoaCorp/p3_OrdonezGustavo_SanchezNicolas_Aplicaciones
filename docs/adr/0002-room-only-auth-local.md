# ADR-0002: Autenticación 100% local con Room + DataStore

**Estado:** Aceptado
**Fecha:** 2026-05-26
**Autores:** Gustavo Adolfo Ordóñez Aguilar, Nicolás Sánchez

## Contexto

MicroInternships necesita un flujo de autenticación para que cada usuario tenga su sesión y pueda publicar tareas a su nombre. Como MVP académico, no hay backend desplegado ni presupuesto para integrar un proveedor gestionado.

Opciones evaluadas:

1. **Firebase Authentication** (gestionado por Google)
2. **Auth0 / Supabase Auth** (gestionados por terceros)
3. **Backend propio en producción** (Spring/Node + JWT)
4. **Auth local con Room** (usuarios en SQLite, sesión en DataStore)

## Decisión

Se adopta la opción **4: Autenticación 100% local con Room + DataStore**, con `PasswordHasher` usando SHA-256 + salt aleatorio de 16 bytes.

Esquema:
- `UsuarioEntity` en Room con `passwordHash` (formato `saltHex:hashHex`).
- `SessionManager` persiste `current_user_id: Long` en `DataStore<Preferences>`.
- `AuthRepository` ofrece `login`, `register`, `logout`, `observeCurrentUser`.

## Consecuencias

**Positivas:**
- Cero dependencias externas; la app funciona offline desde la primera ejecución.
- El flujo es 100% testeable con JUnit + MockK.
- El reviewer académico puede ejecutar la app sin configurar consolas externas.
- Pedagógicamente muestra conocimiento de Room, DataStore, Coroutines y hashing.

**Negativas:**
- No hay recuperación de contraseña real (no hay servidor que envíe email).
- Las cuentas viven solo en el dispositivo: si se desinstala la app, se pierden.
- SHA-256 con un solo salt es **suficiente para un MVP educativo** pero no es estándar de producción: en producción se debe migrar a Argon2id o BCrypt con cost factor ajustable.

**Neutras:**
- La interfaz `AuthRepository` está diseñada para que cambiar la implementación a Firebase Auth o backend propio sea swap de `AuthRepositoryImpl` sin tocar dominio ni UI.

## Roadmap de migración

Para producción, la transición a Firebase Auth implicaría:
1. Reemplazar `AuthRepositoryImpl` por `FirebaseAuthRepositoryImpl`.
2. Ajustar el módulo Hilt `RepositoryModule`.
3. Mantener `SessionManager` o eliminarlo (Firebase mantiene la sesión).

Ningún `ViewModel` ni `Screen` requeriría cambios.

## Referencias

- ADR-0001 (Clean Architecture)
- OWASP Password Storage Cheat Sheet
