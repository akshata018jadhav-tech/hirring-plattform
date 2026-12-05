@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -cp "frontend\backend\lib\*" -d out frontend\backend\src\*.java frontend\backend\src\servlets\*.java
java -cp "out;frontend\backend\lib\*" TestConnection
pause
