@echo off
cd /d "%~dp0"
set "PATH=%~dp0..\PortableGit\cmd;%PATH%"

:: Nutzt Git mit dem Token direkt vom USB-Stick und umgeht fremde PC-Sperren
set "GIT_CMD=git -c safe.directory=* -c credential.helper="store --file=%~dp0..\.git-credentials""

echo === 1. Lokale Aenderungen auf dem Stick sichern ===
%GIT_CMD% add .
set /p msg="Was hast du geaendert? (Enter fuer Auto-Text): "
if "%msg%"=="" set msg=Update vom USB-Stick
%GIT_CMD% commit -m "%msg%"

echo.
echo === 2. Neue Daten von GitHub holen ===
%GIT_CMD% pull --rebase

echo.
echo === 3. Alles zu GitHub hochladen ===
%GIT_CMD% push

echo.
echo Fertig!
pause
