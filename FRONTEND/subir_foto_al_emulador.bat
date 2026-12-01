@echo off
REM Copia fotos al emulador de Android y las registra en la galeria.
REM USO: arrastra una o varias fotos y sueltalas encima de este archivo.
REM El emulador debe estar abierto.

set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" (
    echo No se encontro adb en "%ADB%".
    echo Revisa que Android Studio y su SDK esten instalados.
    pause
    exit /b 1
)

if "%~1"=="" (
    echo Arrastra una foto y sueltala encima de este archivo.
    pause
    exit /b 1
)

"%ADB%" get-state >nul 2>&1
if errorlevel 1 (
    echo El emulador no esta abierto. Abrelo desde Android Studio y vuelve a intentarlo.
    pause
    exit /b 1
)

:siguiente
if "%~1"=="" goto fin
echo Copiando "%~nx1" al emulador...
"%ADB%" push "%~1" "/sdcard/Download/%~nx1" >nul
if errorlevel 1 (
    echo   No se pudo copiar "%~nx1".
) else (
    "%ADB%" shell "content call --uri content://media/none --method scan_file --arg '/storage/emulated/0/Download/%~nx1'" >nul 2>&1
    echo   Lista: ya aparece en la galeria del emulador.
)
shift
goto siguiente

:fin
echo.
echo Abre la app, toca el circulo de la foto y busca en la pestana "Photos".
pause
