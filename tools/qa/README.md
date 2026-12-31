# AquaControl — Asistente QA Wi-Fi (v5.2)

Lanzador de desarrollo para probar Android y Spring Boot en una red privada de confianza. No es un instalador de producción.

## Requisitos

- Windows 10/11 y Python 3 (Python Launcher).
- Git y repositorios locales en el escritorio del usuario: `AquaControl` y `aquacontrol-backend`, ambos en `feature/admin-usuarios` (rama QA de v5.2).
- PostgreSQL activo y base de pruebas `app_bebederos_qa_v52` previamente preparada.
- Para el arranque automático: Maven y JDK 21 en PATH.
- Para compilar Android: SDK instalado y Gradle Wrapper del proyecto.
- Para autenticación: credenciales de PostgreSQL QA y archivos PEM de firma y verificación JWT configurados por el desarrollador, fuera del repositorio.

## Uso

1. Abrir `Iniciar-AquaControl-QA-WIFI.cmd` con doble clic, o ejecutar `py -3 AquaControl-QA-WIFI.py` desde esta carpeta.
2. Seleccionar el modo:
   - **1:** usar el backend QA ya iniciado desde IntelliJ en la IP local detectada.
   - **2:** compilar y arrancar el backend QA. Detener primero cualquier backend que ocupe el puerto del asistente.
   - **3:** eliminar únicamente la regla de firewall creada por este asistente.
3. Seleccionar la interfaz privada y confirmar que la base es exclusivamente QA, escribiendo `QA`.
4. Si es necesario, Windows solicitará elevación UAC para la regla de firewall. No desactiva el firewall ni abre puertos en el router.
5. En modo 2, escribir el usuario de PostgreSQL y su contraseña (entrada oculta cuando no está ya en el entorno). Indicar las rutas reales de los PEM existentes sin copiar los archivos al repositorio. Opcionalmente el lanzador guarda **solo el usuario de BD y las rutas** en `config-local.json`, excluido por Git.
6. Abrir en el navegador del teléfono la URL mostrada por el asistente. El teléfono y PC deben estar en la misma red privada con conectividad entre ellos. Confirmar `s` únicamente si el teléfono recibe el estado `OPERATIVO`.
7. Generar la APK debug si se necesita. Se verifica la URL local en BuildConfig y en el APK y se calcula SHA-256. Transferir la APK al teléfono por un canal de confianza e instalar como actualización, sin borrar los datos locales.
8. Al terminar, sincronizar los registros pendientes y, en modo 2, detener Java con Ctrl+C en la consola del backend. En modo 1 se detiene desde IntelliJ.

## Parámetros y límites

- Puerto QA: TCP 8081, limitado a la IP y subred IPv4 privada seleccionadas. Se reutiliza una regla existente compatible; no se modifica ninguna regla ajena.
- Base exclusiva QA: `app_bebederos_qa_v52`. El endpoint raíz acredita disponibilidad HTTP, no la identidad de la base: en modo 1 se debe confirmar también la configuración de IntelliJ.
- La compilación Android recibe `AQUA_BACKEND_URL` mediante una propiedad de Gradle por ejecución. No modifica `gradle.properties`.
- Si cambia la IP local, hay que verificar o volver a compilar la APK.
- El arranque automático usa Hibernate `validate`, desactiva la inicialización SQL y el bootstrap ADMIN y omite los tests Maven durante la compilación de arranque. **No ejecuta migraciones ni sustituye la regresión.**
- El entorno usa HTTP sin cifrar y APK debug; no debe exponerse a redes públicas. Producción requiere configuración propia, HTTPS y firma de distribución.

## Diagnóstico

- Comprobar la IP local con `ipconfig` y el perfil de red con `Get-NetConnectionProfile` en PowerShell.
- Consultar la URL exacta indicada por el lanzador, primero desde el PC y después desde el navegador del teléfono. Si solo responde el PC, revisar que la red permita comunicación entre clientes y la regla del firewall.
- Si el navegador del teléfono funciona pero no la app, verificar la URL empaquetada y que se haya instalado la APK más reciente.
- ADMIN no permite login offline. Las cuentas operativas necesitan un login online previo en el mismo entorno y dispositivo para habilitar acceso offline.
- Si se vuelve al emulador, comprobar su URL de backend antes de compilar; `10.0.2.2` representa el loopback del equipo anfitrión desde el emulador.

## Seguridad del repositorio

El código del asistente es versionable; la configuración de cada equipo no. No hacer commit de `config-local.json`, claves PEM, contraseñas, archivos .env, APK, backups, logs, datos de pruebas de usuarios reales ni IP de una instalación concreta. Revisar `git status --short` y el diff en staging antes de hacer commit. El .gitignore no sustituye la revisión ni elimina archivos ya versionados.
