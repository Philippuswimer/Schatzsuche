@echo off
cd /d "%~dp0"
set "PATH=%~dp0..\PortableGit\cmd;%PATH%"

:: Erlaubt den aktuellen USB-Stick-Ordner auf fremden PCs (egal ob D:, E: oder F:)
set "REPO_DIR=%~dp0"
set "REPO_DIR=%REPO_DIR:\=/%"
set "REPO_DIR=%REPO_DIR:~0,-1%"
git -c safe.directory="*" config --global --add safe.directory "%REPO_DIR%" 2>nul

echo === 1. Lokale Aenderungen auf dem Stick sichern ===
git add .
set /p msg="Was hast du geaendert? (Enter fuer Auto-Text): "
if "%msg%"=="" set msg=Update vom USB-Stick
git commit -m "%msg%"

echo.
echo === 2. Neue Daten von GitHub holen ===
git pull --rebase

echo.
echo === 3. Alles zu GitHub hochladen ===
git push

echo.
echo Fertig!
pause
