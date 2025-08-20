@echo off
echo Compilando aplicacion JavaFX...

REM Configurar rutas
set JAVA_HOME=C:\Program Files\Java\jdk-21
set JAVAFX_LIB=lib
set SRC_DIR=src\main\java
set RESOURCE_DIR=src\main\resources
set OUT_DIR=target\classes

REM Crear directorio de salida
if not exist %OUT_DIR% mkdir %OUT_DIR%

REM Compilar clases Java
echo Compilando clases Java...
javac -cp "%JAVAFX_LIB%\*" -d %OUT_DIR% --module-path %JAVAFX_LIB% ^
    %SRC_DIR%\com\mycompany\proyect\*.java ^
    %SRC_DIR%\ui\*.java ^
    %SRC_DIR%\ui\controller\*.java ^
    %SRC_DIR%\ui\services\*.java ^
    %SRC_DIR%\ui\components\*.java

if %errorlevel% neq 0 (
    echo Error en compilacion!
    pause
    exit /b 1
)

REM Copiar recursos FXML y CSS
echo Copiando recursos...
if exist %RESOURCE_DIR% (
    xcopy /E /I /Y %RESOURCE_DIR%\* %OUT_DIR%\
)

echo Compilacion exitosa!
echo.
echo Para ejecutar la aplicacion use: run.bat
pause
