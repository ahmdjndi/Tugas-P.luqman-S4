@echo off
setlocal
cd /d "%~dp0"

set "CLASS_DIR=build\classes"
set "DEPS_DIR=.deps"
set "WEBSOCKET_JAR=%DEPS_DIR%\Java-WebSocket-1.5.6.jar"

if not exist "%CLASS_DIR%" mkdir "%CLASS_DIR%"

echo Membersihkan hasil compile lama...
del /q "%CLASS_DIR%\*.class" 2>nul
for /d %%D in ("%CLASS_DIR%\*") do rmdir /s /q "%%D"

echo Menyalin file frontend...
xcopy /E /I /Y "src\main\resources\*" "%CLASS_DIR%\" >nul

echo Compile Java...
javac -cp "%WEBSOCKET_JAR%" -d "%CLASS_DIR%" src\main\java\app\WebSocketApp.java

if errorlevel 1 (
    echo.
    echo Compile GAGAL. Periksa pesan error di atas.
    pause
    exit /b 1
)

echo.
echo Compile BERHASIL.
pause
