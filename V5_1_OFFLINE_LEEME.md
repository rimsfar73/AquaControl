# AquaControl v5.1-candidate — Offline & Connectivity

Base: AquaControl(20261207-220139).zip + aquacontrol-backend(20261207-220129).zip; propuesta Kickoff_EFT_AquaControl(1).docx.

**Estado: código candidato, sin certificación de compilación ni de funcionamiento en dispositivo.** No se hicieron push, commits remotos, cambios a PostgreSQL ni instalación de APK. Mantener repositorio oficial congelado si cerró EFT. Conservar respaldo de PostgreSQL y los dos ZIP originales. No sustituir entrega oficial sin autorización.

## Cambios
- Android: autenticación online existente, verificador offline PBKDF2-HMAC-SHA256 (600.000 iteraciones), sal aleatoria, MAC Keystore del verificador y metadatos de rol/vigencia, 24 h desde habilitación, 5 intentos fallidos antes de exigir acceso online. Android 8/API 26+ para habilitar el verificador. Android 7 puede seguir online. No se persiste contraseña ni JWT; un usuario que nunca se autenticó no ingresa offline. 401/403 de login revocan habilitación, sin fallback. La seguridad local supone el sandbox Android intacto; no es defensa absoluta contra equipo rooteado o manipulación del reloj.
- Room 7: caché del catálogo por consulta (granjas, galpones, líneas, detalle) y cola durable. Una base por cuenta+URL del servidor; se conserva intacto el archivo histórico aquacontrol.db sin asignar datos a una cuenta desconocida. En la primera conexión la nueva base se prepara desde backend; los datos simulados/antiguos de la base compartida no se trasladan automáticamente. La migración 6→7 está declarada; las bases por cuenta se crean directamente en 7. No cambiar URL mientras haya pendientes: se considera otro servidor/ámbito y no se transfiere automáticamente.
- Temperatura manual: Room + outbox en una transacción, incluso online; la simulación sigue local. Flushing: outbox con copia privada de fotografía. Los pendientes se visualizan en un panel global; no se fabrican IDs remotos. El historial confirmado de flushing mantiene la ruta existente, por lo que los pendientes se consultan en el panel separado. Las copias históricas de flushing se descargan al consultar una línea; no existe precarga completa de todos los históricos o fotos. La meteorología mantiene aviso de error cuando el servidor no responde. Ediciones y eliminaciones de registros remotos requieren servidor; se bloquea editar/eliminar temperatura pendiente. No se implementaron PUT/DELETE offline.
- WorkManager: red conectada + reintento exponencial; periodicidad mínima 15 min y solicitud inmediata al guardar/iniciar sesión. Se necesita un JWT vigente en memoria; tras cierre de proceso, login offline o expiración del token, los datos esperan al siguiente login online. El botón Reconectar lleva al login. No se guardan tokens persistentes ni se implementa refresh token. Los estados PENDING, RETRY, BLOCKED, SYNCED y el ID remoto quedan en Room. Los reintentos de foto conservan el ID del POST. La subida de foto usa PUT existente; probar sus reintentos. La cola es candidata a validación de concurrencia, no garantía de exactamente una vez.
- Backend: UUID opcional `operacionId` en los POST de temperatura/flushing, validación del propietario, tipo y huella del contenido, recibo JPA persistente `operacion_offline` con UUID PK y restricción única en registros. El recibo permanece si se elimina el registro (reenvío de registro eliminado retorna 410, conflicto de contenido/cuenta/tipo retorna 409). Una carrera de inserción única puede provocar 500 transitorio; siguiente reintento recupera el recibo ganador. No se cambian JWT RS256, RBAC, CSRF, rutas REST ni HATEOAS. Se mantiene compatibilidad con clientes sin UUID. Hibernate ddl-auto=update creará columnas/tabla; respaldar BD y verificar esquema antes de probar.
- APK: URL configurable y normalizada. Debug por defecto emulador 10.0.2.2; release requiere URL real suministrada (valor de reserva .invalid no es un servidor). HTTP en release solo opt-in `AQUA_ALLOW_HTTP=true` para laboratorio LAN. HTTPS para uso real. Sin claves JKS/RSA, APK, .git, caches o resultados de pruebas antiguos en ZIP.

## Arranque Windows / LAN

Backend (Git Bash; definir variables reales de la BD y las claves JWT existentes, nunca compartir secretos):
```
cd aquacontrol-backend
export DB_URL='jdbc:postgresql://localhost:5432/app_bebederos'
export DB_USER='aquacontrol_app'
# configurar DB_PASSWORD, JWT_PRIVATE_KEY_PATH y JWT_PUBLIC_KEY_PATH en entorno local
mvn clean test
mvn spring-boot:run
```
PowerShell: `ipconfig`; `Get-NetTCPConnection -LocalPort 8080 -State Listen`.
Celular y PC en la misma Wi-Fi privada. Permitir TCP 8080 en Firewall solo red privada y subnet local. Desde navegador del celular abrir `http://IP_DEL_PC:8080/` o `/api/v1/usuarios/me`: 200 (estado) o 401/403 (protegido) prueba llegada HTTP, no login exitoso. No exponer puerto a Internet.

Android (PowerShell, reemplazar la IPv4 de ejemplo por la real):
```
cd AquaControl
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug '-PAQUA_BACKEND_URL=http://192.168.1.50:8080/'
```
APK debug en `app/build/outputs/apk/debug/app-debug.apk`. Para release LAN, fijar propiedades en **gradle.properties de usuario** o pasar al comando Gradle:
```
.\gradlew.bat :app:assembleRelease '-PAQUA_BACKEND_URL=http://192.168.1.50:8080/' '-PAQUA_ALLOW_HTTP=true'
```
`assembleRelease` por sí solo no garantiza firma: generar APK firmada con el JKS existente en Android Studio (asegurarse de que las propiedades de usuario estén configuradas) o firmar con apksigner. No copiar .jks al repo. Para HTTPS usar URL HTTPS y omitir AQUA_ALLOW_HTTP. Si se cambia la firma, Android no actualiza la APK anterior; hacer respaldo antes de desinstalar. No desinstalar si hay pendientes sin sincronizar.

## Validación obligatoria
1. Compilar ambos proyectos y ejecutar suites. Las nuevas pruebas de código están en OfflineSessionTest.kt y OperacionOfflineTest.java. Revisar reports; no se ejecutaron aquí.
2. Arrancar servidor, login operario desde teléfono, esperar que catálogo termine, entrar a granjas/galpones/líneas. Registrar temperatura y flushing con foto; ver pendientes y luego verificar PostgreSQL. Probar supervisor y restricciones.
3. Detener Spring Boot (sin desinstalar APK). Cerrar sesión, introducir credenciales correctas, aceptar "Continuar en modo offline". Contraseña incorrecta debe ser denegada. Probar instalación nueva sin login inicial: offline debe denegarse. Probar 401/403 con backend activo: no ofrecer modo offline.
4. Desactivar Wi-Fi; navegar por catálogo descargado; registrar temperatura y flushing con foto; cerrar/reabrir APK, reingresar offline y comprobar pendientes y medición en historial local. Verificar que otro usuario no vea pendientes.
5. Encender servidor y Wi-Fi. Pulsar Reconectar / iniciar sesión, ingresar online con misma cuenta y misma URL. Pulsar Sincronizar si hay pendientes. Comprobar reducción del panel, ID remoto y evidencia en PostgreSQL; repetir POST con mismo UUID y contenido: mismo ID; otro contenido: 409; borrar registro y reenviar: 410. Verificar reintento por caída durante POST y durante PUT foto; no duplicar filas.
6. Probar vencimiento, bloqueo por 5 fallos, errores HTTP, pérdida de proceso, migración Room, concurrencia y navegación. Generar y verificar APK firmada (`apksigner verify --verbose --print-certs`). No considerar versión final hasta completar pruebas.

## Verificación en el entorno de generación
Inspección estática y empaquetado de código; no hay SDK Android, distribución Gradle/Maven ni dependencias instaladas para reproducir build. Wrappers no lograron obtener distribuciones. No se usaron informes de tests antiguos como prueba de esta versión. Requiere validar compilación local y corregir eventuales incompatibilidades antes de presentar.
