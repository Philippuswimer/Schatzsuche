@echo off
cd /d "%~dp0"
set "PATH=%~dp0..\PortableGit\cmd;%PATH%"

:: Wandelt den Pfad zur .git-credentials in saubere Schraegstriche um
for %%I in ("%~dp0..\.git-credentials") do set "CRED_FILE=%%~fI"
set "CRED_FILE=%CRED_FILE:\=/%"

echo === 1. Lokale Aenderungen auf dem Stick sichern ===
git -c safe.directory=* add .
set /p msg="Was hast du geaendert? (Enter fuer Auto-Text): "
if "%msg%"=="" set msg=Update vom USB-Stick
git -c safe.directory=* commit -m "%msg%"

echo.
echo === 2. Neue Daten von GitHub holen ===
git -c safe.directory=* -c credential.helper="store --file=%CRED_FILE%" pull --rebase

echo.
echo === 3. Alles zu GitHub hochladen ===
git -c safe.directory=* -c credential.helper="store --file=%CRED_FILE%" push

echo.
echo Fertig!
pause
