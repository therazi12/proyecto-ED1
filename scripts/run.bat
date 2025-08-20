@echo off
echo Ejecutando Sistema de Gestion de Vuelos...

REM Configurar variables
set JAVAFX_LIB=lib
set MAIN_CLASS=ui.MainApp
set OUT_DIR=target\classes

REM Verificar que existen las clases compiladas
if not exist %OUT_DIR% (
    echo Error: Aplicacion no compilada. Ejecute compile.bat primero.
    pause
    exit /b 1
)

REM Ejecutar la aplicacion
java --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml -cp "%JAVAFX_LIB%\*;%OUT_DIR%" %MAIN_CLASS%

if %errorlevel% neq 0 (
    echo Error ejecutando la aplicacion!
    pause
    exit /b 1
)

pause
javac -d target\classes -cp "target\classes" src\main\java\ui\*.java src\main\java\ui\controller\*.java src\main\java\ui\services\*.java src\main\java\ui\components\*.java
if errorlevel 1 (
    echo ERROR: Fallo la compilacion de las clases de UI
    echo.
    echo NOTA: Para ejecutar esta aplicacion necesita JavaFX.
    echo Descargue JavaFX SDK desde: https://openjfx.io/
    echo Y use el siguiente comando:
    echo.
    echo javac -d target\classes -cp "ruta\a\javafx\lib\*;target\classes" src\main\java\ui\**\*.java
    echo java --module-path "ruta\a\javafx\lib" --add-modules javafx.controls,javafx.fxml -cp target\classes ui.MainApp
    echo.
    pause
    exit /b 1
)

REM Copiar recursos
if exist "src\main\resources" (
    xcopy /E /I /Q src\main\resources target\classes >nul 2>&1
)

echo Compilacion exitosa!
echo.

REM Intentar ejecutar (esto fallara si JavaFX no esta instalado)
echo Intentando ejecutar la aplicacion...
echo Si ve un error de JavaFX, consulte el README.md para instrucciones de instalacion.
echo.

java -cp target\classes ui.MainApp

if errorlevel 1 (
    echo.
    echo La aplicacion no pudo ejecutarse. Esto es normal si JavaFX no esta configurado.
    echo.
    echo Para ejecutar la aplicacion:
    echo 1. Descargue JavaFX SDK desde https://openjfx.io/
    echo 2. Use este comando:
    echo    java --module-path "ruta\a\javafx\lib" --add-modules javafx.controls,javafx.fxml -cp target\classes ui.MainApp
    echo.
    echo O use Maven: mvn javafx:run
    echo O abra el proyecto en NetBeans/IntelliJ
    echo.
)

pause
