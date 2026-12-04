@echo off
setlocal
cd /d "%~dp0"
echo ControlTrip - iniciando na pasta %CD%
where pwsh.exe >nul 2>&1
if not errorlevel 1 (
    pwsh.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\Iniciar-Aplicacao.ps1" %*
    goto resultado
)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\Iniciar-Aplicacao.ps1" %*
:resultado
if errorlevel 1 (
    echo.
    echo Nao foi possivel iniciar o ControlTrip. Confira a mensagem acima.
    pause
    exit /b 1
)
endlocal
