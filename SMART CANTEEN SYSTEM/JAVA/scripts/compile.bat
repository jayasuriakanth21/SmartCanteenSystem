@echo off
setlocal
cd /d "%~dp0.."

echo Compiling Smart Canteen Management System...
where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: javac was not found. Install a JDK and make sure its bin folder is on PATH.
    exit /b 1
)

if not exist "src\main\SmartCanteenApp.java" (
    echo ERROR: Cannot find src\main\SmartCanteenApp.java.
    echo Open this script from the extracted JAVA folder and check the project structure.
    exit /b 1
)

if exist "out" rmdir /s /q "out"
mkdir "out"

rem Compile from the entry point. javac discovers dependent source files from src.
rem This avoids arg-file and whitespace problems when the project path contains spaces.
javac -encoding UTF-8 -sourcepath "src" -d "out" "src\main\SmartCanteenApp.java"
if errorlevel 1 (
    echo.
    echo Compilation failed. Read the javac error above.
    exit /b 1
)

echo.
echo Compilation successful.
endlocal
