
# 🍰 Pastelería 1000 Sabores — Fullstack ETF

**Desarrollo Fullstack II | Duoc UC | 2026**

![React](https://img.shields.io/badge/React-19-61DAFB)
![Vite](https://img.shields.io/badge/Vite-8-646CFF)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-6DB33F)
![Java](https://img.shields.io/badge/Java-21-orange)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1)
![Tests](https://img.shields.io/badge/Tests-562_passed-success)
![Coverage](https://img.shields.io/badge/Coverage-%3E90%25-success)
![Status](https://img.shields.io/badge/ETF-Entregada-success)

## Descripción

Aplicación web de comercio electrónico desarrollada con
**React 19 y Vite 8**, integrada con una API REST en
**Spring Boot 3.5.16** y persistencia mediante **PostgreSQL**.

El proyecto evoluciona desde EA1, EA2 y EA3 hasta la
Evaluación Final Transversal (ETF), consolidando una
solución fullstack con autenticación segura, autorización
por roles, gestión comercial, inventario, procesamiento
simulado de pedidos y pruebas automatizadas.

## Resultados finales

| Indicador | Resultado |
|---|---:|
| Pruebas frontend | 355/355 |
| Pruebas backend | 207/207 |
| Total de pruebas aprobadas | 562/562 |
| Cobertura frontend | >90% |
| Cobertura backend | >90% |
| Lint frontend | 0 errores y 0 advertencias |
| Compilación frontend | Exitosa |
| Compilación backend | Exitosa |
| Validación desde ZIP limpio | Aprobada |
| Integridad SHA-256 | Verificada |

**Fecha de validación final:** 14/12/2026.

## Tecnologías

| Frontend | Backend e infraestructura |
|---|---|
| React 19 + Vite 8 | Java 21 + Spring Boot 3.5.16 |
| JavaScript / JSX | Spring Security |
| React Router | JWT con RSA |
| Bootstrap / React Bootstrap | JPA / Hibernate |
| Axios + Context API | PostgreSQL 17 |
| Karma + Jasmine | Flyway |
| Istanbul | JUnit + Mockito |
| Oxlint | JaCoCo |
| Docker / Nginx | Swagger / OpenAPI |
| npm | Maven / Postman |

## Arquitectura

```text
Usuario
   │
   ▼
React 19 + Vite 8
   ├── Componentes y páginas
   ├── Hooks
   ├── Context API
   └── Validaciones y rutas protegidas
   │
   ▼
Axios / API REST versionada
   │
   ▼
Spring Boot 3.5.16
   ├── Spring Security
   ├── JWT RSA + CSRF
   ├── Controladores REST
   ├── DTO y validaciones
   ├── Servicios y reglas comerciales
   └── Repositorios JPA / Hibernate
                │
                ▼
          PostgreSQL 17
                │
                └── Flyway
```

La aplicación utiliza una arquitectura cliente-servidor,
con separación de responsabilidades entre presentación,
lógica de negocio y persistencia.

Las operaciones comerciales críticas se ejecutan en el
backend, evitando depender de cálculos realizados
exclusivamente en el navegador.

### Base de datos

PostgreSQL es el motor principal utilizado y validado.

Flyway administra las migraciones del esquema:

- `V1__esquema.sql`: esquema inicial.
- `V2__trazabilidad_comercial_ea3.sql`: trazabilidad comercial.

Ambas migraciones fueron verificadas correctamente
sobre PostgreSQL 17.

H2 dispone de un perfil alternativo, cuya validación
integral no forma parte de la certificación final del ETF.

## Funcionalidades

### Cliente

- Catálogo, búsqueda y filtros de productos.
- Visualización del detalle de productos.
- Registro, autenticación y edición de perfil.
- Carrito de compras.
- Aplicación de cupones y descuentos.
- Cotización de pedidos.
- Simulación de pagos aprobados y rechazados.
- Consulta del historial de compras.
- Visualización e impresión de comprobantes comerciales.

### Vendedor

- Panel diferenciado según su rol.
- Consulta de productos e inventario.
- Consulta y filtrado de pedidos.
- Visualización del detalle de pedidos.
- Acceso de solo lectura a los módulos autorizados.

### Administrador

- Gestión de productos.
- Gestión de usuarios.
- Gestión de categorías.
- Control de inventario.
- Consulta de pedidos.
- Gestión de consultas de contacto.
- Activación y desactivación de usuarios.

### Funcionalidades generales

- Diseño responsive.
- Bootstrap y componentes reutilizables.
- Formularios con validaciones en español.
- Etiquetas semánticas HTML.
- Autocompletado de campos.
- Blogs y contenido informativo.
- Video multimedia integrado.
- Manejo centralizado de errores HTTP.

## Seguridad

La solución incorpora mecanismos de autenticación,
autorización y protección de sesiones:

- JWT firmado mediante RSA.
- Validación de emisor y audiencia.
- Control de acceso basado en roles.
- Refresh tokens con rotación y revocación.
- Cookies HttpOnly para renovación de sesiones.
- Protección CSRF.
- Configuración CORS.
- Contraseñas protegidas mediante BCrypt.
- Invalidación de sesiones mediante token version.
- Rutas protegidas en React.
- Validación de permisos en el backend.
- Claves criptográficas externas al repositorio.

## Integridad comercial

El backend centraliza las reglas de negocio:

- Validación de disponibilidad de productos.
- Control transaccional de inventario.
- Cálculo de precios, descuentos e IVA.
- Separación entre cotización y confirmación.
- Idempotencia en la creación de pedidos.
- Validación de importes enviados por el cliente.
- Persistencia del detalle histórico de compras.
- Auditoría comercial de pedidos.
- Comprobante basado en datos persistidos por la API.

El procesamiento de pagos es simulado y los comprobantes
emitidos no poseen validez tributaria.

## Estructura del frontend

```text
frontend/
├── public/
├── src/
│   ├── components/
│   ├── context/
│   ├── data/
│   ├── hooks/
│   ├── pages/
│   ├── services/
│   └── utils/
├── test/
├── scripts/
├── docs/
├── Dockerfile
├── nginx.conf
├── karma.conf.cjs
├── package-lock.json
└── package.json
```

## Instalación y ejecución

### Requisitos

- Node.js compatible con Vite 8.
- npm.
- Git.
- Backend Spring Boot operativo.
- PostgreSQL configurado en el backend.
- Microsoft Edge compatible con las pruebas headless.

### Clonar repositorio

```bash
git clone https://github.com/rimsfar73/pasteleria1000sabores-ea3-frontend.git

cd pasteleria1000sabores-ea3-frontend

npm ci
```

### Configurar API

Crear el archivo local `.env.development`:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

El puerto debe coincidir con el backend utilizado.

Durante la validación final también se utilizó el puerto
18080 para la API REST.

### Ejecutar entorno de desarrollo

```bash
npm run dev
```

Aplicación disponible normalmente en:

http://localhost:5173

### Compilar para producción

```bash
npm run build
```

## Testing y aseguramiento de calidad

### Frontend — Karma, Jasmine e Istanbul

Resultados verificados el 14/12/2026:

| Métrica | Cobertura | Elementos cubiertos |
|---|---:|---:|
| Sentencias | 94,38% | 1008/1068 |
| Ramas | 91,30% | 872/955 |
| Funciones | 92,48% | 283/306 |
| Líneas | 94,51% | 845/894 |

**355 pruebas aprobadas en 34 archivos de pruebas.**

### Backend — JUnit, Mockito y JaCoCo

| Métrica | Cobertura |
|---|---:|
| Instrucciones | 90,91% |
| Ramas | 90,24% |
| Métodos | 91,36% |
| Líneas | 90,81% |

**207 pruebas aprobadas.**

Los dos componentes superaron el objetivo interno
del 90% en las cuatro métricas de cobertura.

### Ejecutar controles frontend

```bash
npm run lint
npm test
npm run test:coverage
npm run build
npm audit --omit=dev
```

### Reportes

- `coverage/`: reportes generados por Istanbul.
- `docs/INFORME_COBERTURA_EA3_GENERADO.md`:
  informe generado mediante el script de cobertura.
- Backend: `target/site/jacoco/index.html`.

### Auditoría de dependencias

Durante la validación final se reportaron:

- 0 vulnerabilidades en dependencias de producción.
- 6 vulnerabilidades moderadas en dependencias de desarrollo.

Las vulnerabilidades de desarrollo se registraron como
riesgo residual. No se aplicaron actualizaciones forzadas
que pudieran comprometer la estabilidad de las pruebas.

## Evolución de cobertura frontend

| Indicador | EA3 (23/11/2026) | ETF | Mejora |
|---|---:|---:|---:|
| Pruebas | 246 | 355 | +109 |
| Sentencias | 88,26% | 94,38% | +6,12 pp |
| Ramas | 80,28% | 91,30% | +11,02 pp |
| Funciones | 86,77% | 92,48% | +5,71 pp |
| Líneas | 91,44% | 94,51% | +3,07 pp |

pp: puntos porcentuales.

## Integración REST

La comunicación entre frontend y backend se realiza
mediante endpoints REST versionados bajo `/api/v1`.

La documentación de la API está disponible mediante Swagger.

```text
http://localhost:8080/swagger-ui/index.html
http://localhost:8080/v3/api-docs
```

Ajustar el puerto según la configuración del backend.

Las pruebas de integración mediante Postman registraron
46 aserciones aprobadas en una ejecución de 27 solicitudes.

## Validación de entrega ETF

Los proyectos fueron empaquetados mediante `git archive`
y posteriormente extraídos en un directorio independiente.

Controles realizados:

- Integridad de los archivos comprimidos.
- Verificación mediante SHA-256.
- Instalación limpia de dependencias.
- Análisis estático.
- Pruebas automatizadas.
- Compilación frontend y backend.
- Conexión PostgreSQL durante pruebas de integración.
- Validación de migraciones Flyway.

Los paquetes excluyen dependencias instaladas,
directorios de compilación, metadatos Git y archivos
locales de claves privadas.

### Versiones entregadas

| Componente | Rama | Commit |
|---|---|---|
| Frontend | main | 58dd15a |
| Backend | refactor/backend-packages | f8e76f3 |

Las métricas documentadas corresponden a las versiones
entregadas en la ETF.

## Roadmap de evolución

Propuestas posteriores a la entrega académica:

- [ ] Orquestación mediante Docker Compose.
- [ ] CI/CD mediante GitHub Actions.
- [ ] Pruebas de carga y concurrencia.
- [ ] Pruebas E2E mediante Playwright.
- [ ] Observabilidad y monitoreo.
- [ ] Dashboard de inteligencia comercial.
- [ ] Gestión avanzada del ciclo de pedidos.
- [ ] Gestión de movimientos de inventario.
- [ ] Fortalecimiento de seguridad.
- [ ] Despliegue cloud.
- [ ] Integración con una pasarela de pago real.

Estas funcionalidades representan mejoras futuras y
no forman parte del alcance entregado en la ETF.

## Repositorios

- **Frontend:** https://github.com/rimsfar73/pasteleria1000sabores-ea3-frontend
- **Backend:** https://github.com/rimsfar73/pasteleria1000sabores-ea3-backend

## Equipo de desarrollo

**Duoc UC — Ingeniería Informática**

**Asignatura:** Desarrollo Fullstack II (DSY1104).

- Christian Quiroz Roa.
- Rimsky Farías Soto.

---

Proyecto académico con fines de aprendizaje y demostración.

No procesa pagos reales ni emite documentos tributarios.
