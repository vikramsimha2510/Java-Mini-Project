@echo off
REM Improved runner - compiles and runs, keeps window open and shows errors

SETLOCAL
echo ----- Restaurant Reservation System (Swing) -----
echo Checking for javac...
javac -version >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo ERROR: 'javac' not found in PATH. Please install JDK and ensure javac is in PATH.
    echo Download: https://adoptium.net/temurin/releases/
    pause
    exit /b 1
)

echo Compiling Java sources...
if not exist out mkdir out
javac -d out src\app\*.java 2>compile_errors.txt
IF %ERRORLEVEL% NEQ 0 (
    echo Compilation failed. See compile_errors.txt for details.
    type compile_errors.txt
    echo.
    pause
    exit /b 1
)
del compile_errors.txt 2>nul

echo Running application...
echo (If the GUI does not appear, check the console output below)
java -cp out app.ReservationSystem
echo.
echo Application has exited.
pause
ENDLOCAL
