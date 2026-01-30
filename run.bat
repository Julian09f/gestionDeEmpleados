@echo off
cd /d "%~dp0"

echo ==========================================
echo   LANZADOR DEL SISTEMA DE REGISTRO
echo ==========================================

echo [1/3] Limpiando procesos antiguos...
taskkill /F /IM java.exe 2>nul
taskkill /F /IM node.exe 2>nul
if exist "backend\data\*.db" del /f /q "backend\data\*.db" 2>nul
echo Hecho.
echo.

echo [2/3] Abriendo ventanas de servidores...

:: FRONTEND
start "FRONTEND" cmd /k "cd frontend && npm install && npm run dev || pause"

:: BACKEND
set "JAVA_PATH=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
set "CMD_BACKEND=cd backend && set JAVA_HOME=%JAVA_PATH%&& set PATH=%JAVA_PATH%\bin;%%PATH%%&& call mvnw.cmd spring-boot:run || pause"
start "BACKEND" cmd /k "%CMD_BACKEND%"

echo [3/3] Abriendo navegador...
timeout /t 5 /nobreak >nul
start http://localhost:5173

echo.
echo ==========================================
echo   SISTEMA INICIANDO
echo ==========================================
echo.
echo Revisa las otras dos ventanas (BACKEND y FRONTEND).
echo No las cierres mientras uses el programa.
echo.
pause
