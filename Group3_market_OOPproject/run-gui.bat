@echo off
setlocal
set "ROOT=%~dp0"
set "OUT=%ROOT%out\production\market"
set "JAVA_BIN=C:\Users\pc\.jdks\openjdk-26.0.2.1\bin\java.exe"

if not exist "%JAVA_BIN%" (
    set "JAVA_BIN=java"
)

"%JAVA_BIN%" -cp "%OUT%" market.gui.MarketGuiApp
endlocal
