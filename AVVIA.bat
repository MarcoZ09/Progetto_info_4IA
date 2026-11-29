@echo off
cd /d "%~dp0"
if not exist "Coach\Othello-Coach.jar" (
    echo Coach\Othello-Coach.jar non trovato. Estrai tutto lo ZIP e riapri AVVIA.bat.
    pause
    exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
    echo Java non trovato. Installa Java 8 o successivo e riprova.
    pause
    exit /b 1
)
powershell -NoProfile -Command "$jar=(Get-Item 'Coach\Othello-Coach.jar').LastWriteTimeUtc; $files=@('COMPILA.bat','Archivio.java','AnimazioneMossa.java','DiffAI.java','MinecraftButton.java','Sfondo.java','Stile.java','Coach\src\Allenamento.java','Coach\src\Casella.java','Coach\src\FinestraOthello.java','Coach\src\MainMenu.java','Coach\src\ModalitaGioco.java','Coach\src\OthelloGame.java'); foreach($file in $files){if((Get-Item $file).LastWriteTimeUtc -gt $jar){exit 1}}"
if errorlevel 1 (
    echo I sorgenti sono piu' recenti del JAR. Ricompilo il progetto...
    call COMPILA.bat
    if errorlevel 1 exit /b 1
)
java -jar "Coach\Othello-Coach.jar"
if errorlevel 1 (
    echo.
    echo Avvio non riuscito. Controlla il messaggio di errore qui sopra.
    echo Verifica che Coach\Othello-Coach.jar non sia danneggiato e che Java sia aggiornato.
    pause
    exit /b 1
)
