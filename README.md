# AppVoltio

App móvil Android para digitalizar el protocolo de pruebas eléctricas en terreno
(caso Induztek Ingeniería SpA). Proyecto de la asignatura DSY1105 Desarrollo de
Aplicaciones Móviles, Duoc UC (Evaluación Parcial 4).

La app permite registrar equipos (transformadores, relés, celdas y cables), tomar
mediciones en terreno, consultar el historial de cada equipo y comparar cada prueba
con la anterior. Los datos se guardan en microservicios propios (Spring Boot) y se
mantienen en una copia local (Room) para que la interfaz responda rápido.

## 1. Nombre del proyecto

**AppVoltio** (aplicación móvil) + microservicios `ms-equipos` y `ms-usuarios`.

## 2. Integrantes

* Manuel Roblero
* Cristofer Antinao

## 3. Funcionalidades

**Usuarios**
* Inicio de sesión contra el microservicio de usuarios, con validación por campo.
* Administrador inicial creado automáticamente por el servidor (`admin` / `admin123`).
* CRUD de usuarios (solo administrador): crear técnicos, listar, editar nombre y
  contraseña, y eliminar. El administrador no puede eliminarse.
* La pantalla de inicio cambia según el rol del usuario.

**Equipos (CRUD completo)**
* Registrar, consultar, editar y eliminar equipos, con validación por campo y código único.
* Foto de la placa con la cámara y ubicación con el GPS del dispositivo.
* Lista de equipos con búsqueda por código o ubicación.
* Confirmación antes de eliminar (el equipo se elimina junto con sus pruebas).

**Pruebas eléctricas (CRUD completo)**
* Registrar pruebas con valor de medición, unidad y observaciones (fecha y hora automáticas).
* Editar una prueba (conserva su fecha y hora originales) y eliminarla con confirmación.
* Historial por equipo y comparación de cada prueba con la anterior de la misma unidad.
* Resumen del protocolo al guardar una prueba.

**API externa**
* Clima del lugar donde está el equipo (temperatura y humedad) con Open-Meteo,
  mostrado en la ficha del equipo y en el resumen del protocolo.

**Interfaz**
* Material Design 3 (modo claro y oscuro), navegación entre 10 pantallas.
* Animaciones: ícono de rayo animado en el login, mensajes de error y de éxito animados
  y listas con movimiento.

## 4. Endpoints utilizados

### Microservicio de equipos y pruebas (`ms-equipos`, puerto 8081)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/equipos` | Lista los equipos |
| POST | `/api/equipos` | Crea un equipo (409 si el código ya existe) |
| GET | `/api/equipos/{id}` | Obtiene un equipo |
| PUT | `/api/equipos/{id}` | Actualiza un equipo |
| DELETE | `/api/equipos/{id}` | Elimina un equipo y sus pruebas |
| GET | `/api/equipos/{id}/pruebas` | Lista las pruebas de un equipo |
| POST | `/api/equipos/{id}/pruebas` | Crea una prueba para el equipo |
| GET | `/api/pruebas/{id}` | Obtiene una prueba |
| PUT | `/api/pruebas/{id}` | Actualiza una prueba |
| DELETE | `/api/pruebas/{id}` | Elimina una prueba |

### Microservicio de usuarios (`ms-usuarios`, puerto 8082)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/usuarios/login` | Inicia sesión (401 si las credenciales son incorrectas) |
| GET | `/api/usuarios` | Lista los usuarios |
| POST | `/api/usuarios` | Crea un técnico (409 si el usuario ya existe) |
| PUT | `/api/usuarios/{id}` | Actualiza nombre y, opcionalmente, contraseña |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario (no permite eliminar al administrador) |

### API externa (Open-Meteo, consumida con Retrofit)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m` | Clima actual en la ubicación del equipo |

Las respuestas de error de los microservicios tienen la forma `{"mensaje": "..."}`.

## Arquitectura

App móvil (MVVM): **Pantalla → ViewModel → Repository → (DAO / API Retrofit)**.

* `model`: entidades (`Equipo`, `Prueba`) y modelos (`Usuario`, `Clima`).
* `data`: base de datos Room (`AppDatabase`, DAOs) y `data/remote` (APIs Retrofit, DTOs y mapeadores).
* `repository`: repositorios y `Resultado` (manejo de errores de red sin caídas).
* `viewmodel`: estado de cada pantalla, validaciones y factories.
* `ui`: pantallas en Jetpack Compose, componentes, navegación y tema.

Los equipos y pruebas viven en el microservicio; Room guarda una copia local que alimenta la
interfaz. Cada operación se envía primero al servidor y, si resulta bien, se refleja en Room.

Microservicios (`backend/`): Spring Boot 3, Java 17, Spring Data JPA, validación con Bean
Validation, base de datos H2 en archivo y manejo centralizado de errores.

## Pruebas unitarias

* App móvil: JUnit 4 + MockK + `kotlinx-coroutines-test` sobre ViewModels, repositorios,
  manejo de errores de red, mapeadores y comparación de pruebas (`app/src/test`).
* Microservicios: JUnit 5 + Mockito sobre los servicios (`backend/*/src/test`).

Ejecutar: `./gradlew testDebugUnitTest` (app) y `./mvnw test` dentro de cada microservicio.
En Android Studio: clic derecho sobre `app/src/test` → *Run Tests with Coverage*.

## 5. Pasos para ejecutar

### Requisitos
* Android Studio (con JDK 21 incluido), emulador o celular con Android 13 (API 33) o superior.
* JDK 17 o superior para los microservicios (no hace falta instalar Maven: se incluye `mvnw`).

### Paso a paso
1. Clonar el repositorio.
2. Levantar los microservicios (cada uno en su propia terminal):
   ```
   cd backend/ms-equipos
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run

   cd backend/ms-usuarios
   ./mvnw spring-boot:run
   ```
   Quedan en `http://localhost:8081` y `http://localhost:8082`. Las bases de datos H2 se
   crean solas en la carpeta `data/` de cada servicio. El servidor de usuarios crea el
   administrador `admin` / `admin123` la primera vez.
3. Abrir la carpeta del proyecto en Android Studio y esperar la sincronización de Gradle.
4. Ejecutar la app en un emulador (usa `10.0.2.2` para llegar al computador).
   Si se usa un celular físico, cambiar `HOST` en
   `app/src/main/java/com/example/appvoltio/data/remote/ApiConfig.kt` por la IP del computador
   (el celular y el computador deben estar en la misma red).
5. Iniciar sesión con `admin` / `admin123`.

Si había una versión anterior de la app instalada, desinstalarla antes de ejecutar.

## 6. APK firmado y llave (.jks)

* Llave: `keystore/appvoltio-release.jks` (alias `appvoltio`). Los datos de firma están en
  `keystore.properties` y la configuración en `app/build.gradle.kts` (`signingConfigs`).
  Es una llave creada solo para este trabajo académico.
* APK firmado: `release/AppVoltio-release.apk`.
* Generarlo de nuevo: `./gradlew assembleRelease` (queda en `app/build/outputs/apk/release/`).
* Verificarlo: `apksigner verify --print-certs release/AppVoltio-release.apk`.

Capturas:

| APK firmado | Llave (.jks) |
|---|---|
| ![APK firmado](docs/captura-apk-firmado.png) | ![Llave jks](docs/captura-jks.png) |

## Gestión del proyecto

* GitHub: una rama `feature/` por tarea, commits técnicos y Pull Request.
* Trello: https://trello.com/b/SV6vSGmW/appvoltio
