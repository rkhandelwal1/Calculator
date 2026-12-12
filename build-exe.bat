@echo off
echo Step 1/2: Building custom Java runtime with jlink...
call mvn clean javafx:jlink
if errorlevel 1 (
    echo Maven jlink build failed.
    pause
    exit /b 1
)

echo Step 2/2: Packaging standalone Windows .exe with jpackage...
jpackage --type app-image --name "JavaCalculator" --runtime-image target/calculator-runtime --module com.calculator/com.calculator.CalculatorApp --dest target/dist
if errorlevel 1 (
    echo jpackage failed.
    pause
    exit /b 1
)

echo.
echo Done! Your app is ready at: target\dist\JavaCalculator\JavaCalculator.exe
pause
