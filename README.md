# Windows Java Calculator

A dark-themed Windows desktop calculator built with **Java 21**, **JavaFX 21**, and **Maven**, featuring `BigDecimal` precision and full keyboard + mouse support.

## Requirements

- JDK 21+
- Apache Maven 3.9+ (optional — this repo includes a Maven Wrapper)

## Quick Start (Windows)

1. **Run the app:** Double-click `run-calculator.bat` (or run `.\mvnw.cmd clean javafx:run` in PowerShell).
2. **Build standalone `.exe`:** Double-click `build-exe.bat`. Your executable will be created at:
   `target\dist\JavaCalculator\JavaCalculator.exe`

## CI

Every push to `main` runs `.github/workflows/build-windows.yml`, which builds a downloadable Windows `.exe` zip under the **Actions** tab.
