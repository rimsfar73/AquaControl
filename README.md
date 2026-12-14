# 💧 AquaControl v5.1 — Android App

**Grupo 2 | Desarrollo de Aplicaciones Móviles | EFT | Duoc UC | 2026**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin)
![Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-orange)
![Backend](https://img.shields.io/badge/Backend-Spring_Boot-6DB33F)
![Database](https://img.shields.io/badge/Database-Room_+_PostgreSQL-336791)
![Security](https://img.shields.io/badge/Security-JWT_RS256-blue)
![Tests](https://img.shields.io/badge/Android_Tests-94_passed-success)
![Version](https://img.shields.io/badge/Version-5.1_candidate-blue)
![Status](https://img.shields.io/badge/Status-EFT-success)

---

## 1. 📋 Descripción del proyecto

AquaControl es una aplicación móvil orientada al monitoreo térmico y a la gestión operacional de líneas de bebederos en instalaciones avícolas.

La solución permite a operarios y supervisores consultar información, registrar mediciones de temperatura, gestionar eventos de flushing, visualizar alertas y mantener trazabilidad de las operaciones.

El sistema integra una aplicación Android desarrollada con Kotlin y Jetpack Compose, una API REST desarrollada con Java 21 y Spring Boot, y persistencia local y centralizada mediante Room y PostgreSQL.

La versión 5.1 consolida las evaluaciones anteriores y las mejoras implementadas para el Examen Transversal (EFT), incorporando mecanismos de continuidad operacional ante pérdidas de conectividad.

---

## 2. 🎯 Objetivos

- Digitalizar el registro de operaciones relacionadas con líneas de bebederos.
- Centralizar la información operacional.
- Gestionar granjas, galpones y líneas.
- Registrar y consultar mediciones de temperatura.
- Gestionar eventos de flushing y fotografías.
- Visualizar alertas y estados térmicos.
- Proteger el acceso mediante autenticación y autorización por roles.
- Facilitar la continuidad operacional mediante almacenamiento local.
- Sincronizar operaciones pendientes al recuperar conectividad.
- Reducir el riesgo de registros duplicados mediante idempotencia.
- Integrar información meteorológica externa.
- Mantener una arquitectura modular, mantenible y testeable.

---

## 3. 🚀 Evolución del proyecto

| Versión | Alcance |
|---|---|
| 3.x | Desarrollo inicial y funcionalidades base. |
| 4.0 | Refactorización de Flushing a Kotlin, arquitectura MVVM y navegación Compose. |
| 5.1 | Integración frontend/backend, JWT, PostgreSQL, Room, operación offline y sincronización. |

### Principales mejoras de la versión 5.1

- Autenticación real mediante JWT RS256.
- Eliminación de la autenticación demo como mecanismo de acceso.
- Integración con backend Spring Boot.
- Persistencia centralizada en PostgreSQL.
- Persistencia local mediante Room v7.
- Autenticación offline limitada.
- Almacenamiento local del catálogo operacional.
- Cola persistente de operaciones pendientes.
- Sincronización mediante WorkManager.
- Idempotencia mediante UUID.
- Manejo de errores de conectividad.
- Configuración de conectividad para emulador y red LAN.
- Integración con Open-Meteo.
- Ampliación de pruebas unitarias.
- Generación de APK Release.

---

## 4. 🔗 Repositorios oficiales

| Componente | Repositorio |
|---|---|
| Frontend Android | [AquaControl](https://github.com/rimsfar73/AquaControl) |
| Backend Spring Boot | [AquaControl Backend](https://github.com/rimsfar73/aquacontrol-backend) |
| Prototipo UI | [Prototipo AquaControl](https://vistausariofullstack.my.canva.site/aquacontrol-2-0-x-arizt-a) |

---

## 5. 📱 Funcionalidades principales

### Autenticación y roles

- Inicio de sesión mediante credenciales.
- Autenticación mediante JWT RS256.
- Rol Operario.
- Rol Supervisor.
- Gestión de sesión.
- Autorización por roles.
- Autenticación offline limitada para usuarios previamente autenticados.

### Catálogo operacional

- Granjas.
- Galpones.
- Líneas de bebederos.
- Detalle de línea.
- Consulta de información remota.
- Almacenamiento local de datos previamente recuperados.

### Monitoreo térmico

- Registro de mediciones.
- Historial de temperaturas.
- Gráficos.
- Filtros.
- Alertas.
- Consulta de estados térmicos.
- Edición y eliminación según permisos.

| Estado | Indicador |
|---|---|
| Normal | 🟢 |
| Advertencia | 🟡 |
| Crítico | 🔴 |

### Módulo Flushing

- Registro de eventos.
- Historial de flushing.
- Detalle de registros.
- Calendario.
- Captura de fotografías.
- Almacenamiento local de operaciones pendientes.
- Sincronización con el backend.
- Edición y eliminación según permisos.

### Simulación

- Simulación de escenarios térmicos.
- Generación de temperaturas simuladas.
- Visualización de estados operacionales.
- Simulación del proceso de flushing.

Los datos simulados no representan mediciones provenientes de sensores físicos reales.

### Recursos nativos Android

- Cámara.
- Notificaciones.
- Almacenamiento privado de archivos.
- Android Keystore.
- Persistencia local.
- Trabajo programado en segundo plano.

---

## 6. 🛠️ Stack tecnológico

| Capa | Tecnología |
|---|---|
| Lenguaje frontend | Kotlin |
| Interfaz | Jetpack Compose |
| Diseño | Material 3 |
| Arquitectura | MVVM |
| Gestión de estado | StateFlow |
| Navegación | Navigation Compose |
| Acceso a datos | Repository Pattern |
| Persistencia local | Room |
| Cliente HTTP | Retrofit |
| Comunicación HTTP | OkHttp |
| Sincronización | WorkManager |
| Seguridad local | Android Keystore |
| Procesamiento de imágenes | Coil |
| Lenguaje backend | Java 21 |
| Framework backend | Spring Boot 4.1.2 |
| Seguridad backend | Spring Security |
| Autenticación | JWT RS256 |
| Hash de contraseñas backend | BCrypt |
| API interna | REST |
| Hipermedia | HATEOAS |
| Documentación API | Swagger / OpenAPI |
| Base de datos centralizada | PostgreSQL 17 |
| ORM | Spring Data JPA / Hibernate |
| API externa | Open-Meteo |
| Build frontend | Gradle Kotlin DSL |
| Build backend | Maven |
| Pruebas | JUnit / Mockito |
| Control de versiones | Git / GitHub |

---

## 7. 🏗️ Arquitectura del sistema

AquaControl implementa una arquitectura MVVM en el frontend, complementada mediante Repository Pattern, DataSources y persistencia local/remota.

El backend utiliza una arquitectura modular organizada por dominios funcionales y desplegada como un único servicio Spring Boot.

```mermaid
flowchart TD
    U[Operario / Supervisor] --> UI[Jetpack Compose]
    UI --> VM[ViewModel / StateFlow]
    VM --> R[Repository Pattern]

    R --> ROOM[(Room)]
    R --> RETROFIT[Retrofit / OkHttp]
    R --> QUEUE[Cola de operaciones pendientes]

    QUEUE --> ROOM
    ROOM --> WM[WorkManager]
    WM --> RETROFIT

    RETROFIT --> API[Spring Boot REST API]
    API --> SEC[Spring Security / JWT RS256]
    SEC --> SERVICE[Service Layer]
    SERVICE --> JPA[Spring Data JPA]
    JPA --> PG[(PostgreSQL)]

    SERVICE --> WEATHER[Open-Meteo]
```

### Principios arquitectónicos

- Single Activity Architecture.
- MVVM.
- Separación de responsabilidades.
- Repository Pattern.
- DataSources locales y remotos.
- DTOs y modelos de dominio.
- Gestión reactiva del estado.
- Persistencia local y remota.
- Autorización en el backend.
- Sincronización asíncrona.
- Idempotencia.
- Modularidad.
- Trazabilidad operacional.

---

## 8. 📁 Estructura del proyecto

La siguiente estructura representa los principales paquetes y componentes del frontend.

```text
AquaControl/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/aquacontrol/
│       │   │   ├── MainActivity.kt
│       │   │   ├── auth/
│       │   │   │   ├── AuthRepository.kt
│       │   │   │   ├── AuthSessionManager.kt
│       │   │   │   ├── LoginScreen.kt
│       │   │   │   ├── LoginViewModel.kt
│       │   │   │   ├── OfflineCredentials.kt
│       │   │   │   └── remote/
│       │   │   │       ├── AuthApiClient.kt
│       │   │   │       ├── AuthInterceptor.kt
│       │   │   │       └── Conexion.kt
│       │   │   ├── data/
│       │   │   │   ├── AppDatabase.kt
│       │   │   │   ├── flushing/
│       │   │   │   ├── temperatura/
│       │   │   │   ├── simulacion/
│       │   │   │   ├── remote/
│       │   │   │   └── offline/
│       │   │   │       ├── OfflineDao.kt
│       │   │   │       ├── OfflinePanel.kt
│       │   │   │       ├── OfflineQueue.kt
│       │   │   │       ├── OfflineRuntime.kt
│       │   │   │       └── SyncWorker.kt
│       │   │   ├── iu/
│       │   │   │   ├── alertas/
│       │   │   │   ├── components/
│       │   │   │   ├── detalle/
│       │   │   │   ├── flushing/
│       │   │   │   ├── galpones/
│       │   │   │   ├── granjas/
│       │   │   │   ├── historial/
│       │   │   │   ├── lineas/
│       │   │   │   ├── navigation/
│       │   │   │   ├── roles/
│       │   │   │   ├── simulacion/
│       │   │   │   └── temperatura/
│       │   │   ├── model/
│       │   │   ├── notificaciones/
│       │   │   ├── repository/
│       │   │   ├── ui/theme/
│       │   │   └── viewmodel/
│       │   └── res/
│       ├── debug/
│       ├── androidTest/
│       └── test/
├── gradle/
├── gradlew
├── gradlew.bat
├── gradle.properties
├── settings.gradle.kts
├── V5_1_OFFLINE_LEEME.md
└── README.md
```

---

## 9. 🧭 Navegación

La navegación se gestiona mediante Navigation Compose, centralizando las rutas y flujos de la aplicación.

```mermaid
flowchart TD
    A[Selección de rol] --> B[Login]
    B --> C[Operario]
    B --> D[Supervisor]

    C --> E[Granjas]
    D --> E

    E --> F[Galpones]
    F --> G[Líneas de bebederos]
    G --> H[Detalle de línea]

    H --> I[Temperatura]
    H --> J[Flushing]
    H --> K[Historial]

    C --> L[Simulación]
    D --> M[Alertas]
```

---

## 10. 🔐 Seguridad y autorización

El sistema utiliza autenticación mediante JWT RS256 y validación de permisos mediante Spring Security.

### Seguridad online

- Autenticación centralizada en el backend.
- Tokens JWT firmados mediante claves RSA.
- Validación de integridad y expiración del token.
- Interceptores HTTP para autenticación.
- Autorización por roles.
- Hash de contraseñas mediante BCrypt.
- Rechazo de solicitudes no autorizadas.

### Matriz de permisos

| Operación sobre temperatura y flushing | Operario | Supervisor |
|---|---|---|
| Consultar | ✅ | ✅ |
| Registrar | ✅ | ❌ |
| Editar | ✅ | ❌ |
| Eliminar | ❌ | ✅ |

Los permisos efectivos son controlados por el backend, independientemente de las restricciones visuales de la aplicación.

El rol Administrador no forma parte del alcance de la versión 5.1.

### Seguridad offline

La autenticación offline está limitada a usuarios previamente autenticados online en la misma cuenta y servidor.

Mecanismos implementados:

- PBKDF2-HMAC-SHA256.
- 600.000 iteraciones.
- Salt aleatorio.
- Android Keystore.
- Vigencia limitada de 24 horas.
- Máximo de cinco intentos fallidos.
- Aislamiento de datos por cuenta y servidor.
- Rechazo del acceso offline ante respuestas HTTP 401 o 403 del servidor.

No se almacenan contraseñas en texto plano ni tokens JWT persistentes.

La autenticación offline está disponible desde Android API 26.

---

## 11. 🗄️ Persistencia de datos

### Room — Persistencia local

Room permite almacenar información en el dispositivo y mantener datos disponibles ante interrupciones de conectividad.

Componentes principales:

- Entities.
- DAO.
- AppDatabase.
- Repositories.
- Caché operacional.
- Cola de sincronización.
- Migración de esquema Room v6 a v7.

### PostgreSQL — Persistencia centralizada

PostgreSQL almacena los datos gestionados por el backend.

Principales tablas:

| Tabla | Responsabilidad |
|---|---|
| usuario | Usuarios y autenticación |
| granja | Catálogo de granjas |
| galpon | Galpones |
| linea | Líneas de bebederos |
| temperatura | Mediciones térmicas |
| flushing | Eventos de flushing |
| foto | Evidencias fotográficas |
| operacion_offline | Recibos de operaciones e idempotencia |

Room y PostgreSQL cumplen responsabilidades complementarias.

Room facilita la operación local, mientras que PostgreSQL mantiene la persistencia centralizada.

---

## 12. 🌐 Operación online y offline

| Funcionalidad | Online | Offline |
|---|---|---|
| Autenticación | ✅ | Limitada |
| Consulta de granjas | ✅ | Caché local |
| Consulta de galpones | ✅ | Caché local |
| Consulta de líneas | ✅ | Caché local |
| Registro de temperatura | ✅ | ✅ |
| Registro de flushing | ✅ | ✅ |
| Fotografías pendientes | ✅ | ✅ |
| Consulta de historial | ✅ | Parcial |
| Edición remota | ✅ | No implementada |
| Eliminación remota | ✅ | No implementada |
| Sincronización remota | ✅ | Pendiente de conexión |
| Meteorología actualizada | ✅ | No garantizada |

La versión 5.1 implementa una estrategia de continuidad operacional con capacidades offline parciales.

No corresponde a una aplicación completamente independiente del servidor.

---

## 13. 🔄 Sincronización mediante WorkManager

WorkManager permite programar operaciones pendientes y realizar nuevos intentos cuando existe conectividad.

```mermaid
flowchart TD
    A[Registrar operación] --> B[Guardar localmente]
    B --> C[Generar UUID]
    C --> D[Cola persistente]
    D --> E{Conexión disponible}

    E -->|No| F[Mantener pendiente]
    F --> E

    E -->|Sí| G{JWT vigente}
    G -->|No| H[Reautenticación online]
    H --> G

    G -->|Sí| I[WorkManager]
    I --> J[API REST]
    J --> K[Validar UUID e idempotencia]
    K --> L[(PostgreSQL)]
    L --> M[Confirmar sincronización]
```

### Estados de sincronización

| Estado | Descripción |
|---|---|
| PENDING | Operación pendiente de envío |
| RETRY | Operación pendiente de reintento |
| BLOCKED | Operación bloqueada |
| SYNCED | Operación sincronizada |

### Características

- Restricción de conectividad.
- Reintentos con backoff exponencial.
- Persistencia de operaciones pendientes.
- Ejecución periódica.
- Sincronización al guardar o autenticar nuevamente.
- Validación de sesión.
- Conservación local de fotografías pendientes.

La sincronización requiere una sesión online válida del Operario.

Cuando el JWT expira o se cierra el proceso de la aplicación, puede ser necesario iniciar sesión nuevamente.

---

## 14. 🛡️ Idempotencia

Cada operación offline puede incorporar un identificador UUID denominado `operacionId`.

El backend utiliza este identificador para reconocer operaciones previamente procesadas y reducir el riesgo de duplicación.

```mermaid
flowchart TD
    A[Operación con UUID] --> B[Backend]
    B --> C{UUID registrado}

    C -->|No| D[Procesar operación]
    D --> E[Persistir registro y recibo]

    C -->|Sí| F{Contenido coincide}
    F -->|Sí| G[Recuperar resultado existente]
    F -->|No| H[HTTP 409 Conflict]
```

### Validaciones

- Identificador de operación.
- Propietario.
- Tipo de operación.
- Huella del contenido.
- Existencia del registro asociado.

| Escenario | Resultado |
|---|---|
| UUID nuevo | Procesar operación |
| UUID repetido con contenido idéntico | Recuperar resultado existente |
| UUID repetido con contenido diferente | HTTP 409 Conflict |
| Operación previamente eliminada | HTTP 410 Gone |

La idempotencia reduce duplicaciones, aunque no constituye una garantía absoluta de procesamiento exactamente una vez bajo todas las condiciones de concurrencia.

---

## 15. ☁️ Integración API externa

AquaControl integra Open-Meteo para obtener información meteorológica externa mediante el backend.

```mermaid
flowchart LR
    A[Android] --> B[Backend Spring Boot]
    B --> C[Open-Meteo API]
    C --> B
    B --> A
```

La información meteorológica complementa el monitoreo operacional.

- [Documentación Open-Meteo](https://open-meteo.com/en/docs)

---

## 16. ⚙️ Requisitos de instalación

### Frontend

- Android Studio.
- JDK 21.
- Gradle Wrapper 9.5.0.
- Android SDK Platform 37.
- Emulador o dispositivo físico.
- Conectividad con el backend.

| Configuración | Valor |
|---|---|
| minSdk | 24 |
| targetSdk | 36 |
| compileSdk | 37 |
| versionCode | 2 |
| versionName | 5.1-candidate |

### Backend

- Java 21.
- Maven.
- Spring Boot 4.1.2.
- PostgreSQL.
- Configuración de variables de entorno.
- Claves RSA para JWT.

---

## 17. 📥 Clonar repositorios

```bash
git clone https://github.com/rimsfar73/AquaControl.git
git clone https://github.com/rimsfar73/aquacontrol-backend.git
```

La rama utilizada durante la integración v5.1 fue:

```text
feature/eft-v5.1-offline-connectivity
```

Verificar la rama seleccionada y los cambios publicados antes de ejecutar el proyecto.

---

## 18. ▶️ Ejecutar backend

Configurar las variables de entorno:

| Variable | Descripción |
|---|---|
| DB_URL | URL JDBC de PostgreSQL |
| DB_USER | Usuario PostgreSQL |
| DB_PASSWORD | Contraseña PostgreSQL |
| JWT_PRIVATE_KEY_PATH | Ruta de clave privada RSA |
| JWT_PUBLIC_KEY_PATH | Ruta de clave pública RSA |
| SERVER_ADDRESS | Interfaz de escucha |
| PORT | Puerto del servidor |

Ejecutar desde IntelliJ IDEA o mediante Maven:

```bash
mvn spring-boot:run
```

### Servicios locales

```text
Backend:
http://localhost:8080

Swagger:
http://localhost:8080/swagger-ui/index.html

OpenAPI:
http://localhost:8080/v3/api-docs
```

No almacenar credenciales ni claves privadas dentro del repositorio.

---

## 19. 📲 Ejecutar frontend

Abrir el proyecto en Android Studio y sincronizar Gradle.

### Emulador Android

El emulador accede al computador anfitrión mediante:

```text
http://10.0.2.2:8080/
```

### Compilar Debug — PowerShell

```powershell
.\gradlew.bat :app:assembleDebug
```

### Instalar Debug

```powershell
.\gradlew.bat :app:installDebug
```

### Configuración del entorno QA

Para utilizar el backend QA en el puerto 8081:

```powershell
.\gradlew.bat :app:installDebug "-PAQUA_BACKEND_URL=http://10.0.2.2:8081/" "-PAQUA_ALLOW_HTTP=true"
```

### Dispositivo físico

El computador y el dispositivo deben encontrarse en la misma red privada.

Ejemplo de configuración LAN:

```text
http://192.168.1.50:8080/
```

Reemplazar la dirección IP por la correspondiente al computador que ejecuta Spring Boot.

El servidor debe escuchar en una interfaz accesible desde la red LAN.

HTTP está destinado exclusivamente a pruebas de laboratorio. Para otros entornos se debe utilizar HTTPS.

---

## 20. 📦 APK Release

La versión Release permite instalar AquaControl en dispositivos Android compatibles.

Para generar una compilación Release de laboratorio:

```powershell
.\gradlew.bat :app:assembleRelease "-PAQUA_BACKEND_URL=http://192.168.1.50:8080/" "-PAQUA_ALLOW_HTTP=true"
```

Reemplazar la dirección IP antes de compilar.

Para generar una APK firmada:

```text
Android Studio
→ Build
→ Generate Signed Bundle / APK
→ APK
→ Seleccionar Keystore
→ Release
```

Verificar la firma mediante Android SDK Build Tools:

```bash
apksigner verify --verbose --print-certs app-release.apk
```

El comando `assembleRelease` no garantiza por sí solo que la APK esté firmada.

El archivo Keystore y sus credenciales deben mantenerse fuera del repositorio.

La APK Release generada para la entrega se conserva en la documentación final del proyecto.

---

## 21. 🧪 Pruebas unitarias y validación

### Resultados registrados

| Componente | Ejecutadas | Aprobadas | Fallos |
|---|---:|---:|---:|
| Frontend Android | 94 | 94 | 0 |
| Backend — pruebas seleccionadas | 8 | 8 | 0 |
| Total | 102 | 102 | 0 |

### Frontend

- 25 clases de pruebas.
- 94 pruebas unitarias aprobadas.
- Validación de ViewModels.
- Validación de repositorios.
- Validación de DataSources.
- Validación de estados.
- Validación de sesiones offline.
- Validación de lógica de dominio.

### Ejecutar pruebas Android

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

### Forzar nueva ejecución sin caché de resultados

```powershell
.\gradlew.bat --no-daemon --no-build-cache :app:testDebugUnitTest --rerun
```

### Reportes Android

```text
app/build/reports/tests/testDebugUnitTest/index.html

app/build/test-results/testDebugUnitTest/
```

### Backend — pruebas seleccionadas

```bash
mvn clean compile
mvn -Dtest=OperacionOfflineTest,GlobalExceptionHandlerTest test
```

### Reportes backend

```text
target/surefire-reports/
```

Las 102 pruebas aprobadas representan el resultado de las pruebas ejecutadas, no un porcentaje de cobertura del código.

La suite completa del backend debe ejecutarse utilizando una base de datos aislada.

---

## 22. ✅ Validación técnica

Resultados registrados durante la integración del 14 de diciembre de 2026:

| Validación | Resultado |
|---|---|
| Compilación backend | BUILD SUCCESS |
| Compilación frontend | BUILD SUCCESSFUL |
| Pruebas Android | 94/94 |
| Pruebas backend seleccionadas | 8/8 |
| Instalación APK Debug | Exitosa |
| Emulador | Pixel 7 — Android 14 |
| Respaldo PostgreSQL | Generado |
| Restauración PostgreSQL | Exitosa |
| Tablas restauradas | 9 |
| Respaldos Git verificados durante la integración | 4 |
| Integración funcional frontend en GitHub | PR #37 |

### Validaciones pendientes de certificación completa

- Regresión funcional integrada desde los commits finales.
- Sincronización completa online/offline sin duplicados.
- Suite completa de pruebas del backend.
- Verificación criptográfica de la APK Release.

La evidencia histórica de diciembre incluye pruebas funcionales, operación offline e idempotencia. Estas pruebas se distinguen de la validación realizada sobre los commits finales.

---

## 23. 🔀 Control de versiones y trazabilidad

El proyecto utiliza Git y GitHub para gestionar el desarrollo, integración y documentación.

| Componente | Commit de integración |
|---|---|
| Frontend Android | `471de60` |
| Backend Spring Boot | `2e8da38` |
| Merge frontend — PR #37 | `956de80` |
| Actualización README Android | `e159103` |
| Actualización README backend | `bdce586` |

Los commits funcionales de frontend y backend fueron publicados en sus ramas remotas de integración.

La incorporación del código frontend a `main` fue realizada mediante el Pull Request #37.

Los commits documentales son posteriores a la integración funcional.

---

## 24. 📚 Documentación técnica

La documentación final del proyecto incluye:

- Informe final de cierre técnico.
- Requerimientos funcionales.
- Requerimientos no funcionales.
- Kickoff EFT.
- Arquitectura del sistema.
- Documentación API REST.
- Colecciones Postman.
- Seguridad JWT.
- Documentación HATEOAS.
- Persistencia PostgreSQL y Room.
- Manual de instalación.
- Manual de pruebas.
- Evidencias de funcionamiento.
- Resultados de pruebas unitarias.
- APK Release.
- Inventario de integridad SHA-256.

Documentación complementaria:

- [Notas técnicas de operación offline v5.1](V5_1_OFFLINE_LEEME.md)

Las configuraciones privadas, respaldos de datos y evidencias sensibles deben conservarse fuera del repositorio público.

---

## 25. 👥 Autores

### Rimsky Farías Soto

Áreas de contribución:

- Interfaz de usuario.
- Navegación.
- Arquitectura.
- Integración frontend/backend.
- Documentación técnica.

### Christian Quiroz Roa

Áreas de contribución:

- Modelos de dominio.
- Repositories.
- ViewModels.
- Lógica de presentación.
- Documentación MVVM.

Las áreas indicadas corresponden a las responsabilidades documentadas durante la evolución del proyecto.

Las contribuciones específicas se encuentran registradas en el historial de Git y en los entregables del equipo.

---

## 26. 🎓 Contexto académico

| Campo | Información |
|---|---|
| Institución | Duoc UC |
| Carrera | Ingeniería en Informática |
| Asignatura | Desarrollo de Aplicaciones Móviles |
| Código | DSY1105 |
| Evaluación | EFT |
| Grupo | 2 |
| Proyecto | AquaControl |
| Versión | 5.1-candidate |
| Año | 2026 |

---

## 27. 📄 Alcance de uso

Proyecto académico desarrollado con fines educativos.

AquaControl v5.1 representa una solución funcional orientada a la digitalización y continuidad operacional de procesos relacionados con líneas de bebederos.

La versión no constituye una certificación de producción ni una autorización de despliegue industrial.

No publicar credenciales, claves privadas, información personal ni respaldos de bases de datos con información sensible.

Las modificaciones posteriores al cierre académico requieren autorización docente.

---

**AquaControl v5.1 — Grupo 2**

**Duoc UC | Ingeniería en Informática | EFT 2026**

**Rimsky Farías Soto & Christian Quiroz Roa**