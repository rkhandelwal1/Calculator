@echo off
echo Building JavaCalculator from the latest local Java sources...
if exist "%~dp0mvnw.cmd" (
    call "%~dp0mvnw.cmd" clean install
) else (
    call mvn clean install
)
if errorlevel 1 (
    echo Maven build failed.
    pause
    exit /b 1
)

echo.
echo Done! Your app is ready at: target\dist\JavaCalculator\JavaCalculator.exe
pause
