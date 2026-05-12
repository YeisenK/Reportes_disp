# Reportes — Proyecto Integrador (Android + Backend)

App Android de **reportes geolocalizados** con autenticación, evidencia fotográfica y GPS, conectada a una **API REST propia** con base de datos.

Implementa los requisitos del PDF *Proyecto Integrador - Kotlin (GPS y Cámara)*:

- Registro y autenticación de usuarios con sesión persistente (JWT).
- Creación de reportes con título, descripción, foto (cámara nativa) y coordenadas GPS.
- Consulta de reportes (listado y detalle) vía API REST.
- Arquitectura MVVM por capas, Coroutines, Jetpack Compose, Retrofit, Location Services.

---

## Tabla de contenido

1. [Arquitectura](#arquitectura)
2. [Stack tecnológico](#stack-tecnológico)
3. [Estructura del repositorio](#estructura-del-repositorio)
4. [Arranque rápido](#arranque-rápido)
5. [API REST](#api-rest)
6. [Flujo de la app Android](#flujo-de-la-app-android)
7. [Tests](#tests)
8. [CI](#ci)
9. [Documentación adicional](#documentación-adicional)
10. [Mapeo con los criterios de evaluación del PDF](#mapeo-con-los-criterios-de-evaluación-del-pdf)
11. [Decisiones técnicas](#decisiones-técnicas)
12. [Limitaciones conscientes](#limitaciones-conscientes)

---

## Arquitectura

```
┌──────────────────────────────────────────────────────────────────┐
│                       App Android (Kotlin)                       │
│                                                                  │
│   UI (Jetpack Compose)                                           │
│        │ collectAsStateWithLifecycle                             │
│        ▼                                                         │
│   ViewModel  (StateFlow<UiState>, viewModelScope)                │
│        │                                                         │
│        ▼                                                         │
│   Repository (interfaces)                                        │
│        │   ApiResult<T> sealed                                   │
│        ▼                                                         │
│   Retrofit + OkHttp  ──┐                                         │
│        │               ├─ AuthInterceptor (Bearer)               │
│        │               └─ TokenAuthenticator (refresh 401)       │
│        ▼                                                         │
└────────┼─────────────────────────────────────────────────────────┘
         │  HTTPS / cleartext en dev (10.0.2.2)
         ▼
┌──────────────────────────────────────────────────────────────────┐
│                Backend (FastAPI + SQLAlchemy)                    │
│                                                                  │
│   Routers ──► Schemas (Pydantic) ──► Models (SQLAlchemy)         │
│      │                                       │                   │
│      ├─ /auth (JWT access + refresh)         │                   │
│      ├─ /reports (multipart upload)          ▼                   │
│      └─ /uploads (estático)              SQLite                  │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

**Flujo de datos** (extracción del PDF):
`UI → ViewModel → Repository → API → Base de datos`.

---

## Stack tecnológico

### Android (`app/`)

| Capa | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.2 |
| UI | Jetpack Compose · Material 3 |
| Navegación | androidx.navigation.compose |
| Estado | `StateFlow<UiState>` por pantalla |
| Asincronía | Coroutines (`viewModelScope`) |
| Red | Retrofit 2 + OkHttp 4 + kotlinx-serialization |
| Imágenes | Coil 2 |
| GPS | Fused Location Provider (Play Services Location) |
| Cámara | `ActivityResultContracts.TakePicture` + FileProvider |
| Persistencia local | DataStore Preferences (tokens) |
| DI | ServiceLocator manual (sin Hilt) |
| Tests | JUnit 4 · kotlinx-coroutines-test · Turbine · Mockito |

### Backend (`backend/`)

| Componente | Tecnología |
|---|---|
| Framework | FastAPI |
| ORM | SQLAlchemy 2 |
| DB | SQLite (archivo) |
| Validación | Pydantic v2 |
| Auth | Passlib (bcrypt) + python-jose (JWT) |
| Uploads | python-multipart |
| Tests | pytest + FastAPI TestClient |

---

## Estructura del repositorio

```
.
├── app/                          # App Android
│   ├── src/main/java/com/pryfinadisp/reportes/
│   │   ├── core/                 # network, location, camera (interfaces + impl)
│   │   ├── data/                 # auth y reports (api, repos, dtos, tokenstore)
│   │   ├── di/                   # ServiceLocator
│   │   ├── ui/                   # navigation, components, splash, auth, reports
│   │   ├── MainActivity.kt
│   │   └── ReportesApplication.kt
│   ├── src/main/res/             # strings, themes, file_paths, network_security
│   ├── src/test/                 # unit tests (JUnit + coroutines-test)
│   └── build.gradle.kts
├── backend/                      # API FastAPI
│   ├── app/
│   │   ├── routers/              # auth.py, reports.py
│   │   ├── main.py, config.py, database.py
│   │   ├── models.py, schemas.py
│   │   ├── security.py, deps.py
│   │   └── ...
│   ├── tests/                    # pytest (auth + reports)
│   ├── requirements.txt
│   └── README.md
├── docs/                         # Manual de servicios (LaTeX → PDF)
│   ├── manual.tex
│   └── Makefile
├── .github/workflows/ci.yml      # CI: backend + Android
├── gradle/libs.versions.toml
├── build.gradle.kts
└── README.md
```

---

## Arranque rápido

### Requisitos

- Android Studio Iguana o superior (AGP 9.x · compileSdk 36 · minSdk 24).
- JDK 21 (o superior compatible con AGP 9).
- Python 3.11+ (recomendado 3.12) para el backend.
- Para foto + GPS reales: dispositivo físico o emulador con cámara y location habilitados.

### 1) Levantar el backend

```bash
cd backend
python3.12 -m venv .venv
source .venv/bin/activate                      # Windows: .venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env                           # editar SECRET_KEY
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

- Docs interactivas: <http://localhost:8000/docs>
- Health check:      <http://localhost:8000/health>

### 2) Compilar y correr la app Android

1. Abre la raíz del repo en Android Studio. Espera a que sincronice Gradle.
2. La base URL por defecto es `http://10.0.2.2:8000/` (apunta al `localhost` del host desde el emulador). Está definida como `BuildConfig.BASE_URL` en `app/build.gradle.kts`.
3. Para dispositivo físico, cambia esa constante por la IP LAN de tu PC (ej. `http://192.168.1.42:8000/`) y vuelve a compilar. El `network_security_config.xml` ya permite cleartext en `10.0.2.2`/`localhost`/`127.0.0.1`; añade tu IP si usas otra red.
4. Run ▶️.

### 3) Demo end-to-end

1. La app inicia en **Splash** y revisa la sesión almacenada.
2. Si no hay sesión, va a **Login**. Toca *Regístrate* para crear una cuenta.
3. Tras autenticarse, **ReportsList** (vacía en la primera entrada).
4. FAB ➕ → **CreateReport**:
   - Se piden permisos de cámara + ubicación.
   - Se obtiene la ubicación GPS automáticamente.
   - "Tomar foto" lanza la cámara del sistema; la imagen vuelve por FileProvider.
   - Llena título, descripción y envía.
5. Vuelves a **ReportsList** y aparece el reporte recién creado con miniatura.
6. Tap → **ReportDetail**: foto grande, texto, coordenadas, botón *Abrir en Maps*.
7. Logout → vuelve a Login. Login con las mismas credenciales → los reportes persisten.
8. Force-stop + reopen → entra directo a ReportsList (sesión persistida).

---

## API REST

Resumen (detalle completo y ejemplos en `docs/manual.tex`).

| Método | Ruta                  | Auth   | Descripción                          |
|--------|-----------------------|--------|--------------------------------------|
| POST   | `/auth/register`      | —      | Registrar usuario                    |
| POST   | `/auth/login`         | —      | Login email + password               |
| POST   | `/auth/refresh`       | —      | Renovar access token                 |
| GET    | `/auth/me`            | Bearer | Datos del usuario actual             |
| GET    | `/reports`            | Bearer | Listar todos los reportes            |
| POST   | `/reports`            | Bearer | Crear reporte (multipart con foto)   |
| GET    | `/reports/{id}`       | Bearer | Detalle de un reporte                |
| GET    | `/uploads/{filename}` | —      | Imagen estática del reporte          |
| GET    | `/health`             | —      | Healthcheck                          |

### Ejemplo: crear reporte

```bash
curl -X POST http://localhost:8000/reports \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -F "title=Bache" \
  -F "description=Hueco en cruce" \
  -F "latitude=19.4326" \
  -F "longitude=-99.1332" \
  -F "photo=@foto.jpg"
```

---

## Flujo de la app Android

```
Splash
 ├─ token válido → ReportsList
 └─ sin sesión   → Login
                    ├─ "Crear cuenta" → Register → ReportsList
                    └─ submit         → ReportsList

ReportsList                       (refresh en ON_RESUME)
 ├─ tap item → ReportDetail
 ├─ FAB     → CreateReport → permisos → cámara + GPS → submit → back
 └─ logout  → confirm → Login

ReportDetail
 └─ "Abrir en Maps" → intent geo://lat,lng
```

---

## Tests

### Backend

```bash
cd backend
.venv/bin/python -m pytest -v
```

20 tests cubriendo:
- Registro (éxito, duplicado, validación de contraseña corta).
- Login (éxito, password incorrecto, email desconocido).
- `/auth/me` (con / sin / con token inválido).
- Refresh token (válido, inválido, usar access como refresh).
- Crear reporte (éxito multipart, sin auth, content-type no soportado).
- Listar reportes (orden por id desc, sin auth).
- Obtener reporte (existe / 404).
- Health endpoint sin auth.

### Android

```bash
./gradlew :app:testDebugUnitTest
```

25 tests cubriendo:
- `DefaultAuthRepositoryTest` — login, register, bootstrap, logout, persistencia de tokens, manejo de 401.
- `AuthViewModelTest` — validación de campos vacíos, contraseña corta, éxito, error, `consumeSuccess`.
- `ReportsListViewModelTest` — refresh éxito y error, logout.
- `ReportDetailViewModelTest` — carga éxito y error.
- `CreateReportViewModelTest` — validación de los 4 campos requeridos, éxito, error de submit, refresh location.

Reportes HTML generados en `app/build/reports/tests/testDebugUnitTest/index.html`.

---

## CI

`.github/workflows/ci.yml` define dos jobs paralelos:

- **backend** — Python 3.12 → `pip install -r requirements.txt` → `pytest`.
- **android** — JDK 21 + Android SDK → `./gradlew testDebugUnitTest` → `assembleDebug` → publica APK y reportes de test como artefactos.

Se ejecuta en cada push y PR a `main`/`master`. Caché de Gradle activada para acelerar builds incrementales.

---

## Documentación adicional

- `docs/manual.tex` — manual de servicios del backend en LaTeX (esquemas de petición/respuesta, códigos de error, ejemplos). Compilable a PDF con `make -C docs`.
- `backend/README.md` — instrucciones rápidas del backend.

---

## Mapeo con los criterios de evaluación del PDF

| Criterio                       | % | Implementación |
|--------------------------------|---|----------------|
| Conexión con API               | 20 | Retrofit + OkHttp, JWT, multipart, refresh automático en 401, manejo tipado de errores (`ApiResult<T>`). |
| Uso de cámara                  | 15 | `ActivityResultContracts.TakePicture` + FileProvider con `cache/images/`, preview en pantalla, validación. |
| Uso de GPS                     | 15 | Fused Location Provider con `PRIORITY_HIGH_ACCURACY` y `CancellationToken`, permisos en runtime. |
| Interfaz de usuario            | 10 | Jetpack Compose, Material 3, componentes reutilizables, estados de loading / error / empty. |
| Arquitectura y organización    | 15 | MVVM por capas, interfaces para todas las dependencias, ServiceLocator, separación core/data/ui. |
| Funcionalidad general          | 15 | Registro, login persistente, listar, detalle, crear con foto y GPS, logout. |
| Presentación en video          | 10 | (a grabar) — todos los flujos están visibles desde la UI. |

---

## Decisiones técnicas

- **ServiceLocator manual, no Hilt** — proyecto pequeño con ~5 singletons; evita KSP + plugin Hilt y mantiene el código directo. La inyección sigue siendo por constructor en VMs.
- **Interfaces para repositorios y stores** — habilitan fakes triviales en tests sin frameworks de mocking pesados.
- **Cámara con Intent del sistema, no CameraX** — es lo que pide el PDF como alternativa, requiere menos código y es más estable. La foto va por FileProvider a `cache/images/`.
- **DataStore Preferences para tokens** — más nuevo que SharedPreferences y con API suspendida. Para producción real habría que usar `EncryptedSharedPreferences` o `androidx.security.crypto`.
- **Refresh transparente con `Authenticator`** — al recibir 401, el `TokenAuthenticator` intenta `/auth/refresh` una vez, persiste el nuevo access token, y reintenta. Si falla, limpia tokens y deja que el `authState` global navegue a Login.
- **bcrypt 4.0.1 pinneado** — la combinación `passlib 1.7.4` + `bcrypt 4.x` tiene un bug conocido al detectar la versión. 4.0.1 es el último que funciona con passlib actual.
- **CORS abierto en backend** — solo para desarrollo. Cerrar a dominios específicos en producción.

---

## Limitaciones conscientes

- Sin mapa nativo embebido — el detalle abre Google Maps vía intent `geo:`. Añadir Google Maps Compose requeriría una API Key.
- Sin tests instrumentados (Espresso/Compose UI tests) — los unit tests cubren la lógica del VM; los integraciones UI quedan fuera para mantener el alcance.
- Refresh token sin rotación — el refresh token actual no se renueva; sería el siguiente paso para mayor seguridad.
- Sin paginación en `/reports` — listado completo. Para escala añadir `?limit=&offset=`.
- `SECRET_KEY` debe rotarse para cualquier despliegue serio.
# Reportes_disp
