@echo off
echo Starting Windows Java Calculator...
call mvn clean javafx:run
if errorlevel 1 (
    echo.
    echo Something went wrong. Make sure JDK 21 and Maven are installed and on PATH.
    pause
)
