<div align="center">

# MicroInternships

### Micro pasantías P2P para estudiantes universitarios

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.02-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/targetSdk-34-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-blue)

**Proyecto Integrador Final · Aplicaciones Móviles · UDES 2026**

</div>

---

## 👥 Autores

| Nombre | Rol |
|---|---|
| **Gustavo Adolfo Ordóñez Aguilar** | Arquitectura, dominio, datos, UI |
| **Nicolás Sánchez** | Features, navegación, pruebas |

**Curso:** Aplicaciones Móviles · Ingeniería de Sistemas
**Universidad:** Universidad de Santander (UDES) — Cúcuta, Colombia
**Profesor:** Ing. Jhonatan Rey
**Período:** 2026

---

## 📸 Capturas

<div align="center">

| Bienvenida | Inicio | Detalle |
|---|---|---|
| ![Welcome](docs/screenshots/welcome.png) | ![Home](docs/screenshots/home.png) | ![Detail](docs/screenshots/detail.png) |

</div>

---

## 🎯 Problem Statement

Los estudiantes universitarios enfrentan una paradoja al graduarse: las empresas piden experiencia laboral, pero ninguna les ofrece oportunidades sin experiencia previa. Las plataformas existentes (Upwork, Fiverr) están diseñadas para profesionales y cobran comisiones del 20%, lo cual es alto para el bolsillo estudiantil. Las bolsas universitarias (Handshake) solo ofrecen empleos formales, sin micro tareas ni colaboración entre pares.

**MicroInternships** es una plataforma P2P de micro pasantías para estudiantes: cualquier estudiante puede publicar una micro tarea (diseño, programación, marketing, redacción, tutoría) y cualquier otro estudiante puede postularse, realizarla y construir su portafolio verificable. Comisión baja (5–10%), modelo freemium, enfoque 100% estudiantil desde el día uno.

---

## 🚀 Quick Start

### Requisitos
- **Android Studio Hedgehog (2023.1.1)** o superior
- **JDK 17**
- Emulador o dispositivo con **Android 7.0 (API 24)** o superior

### Pasos
```bash
# 1. Clonar / descomprimir el proyecto
cd MicroInternships

# 2. Abrir en Android Studio (File → Open → seleccionar carpeta raíz)

# 3. Esperar Gradle sync (descarga dependencias ~3-5 min la primera vez)

# 4. Correr en el emulador (Pixel 7 API 34 recomendado)
./gradlew installDebug

# o desde Android Studio: botón ▶ Run
```

### Credenciales de prueba

La primera vez que se ejecuta la app, el `DatabaseSeeder` pre-carga 4 usuarios. Cualquiera sirve:

| Email | Password | Universidad |
|---|---|---|
| `gustavo@udes.edu.co` | `demo123` | UDES |
| `nicolas@udes.edu.co` | `demo123` | UDES |
| `mcamila@unab.edu.co` | `demo123` | UNAB |
| `jdperez@uis.edu.co` | `demo123` | UIS |

También puedes crear una cuenta nueva desde la pantalla de registro.

---

## 🏗️ Arquitectura

**Clean Architecture single-module con separación estricta por paquetes** (ver [ADR-0001](docs/adr/0001-clean-architecture-single-module.md)).

```
┌─────────────────────────────────────────────────────┐
│                     PRESENTATION                     │
│  feature/{welcome, login, register, home, add,      │
│           detail, profile} + navigation             │
│                  Screens + ViewModels                │
└──────────────────────┬──────────────────────────────┘
                       │  use cases
                       ▼
┌─────────────────────────────────────────────────────┐
│                       DOMAIN                         │
│   model · repository (interfaces) · usecase         │
│             SIN dependencias Android                 │
└──────────────────────┬──────────────────────────────┘
                       │  interfaces
                       ▼
┌─────────────────────────────────────────────────────┐
│                        DATA                          │
│   Room · DataStore · Mappers · Repos (impl)         │
│   Session · PasswordHasher · DatabaseSeeder         │
└─────────────────────────────────────────────────────┘
```

### Estados de UI canónicos

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```

Cada pantalla con carga asíncrona expone uno de estos tres estados; los composables `LoadingState`, `ErrorState`, `EmptyState` los renderizan de forma consistente.

---

## 🛠️ Stack tecnológico

| Capa | Tecnología | Versión |
|---|---|---|
| Lenguaje | Kotlin | 1.9.22 |
| UI | Jetpack Compose (BOM) | 2024.02.02 |
| Design system | Material 3 | — |
| Inyección | Hilt | 2.50 |
| Persistencia | Room | 2.6.1 |
| Sesión | DataStore Preferences | 1.0.0 |
| Navegación | Navigation Compose | 2.7.7 |
| Concurrencia | Coroutines + Flow | 1.7.3 |
| Red (preparado) | Retrofit + OkHttp | 2.9.0 / 4.12.0 |
| Build | Gradle + KSP | 8.2.2 / 1.9.22-1.0.17 |
| Tests | JUnit 4 + MockK + Turbine + Robolectric | — |
| CI/CD | GitHub Actions | — |

---

## 🧪 Testing

```bash
# Tests unitarios
./gradlew testDebugUnitTest

# Lint
./gradlew lintDebug

# Build completo (APK)
./gradlew assembleDebug
```

**32 tests unitarios** cubriendo:
- `PasswordHasher` (5) — hashing, verificación, salt aleatorio
- `Tarea` y `Categoria` modelos (7) — reglas de negocio
- `Mappers` (4) — entity ↔ domain bidireccional
- `AddTareaUseCase` (4) — autenticación, validación, éxito
- `AuthRepositoryImpl` (11) — login, registro, sesión, edge cases
- `TareaRepositoryImpl` (6) — observación, CRUD, mapeo
- `RegisterUseCase` y `LoginUseCase` (3) — normalización, delegación

---

## 📂 Estructura del proyecto

```
MicroInternships/
├── app/
│   ├── src/main/
│   │   ├── java/com/nicolas/microinternships/
│   │   │   ├── core/
│   │   │   │   ├── domain/      ← modelos, repos (interfaces), use cases
│   │   │   │   ├── data/        ← Room, DataStore, mappers, seed
│   │   │   │   └── ui/          ← tema, componentes, estado UiState
│   │   │   ├── feature/
│   │   │   │   ├── auth/{welcome, login, register}
│   │   │   │   ├── home/        ← lista de tareas con filtros
│   │   │   │   ├── add/         ← formulario publicar tarea
│   │   │   │   ├── detail/      ← detalle + acciones
│   │   │   │   └── profile/     ← perfil + stats + logout
│   │   │   ├── navigation/      ← NavGraph + destinations
│   │   │   ├── di/              ← módulos Hilt
│   │   │   ├── MicroInternshipsApp.kt
│   │   │   └── MainActivity.kt
│   │   ├── res/                 ← strings ES, colores, icono adaptive
│   │   └── AndroidManifest.xml
│   ├── src/test/                ← 32 tests JUnit
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── docs/
│   ├── adr/
│   │   ├── 0001-clean-architecture-single-module.md
│   │   ├── 0002-room-only-auth-local.md
│   │   └── 0003-seed-vs-remote-api.md
│   └── screenshots/
├── gradle/
│   ├── libs.versions.toml       ← versiones centralizadas
│   └── wrapper/
├── .github/workflows/ci.yml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 📐 Decisiones arquitectónicas (ADRs)

Las decisiones de diseño relevantes están documentadas en `docs/adr/`:

| # | Decisión | Documento |
|---|---|---|
| 0001 | Clean Architecture single-module por paquetes | [Ver](docs/adr/0001-clean-architecture-single-module.md) |
| 0002 | Autenticación 100% local con Room + DataStore | [Ver](docs/adr/0002-room-only-auth-local.md) |
| 0003 | Datos sembrados localmente en lugar de API remota | [Ver](docs/adr/0003-seed-vs-remote-api.md) |

---

## 🗺️ Roadmap (post-MVP)

| Versión | Funcionalidad |
|---|---|
| **v1.1** | Backend real (Ktor/Spring) + sincronización offline-first |
| **v1.2** | Firebase Auth + recuperación de contraseña real |
| **v1.3** | Sistema de pagos integrado (Wompi/MercadoPago) con escrow |
| **v1.4** | Sistema de reputación y reviews entre estudiantes |
| **v1.5** | Chat en tiempo real entre publicador y postulante |
| **v2.0** | Verificación institucional vía correo `.edu.co` |

---

## ✅ Checklist de entrega (Unidad 12)

- [x] App Android nativa funcional, compilando, ejecutándose
- [x] Branding coherente (nombre, icono, paleta visual)
- [x] Login y registro funcionales con persistencia local
- [x] CRUD completo de micro pasantías
- [x] 3 estados de UI (Loading/Success/Error) en todas las pantallas async
- [x] Clean Architecture con separación domain/data/ui
- [x] Inyección de dependencias con Hilt
- [x] Persistencia con Room + DataStore
- [x] 30+ tests unitarios pasando
- [x] 3 ADRs documentando decisiones clave
- [x] Pipeline CI/CD en GitHub Actions
- [x] README profesional con capturas

---

## 📄 Licencia

MIT © 2026 Gustavo Ordóñez & Nicolás Sánchez — Universidad de Santander
