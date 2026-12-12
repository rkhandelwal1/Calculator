@echo off
echo Starting Windows Java Calculator...
if exist "%~dp0mvnw.cmd" (
    call "%~dp0mvnw.cmd" clean javafx:run
) else (
    call mvn clean javafx:run
)
if errorlevel 1 (
    echo.
    echo Something went wrong. Make sure JDK 21 and Maven are installed and on PATH.
    pause
)
