@echo off
title A2-25258541 - AssignmentTwo
cd /d "%~dp0A2-25258541"
if not exist bin mkdir bin
javac -d bin src\*.java
if errorlevel 1 (
    echo.
    echo COMPILE FAILED - the program was not started.
    echo Read the messages above to see which file did not compile.
    pause
    exit /b 1
)
java -cp bin AssignmentTwo
echo.
echo ============================================
echo  END OF OUTPUT - press any key to close
echo ============================================
pause >nul
