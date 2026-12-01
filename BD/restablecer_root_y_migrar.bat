@echo off
REM Restablece la contrasena de root en MariaDB y aplica la migracion de prioridad.
REM Ejecutar en cmd COMO ADMINISTRADOR.
REM Usa en la contrasena solo letras, numeros y - _ . @ #  (sin espacios ni comillas).

setlocal EnableDelayedExpansion
set "BASE=C:\Program Files\MariaDB 13.0"
set "SERVER=%BASE%\bin\mysqld.exe"
set "CLIENT=%BASE%\bin\mariadb.exe"
set "INI=%BASE%\data\my.ini"
set "SERVICE=MariaDB"
set "MIGRATION=%~dp0migracion_prioridad_rutinas.sql"
set "CONN=-u root -h 127.0.0.1 --protocol=TCP"

net session >nul 2>&1
if errorlevel 1 (
    echo Abre cmd como administrador y vuelve a ejecutar este archivo.
    exit /b 1
)

REM 1. Pedir la nueva contrasena (se ve en pantalla mientras la escribes)
set "PASS1="
set "PASS2="
set /p "PASS1=Nueva contrasena para root: "
set /p "PASS2=Repite la contrasena: "
cls
if "!PASS1!"=="" (echo La contrasena esta vacia. & exit /b 1)
if not "!PASS1!"=="!PASS2!" (echo Las contrasenas no coinciden. & exit /b 1)
set "PASS2="

REM 2. Detener el servicio y arrancar MariaDB sin verificar contrasenas (solo local)
echo Deteniendo el servicio %SERVICE%...
net stop %SERVICE%
if errorlevel 1 (echo No se pudo detener el servicio. & exit /b 1)
call :wait_down

echo Arrancando MariaDB en modo de recuperacion (solo 127.0.0.1)...
start "" /b "%SERVER%" "--defaults-file=%INI%" --skip-grant-tables --bind-address=127.0.0.1
call :wait_up
if errorlevel 1 (echo El servidor temporal no arranco. & goto :restore)

REM 3. Migracion (solo si la columna aun no existe)
set "EXISTS=0"
"%CLIENT%" %CONN% -N -e "SELECT 'SI_EXISTE' FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='huellario_db' AND TABLE_NAME='routines' AND COLUMN_NAME='priority'" | find "SI_EXISTE" >nul && set "EXISTS=1"
if "!EXISTS!"=="0" (
    echo Aplicando migracion de prioridad...
    "%CLIENT%" %CONN% huellario_db < "%MIGRATION%"
    if errorlevel 1 (echo Fallo la migracion. & goto :restore)
) else (
    echo La columna priority ya existia; no se aplica de nuevo.
)

REM 4. Cambiar la contrasena de root y apagar el servidor temporal
echo Cambiando la contrasena de root...
"%CLIENT%" %CONN% -e "FLUSH PRIVILEGES; ALTER USER IF EXISTS 'root'@'localhost' IDENTIFIED BY '!PASS1!'; ALTER USER IF EXISTS 'root'@'127.0.0.1' IDENTIFIED BY '!PASS1!'; ALTER USER IF EXISTS 'root'@'::1' IDENTIFIED BY '!PASS1!'; SHUTDOWN;"
if errorlevel 1 (echo No se pudo cambiar la contrasena. & goto :restore)
call :wait_down

REM 5. Arrancar el servicio normal y verificar con la nueva contrasena
echo Arrancando de nuevo el servicio %SERVICE%...
net start %SERVICE%
"%CLIENT%" %CONN% -p!PASS1! huellario_db -e "SHOW COLUMNS FROM routines LIKE 'priority'"
if errorlevel 1 (
    echo No se pudo verificar con la nueva contrasena.
) else (
    echo.
    echo Listo: root tiene la nueva contrasena y la columna priority existe.
)
set "PASS1="
exit /b 0

REM ---- Si algo falla: apagar el servidor temporal y volver al servicio normal ----
:restore
"%CLIENT%" %CONN% -e "SHUTDOWN" >nul 2>&1
call :wait_down
tasklist /fi "imagename eq mysqld.exe" | find /i "mysqld.exe" >nul && taskkill /im mysqld.exe /f >nul
echo Arrancando de nuevo el servicio %SERVICE%...
net start %SERVICE%
set "PASS1="
exit /b 1

REM ---- Espera hasta 60 s a que el puerto 3306 quede libre ----
:wait_down
for /l %%i in (1,1,60) do (
    netstat -ano | findstr ":3306 " | findstr LISTENING >nul || exit /b 0
    timeout /t 1 /nobreak >nul
)
exit /b 1

REM ---- Espera hasta 60 s a que el servidor temporal responda ----
:wait_up
for /l %%i in (1,1,60) do (
    "%CLIENT%" %CONN% -e "SELECT 1" >nul 2>&1 && exit /b 0
    timeout /t 1 /nobreak >nul
)
exit /b 1
