@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>&1
if errorlevel 1 (
  echo No se encontro Python Launcher. Ejecuta el archivo .py con Python 3.
  pause
  exit /b 1
)
py -3 "%~dp0AquaControl-QA-WIFI.py"
set "RESULT=%ERRORLEVEL%"
echo.
echo Codigo de salida: %RESULT%
pause
exit /b %RESULT%
