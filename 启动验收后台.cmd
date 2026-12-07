@echo off
title Campus Admin (Acceptance)

rem Clear lowercase proxy vars: PowerShell 5.1 Start-Process fails when both
rem HTTPS_PROXY and https_proxy exist in the environment.
set https_proxy=
set http_proxy=
set no_proxy=
set ALL_PROXY=
set all_proxy=

echo Starting Redis, backend and admin preview...
echo First start takes about 15-25 seconds. Keep this window open.
echo.

powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\start-local.ps1"

if errorlevel 1 (
    echo.
    echo [FAILED] See the error above and send a screenshot to the assistant.
    pause
    exit /b 1
)

echo.
echo [OK] Admin: http://127.0.0.1:8081
echo You may close this window. The services keep running.
echo To stop: powershell -ExecutionPolicy Bypass -File "%~dp0scripts\stop-local.ps1"
echo.
timeout /t 8 >nul
