# Administración de usuarios — v5.2 candidate

El rol ROLE_ADMIN accede a una pantalla administrativa independiente. No se
habilita Room, el catálogo offline ni el acceso operativo para ADMIN. Los
usuarios OPERARIO y SUPERVISOR conservan el flujo 5.1. El backend es la
autoridad sobre los permisos: las restricciones de interfaz no los sustituyen.

## Operaciones

- Listado, búsqueda por nombre/username y filtro por estado.
- Alta de operarios y supervisores; username inmutable.
- Edición de nombre, rol y estado; baja lógica mediante DELETE y reactivación.
- Restablecimiento de contraseña de trabajadores por ADMIN; cada cuenta cambia
  su propia contraseña mediante Mi clave / Mi contraseña.
- Fecha de creación y último acceso registrados por el servidor (UTC).
  No se mide tiempo de permanencia; no se inventan registros históricos.
- El ADMIN no edita, desactiva ni restablece otras cuentas ADMIN por este CRUD.
  No se guardan credenciales ADMIN offline. Una respuesta 401 revoca la sesión
  y el verificador local de esa cuenta; los registros Room no se eliminan.
  Mientras un dispositivo operativo permanece desconectado, no puede conocer
  una revocación del servidor hasta que vuelva a comunicarse (límite legado 24 h).

## QA

Usar backend v5.2 en base app_bebederos_qa_v52, puerto 8081, nunca la base
principal durante las pruebas. Compilar contra emulador 10.0.2.2:8081 con
AQUA_ALLOW_HTTP=true solo en laboratorio. Probar login ADMIN, buscar, alta,
edición, duplicado, desactivación, reactivación y restablecimiento, comprobar
en PostgreSQL sin consultar password_hash. Probar login con cuenta desactivada
y contraseña anterior (rechazo), cambio de contraseña propia, pérdida de red
(no hay CRUD offline), y regresión de operario/supervisor. No publicar antes
de completar estas pruebas.
