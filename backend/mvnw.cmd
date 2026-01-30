@echo off
:: Maven Wrapper simplified check
:: Just call the PowerShell script which is known to work
powershell -ExecutionPolicy Bypass -NoProfile -File "%~dp0mvnw.ps1" %*
if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
