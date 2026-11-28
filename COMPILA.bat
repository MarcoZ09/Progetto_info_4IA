@echo off
cd /d "%~dp0"
if not exist "classi" mkdir "classi"
setlocal EnableDelayedExpansion
set "SORGENTI="
for %%F in (*.java) do (
    if /I not "%%~nxF"=="ModalitaGioco (2).java" set "SORGENTI=!SORGENTI! "%%F""
)
javac -source 8 -target 8 -encoding UTF-8 -d "classi" %SORGENTI%
if errorlevel 1 (
    echo Compilazione non riuscita. Controlla di avere il JDK installato.
    pause
    exit /b 1
)
jar cfe "Othello.jar" MainMenu -C "classi" . -C . Immagini -C . SfondoOthello.png
if errorlevel 1 (
    echo Creazione del file JAR non riuscita.
    pause
    exit /b 1
)
echo Progetto compilato. Ora apri AVVIA.bat.
pause
