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
if not exist "Coach\classi" mkdir "Coach\classi"
javac -source 8 -target 8 -encoding UTF-8 -d "Coach\classi" Archivio.java AnimazioneMossa.java DiffAI.java MinecraftButton.java Sfondo.java Stile.java "Coach\src\Allenamento.java" "Coach\src\Casella.java" "Coach\src\FinestraOthello.java" "Coach\src\MainMenu.java" "Coach\src\ModalitaGioco.java" "Coach\src\OthelloGame.java"
if errorlevel 1 (
    echo Compilazione della variante Coach non riuscita.
    pause
    exit /b 1
)
jar cfe "Coach\Othello-Coach.jar" MainMenu -C "Coach\classi" . -C . Immagini -C . SfondoOthello.png
if errorlevel 1 (
    echo Creazione del JAR Coach non riuscita.
    pause
    exit /b 1
)
echo Progetto e variante Coach compilati. Ora apri AVVIA.bat.
pause
