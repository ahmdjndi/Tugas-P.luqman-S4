@echo off
setlocal
cd /d "%~dp0"

set "CLASS_DIR=build\classes"
set "DEPS_DIR=.deps"
set "CLASSPATH=%CLASS_DIR%;%DEPS_DIR%\Java-WebSocket-1.5.6.jar;%DEPS_DIR%\slf4j-api-2.0.16.jar;%DEPS_DIR%\slf4j-simple-2.0.16.jar"

echo Menjalankan Java WebSocket Chat...
echo.
java -cp "%CLASSPATH%" app.WebSocketApp

echo.
echo Server berhenti.
pause
