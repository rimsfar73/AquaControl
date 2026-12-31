"""Asistente local Windows para AquaControl QA v5.2. No usa la BD original."""
import base64
import getpass
import hashlib
import ipaddress
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.request
import zipfile

PORT = 8081
DB = "jdbc:postgresql://localhost:5432/app_bebederos_qa_v52"
RULE = "AquaControl-QA-WiFi-Launcher"
DISPLAY = "AquaControl QA WiFi (asistente)"
ROOT = Path(__file__).resolve().parent
CFG = ROOT / "config-local.json"
BACK = Path.home() / "Desktop" / "aquacontrol-backend"
FRONT = Path.home() / "Desktop" / "AquaControl"
PS = "powershell.exe"
PRIVATE = [ipaddress.ip_network(s) for s in ("10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16")]


def ps_quote(text):
    return "'" + str(text).replace("'", "''") + "'"


def encoded(script):
    return base64.b64encode(script.encode("utf-16-le")).decode("ascii")


def ps(script, *, capture=True):
    prefix = "$ErrorActionPreference='Stop';[Console]::OutputEncoding=[System.Text.Encoding]::UTF8;"
    args = [PS, "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded(prefix + script)]
    result = subprocess.run(args, check=True, capture_output=capture, encoding="utf-8-sig", errors="replace")
    return (result.stdout or "").strip()


def ps_json(script):
    raw = ps(script)
    if not raw or raw == "null":
        return []
    data = json.loads(raw)
    return data if isinstance(data, list) else [data]


def elegir_red():
    rows = ps_json(r"""
$r = @(Get-NetIPConfiguration | Where-Object {
    $_.NetAdapter.Status -eq 'Up' -and $_.IPv4DefaultGateway
} | ForEach-Object {
    $p = Get-NetConnectionProfile -InterfaceIndex $_.InterfaceIndex -ErrorAction SilentlyContinue
    foreach ($a in $_.IPv4Address) {
        [pscustomobject]@{ip=$a.IPAddress; prefix=$a.PrefixLength;
            alias=$_.InterfaceAlias; profile=[string]$p.NetworkCategory}
    }
})
ConvertTo-Json -InputObject $r -Compress
""")
    candidates = []
    for row in rows:
        try:
            interface = ipaddress.IPv4Interface(f"{row['ip']}/{row['prefix']}")
        except (ValueError, KeyError):
            continue
        if row.get("profile") == "Private" and interface.network.prefixlen >= 16 and any(
                interface.network.subnet_of(private) for private in PRIVATE):
            candidates.append((row, interface))
    if not candidates:
        raise RuntimeError("No se encontró una red privada IPv4 compatible. Si es tu red doméstica, verifica el perfil en Configuración > Red e Internet. No se cambia automáticamente.")
    candidates.sort(key=lambda x: (not ("wi-fi" in x[0]["alias"].lower() or "wifi" in x[0]["alias"].lower()), x[0]["alias"]))
    for i, (row, interface) in enumerate(candidates, 1):
        print(f"  {i}. {row['alias']}: {interface.ip} / {interface.network} (privada)")
    choice = input("Interfaz QA [1]: ").strip() or "1"
    index = int(choice) - 1
    if not 0 <= index < len(candidates):
        raise RuntimeError("Selección de interfaz inválida.")
    row, interface = candidates[index]
    return str(interface.ip), str(interface.network), row["alias"]


def firewall_records():
    return ps_json(r"""
$r = @(Get-NetFirewallRule -PolicyStore ActiveStore | Where-Object {
    $_.Name -eq 'AquaControl-QA-WiFi-Launcher' -or $_.DisplayName -eq 'AquaControl QA 8081'
} | ForEach-Object {
    $p=$_ | Get-NetFirewallPortFilter
    $a=$_ | Get-NetFirewallAddressFilter
    [pscustomobject]@{name=$_.Name; enabled=[string]$_.Enabled; profile=[string]$_.Profile;
      direction=[string]$_.Direction; action=[string]$_.Action; protocol=[string]$p.Protocol;
      port=@($p.LocalPort); local=@($a.LocalAddress); remote=@($a.RemoteAddress)}
})
ConvertTo-Json -InputObject $r -Compress -Depth 4
""")


def as_network(value):
    try:
        return ipaddress.ip_network(str(value), strict=False)
    except ValueError:
        return None


def rule_matches(row, ip, subnet):
    return (row.get("enabled") == "True" and row.get("profile") == "Private"
            and row.get("direction") == "Inbound" and row.get("action") == "Allow"
            and row.get("protocol") in ("TCP", "6")
            and [str(x) for x in row.get("port", [])] == [str(PORT)]
            and row.get("local") == [ip]
            and len(row.get("remote", [])) == 1
            and as_network(row["remote"][0]) == ipaddress.ip_network(subnet))


def elevated(script):
    body = "$ErrorActionPreference='Stop'; try {" + script + "; exit 0} catch {Write-Error $_; exit 1}"
    command = encoded(body)
    ps("$p=Start-Process powershell.exe -Verb RunAs -Wait -PassThru "
       "-ArgumentList @('-NoProfile','-NonInteractive','-EncodedCommand'," + ps_quote(command)
       + "); if($p.ExitCode -ne 0){throw 'La operación elevada no se completó.'}")


def ensure_firewall(ip, subnet, alias):
    if any(rule_matches(r, ip, subnet) for r in firewall_records()):
        print("Firewall: regla privada existente compatible. No hace falta UAC.")
        return
    print("Windows solicitará autorización UAC para crear/actualizar únicamente la regla del asistente.")
    script = (
        "Get-NetFirewallRule -Name " + ps_quote(RULE) + " -ErrorAction SilentlyContinue | Remove-NetFirewallRule;"
        "New-NetFirewallRule -Name " + ps_quote(RULE) + " -DisplayName " + ps_quote(DISPLAY)
        + " -Direction Inbound -Action Allow -Protocol TCP -LocalPort 8081 -Profile Private"
        + " -LocalAddress " + ps_quote(ip) + " -RemoteAddress " + ps_quote(subnet)
        + " -InterfaceAlias " + ps_quote(alias) + " | Out-Null"
    )
    elevated(script)
    if not any(rule_matches(r, ip, subnet) for r in firewall_records()):
        raise RuntimeError("La regla no quedó activa con el alcance esperado.")
    print("Firewall: regla activa; solo red privada, IP y subred seleccionadas.")


def remove_own_rule():
    elevated("Get-NetFirewallRule -Name " + ps_quote(RULE) + " -ErrorAction SilentlyContinue | Remove-NetFirewallRule")
    print("Regla del asistente eliminada. No se toca la regla manual AquaControl QA 8081.")


def backend_args(ip):
    return [f"--server.port={PORT}", f"--server.address={ip}", "--spring.datasource.url=" + DB,
            "--spring.jpa.hibernate.ddl-auto=validate", "--spring.sql.init.mode=never",
            "--aqua.admin.bootstrap.enabled=false", "--spring.profiles.active=qa"]


def show_args(ip):
    print("\nArgumentos seguros QA para IntelliJ:")
    print("\n".join(backend_args(ip)))


def listeners():
    return ps_json(r"""
$r=@(Get-NetTCPConnection -State Listen -LocalPort 8081 -ErrorAction SilentlyContinue |
ForEach-Object {[pscustomobject]@{ip=$_.LocalAddress; pid=$_.OwningProcess}})
ConvertTo-Json -InputObject $r -Compress
""")


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def health(ip):
    try:
        opener = urllib.request.build_opener(urllib.request.ProxyHandler({}), NoRedirect())
        with opener.open(f"http://{ip}:{PORT}/", timeout=3) as result:
            data = json.loads(result.read(4096))
            return (result.status == 200 and data.get("estado") == "OPERATIVO"
                    and data.get("aplicacion") == "AquaControl Backend")
    except (OSError, ValueError, AttributeError):
        return False


def check_repo(path, expected):
    if not (path / expected).is_file():
        raise RuntimeError(f"No se encuentra {expected} en {path}.")
    branch = subprocess.check_output(["git", "-C", str(path), "branch", "--show-current"],
                                     encoding="utf-8", errors="replace").strip()
    if branch != "feature/admin-usuarios":
        raise RuntimeError(f"Rama no esperada en {path.name}: {branch}. No se cambia automáticamente.")
    print(f"{path.name}: rama {branch}")


def build_apk(ip):
    check_repo(FRONT, "gradlew.bat")
    url = f"http://{ip}:{PORT}/"
    print("\nCompilando APK debug con URL " + url + " (no modifica gradle.properties)...")
    apk = FRONT / "app/build/outputs/apk/debug/app-debug.apk"
    subprocess.run(["cmd.exe", "/d", "/c", "gradlew.bat", ":app:clean", ":app:assembleDebug",
                    "--no-configuration-cache", "-PAQUA_BACKEND_URL=" + url], cwd=FRONT, check=True)
    buildconfig = FRONT / "app/build/generated/source/buildConfig/debug/com/example/aquacontrol/BuildConfig.java"
    if not buildconfig.is_file():
        raise RuntimeError("No se encontró BuildConfig.java generado.")
    content = buildconfig.read_text(encoding="utf-8")
    urls = re.findall(r'\bBACKEND_URL\s*=\s*"([^"]+)"', content)
    if urls != [url]:
        raise RuntimeError(f"BuildConfig no contiene la URL esperada: {urls}. No se copiará la APK.")
    with zipfile.ZipFile(apk) as z:
        dex = [name for name in z.namelist() if re.fullmatch(r"classes\d*\.dex", name)]
        if not any(url.encode("ascii") in z.read(name) for name in dex):
            raise RuntimeError("La URL no se encontró en el DEX de la APK. No se copiará.")
    dest = FRONT.parent / f"AquaControl-v5.2-QA-WIFI-{ip}-{time.strftime('%Y%m%d-%H%M%S')}.apk"
    shutil.copy2(apk, dest)
    digest = hashlib.sha256(dest.read_bytes()).hexdigest()
    print(f"APK verificada: {dest}\nSHA-256: {digest}")
    print("Transfiere esta APK, no una antigua. Instala como actualización sin borrar datos.")
    return dest


def read_config():
    if not CFG.exists():
        return {}
    data = json.loads(CFG.read_text(encoding="utf-8"))
    if not isinstance(data, dict):
        raise RuntimeError("config-local.json no es válido.")
    return data


def key_path(env, cfg, var):
    default = env.get(var) or cfg.get(var) or ""
    while True:
        raw = input(f"{var} (ruta del PEM) [{default}]: ").strip().strip('"') or default
        if not raw:
            print("Se requiere una ruta existente.")
            continue
        path = Path(os.path.expandvars(raw)).expanduser()
        if not path.is_absolute():
            path = BACK / path
        path = path.resolve()
        if path.is_file():
            return str(path)
        print("Archivo no encontrado. No se regeneran las claves JWT.")


def backend_env():
    env = os.environ.copy()
    cfg = read_config()
    db_user = input(f"Usuario PostgreSQL de QA [{env.get('DB_USER') or cfg.get('DB_USER') or 'aquacontrol_app'}]: ").strip() or env.get("DB_USER") or cfg.get("DB_USER") or "aquacontrol_app"
    password = env.get("DB_PASSWORD") or env.get("SPRING_DATASOURCE_PASSWORD")
    if password:
        if input("Ya existe contraseña de BD en el entorno. ¿Usarla? [S/n]: ").strip().lower() == "n":
            password = None
    if not password:
        password = getpass.getpass("Contraseña PostgreSQL (NO la clave ADMIN de la app): ")
    if not password:
        raise RuntimeError("Contraseña de BD vacía.")
    keys = {var: key_path(env, cfg, var) for var in ("JWT_PRIVATE_KEY_PATH", "JWT_PUBLIC_KEY_PATH")}
    if input("¿Guardar solo usuario de BD y rutas de PEM para próximas sesiones? [S/n]: ").strip().lower() != "n":
        CFG.write_text(json.dumps({"DB_USER": db_user, **keys}, ensure_ascii=False, indent=2), encoding="utf-8")
        print("Configuración local no secreta guardada. No se guarda la contraseña.")
    for var in ("SPRING_APPLICATION_JSON", "SPRING_PROFILES_INCLUDE", "AQUA_ADMIN_BOOTSTRAP_PASSWORD"):
        env.pop(var, None)
    env.update({"DB_URL": DB, "SPRING_DATASOURCE_URL": DB,
                "DB_USER": db_user, "SPRING_DATASOURCE_USERNAME": db_user,
                "DB_PASSWORD": password, "SPRING_DATASOURCE_PASSWORD": password,
                "AQUA_ADMIN_BOOTSTRAP_ENABLED": "false", "SPRING_JPA_HIBERNATE_DDL_AUTO": "validate",
                "SPRING_SQL_INIT_MODE": "never", "SPRING_PROFILES_ACTIVE": "qa", **keys,
                "AUTH_JWT_PRIVATE_KEY_PATH": keys["JWT_PRIVATE_KEY_PATH"],
                "AUTH_JWT_PUBLIC_KEY_PATH": keys["JWT_PUBLIC_KEY_PATH"]})
    return env


def wait_health(ip, process, seconds=120):
    until = time.monotonic() + seconds
    while time.monotonic() < until:
        if process.poll() is not None:
            raise RuntimeError(f"Backend terminó con código {process.returncode}. Revisa su salida.")
        if health(ip):
            return
        time.sleep(2)
    raise RuntimeError("El backend no respondió dentro del plazo. Revisa Java/PostgreSQL y el log.")



def main():
    if os.name != "nt":
        raise RuntimeError("Este asistente requiere Windows 10/11 y Python 3.")
    print("=== AquaControl v5.2 | QA Wi-Fi privada | 8081 ===")
    print("No accede a la base original, no ejecuta migraciones ni modifica cuentas.")
    print("1. Preparar red y usar backend QA ya iniciado desde IntelliJ")
    print("2. Preparar red y arrancar automáticamente el backend QA")
    print("3. Solo eliminar la regla de firewall creada por este asistente")
    mode = input("Opción [1]: ").strip() or "1"
    if mode == "3":
        remove_own_rule()
        return
    if mode not in ("1", "2"):
        raise RuntimeError("Opción inválida.")
    ip, subnet, alias = elegir_red()
    print(f"URL de QA: http://{ip}:{PORT}/\nBase requerida: {DB}")
    if input("Confirma red privada de confianza y base exclusiva QA (escribe QA): ").strip() != "QA":
        raise RuntimeError("Cancelado sin cambios.")
    check_repo(BACK, "pom.xml")
    if not (BACK / "db/migrations/V5_2_01__administracion_usuarios.sql").is_file():
        raise RuntimeError("Falta la migración v5.2 en el repositorio. El asistente no la aplica.")
    show_args(ip)
    occupied = listeners()
    if mode == "2" and occupied:
        raise RuntimeError("Puerto 8081 ocupado. Detén IntelliJ/servidor anterior y reintenta, o usa opción 1. No se mata ningún proceso ajeno.")
    if mode == "1":
        if not any(r["ip"] == ip for r in occupied) or not health(ip):
            raise RuntimeError("Arranca IntelliJ con los argumentos impresos y vuelve a ejecutar. Debe escuchar en la IP seleccionada, no en loopback ni todas las interfaces.")
        if input("Confirma que IntelliJ realmente usa app_bebederos_qa_v52 (escribe QA): ").strip() != "QA":
            raise RuntimeError("Cancelado. / solo verifica disponibilidad HTTP, no identifica la BD.")
    ensure_firewall(ip, subnet, alias)
    process = None
    try:
        if mode == "2":
            if not shutil.which("mvn.cmd") or not shutil.which("java.exe"):
                raise RuntimeError("Maven/JDK no disponibles en PATH de Windows. Usa IntelliJ (opción 1).")
            print("\nPreparando JAR del backend (compilación, no regresión completa)...")
            subprocess.run(["cmd.exe", "/d", "/c", "mvn.cmd", "-DskipTests", "clean", "package"],
                           cwd=BACK, check=True)
            jar = BACK / "target/aquacontrol-backend-0.0.1-SNAPSHOT.jar"
            if not jar.is_file():
                raise RuntimeError("No se encontró el JAR esperado.")
            env = backend_env()
            if listeners():
                raise RuntimeError("El puerto 8081 fue ocupado durante la preparación.")
            process = subprocess.Popen(["java.exe", "-jar", str(jar),
                                        "--spring.config.location=classpath:/application.properties", *backend_args(ip)],
                                       cwd=BACK, env=env, creationflags=subprocess.CREATE_NEW_CONSOLE)
            del env
            wait_health(ip, process)
        print("\nBackend QA: OPERATIVO desde este PC.")
        print(f"Desde Chrome en el teléfono, en la misma Wi-Fi: http://{ip}:{PORT}/")
        print("El asistente no puede comprobar el teléfono: confirma que Chrome muestra OPERATIVO.")
        if input("¿Chrome del teléfono responde OPERATIVO? [s/N]: ").strip().lower() != "s":
            print("No se genera APK hasta verificar la red. Revisa la guía.")
        elif input("¿Generar una APK nueva? [S/n]: ").strip().lower() != "n":
            dest = build_apk(ip)
            os.startfile(str(dest.parent))
        else:
            print("Se omite la compilación. Usa solo una APK verificada con esta IP.")
        if process is None:
            print("El backend de IntelliJ continúa disponible; no se detiene desde aquí.")
    finally:
        if process is not None and process.poll() is None:
            print("\nBackend Java en una ventana de consola separada.")
            print("Mantén esa ventana abierta durante las pruebas. Cuando termines de sincronizar, deténlo allí con Ctrl+C.")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\nCancelado.")
        sys.exit(130)
    except Exception as exc:
        print(f"\nERROR: {exc}", file=sys.stderr)
        sys.exit(1)
