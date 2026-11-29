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
java -jar "Coach\Othello-Coach.jar"
if errorlevel 1 (
    echo.
    echo Avvio non riuscito. Controlla il messaggio di errore qui sopra.
    echo Verifica che Coach\Othello-Coach.jar non sia danneggiato e che Java sia aggiornato.
    pause
    exit /b 1
)
