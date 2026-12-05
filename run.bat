@echo off
cd /d "%~dp0"
if not exist out mkdir out
echo Compiling...
javac -cp "frontend\backend\lib\*" -d out frontend\backend\src\*.java frontend\backend\src\servlets\*.java
if errorlevel 1 (
    echo Compile failed. Make sure JDK is installed.
    pause
    exit /b 1
)
echo Starting HireSphere server...
java -cp "out;frontend\backend\lib\*" SignupServer
pause
