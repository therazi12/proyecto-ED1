@echo off
echo ==========================================
echo   LIMPIEZA DEL PROYECTO
echo ==========================================

echo.
echo [INFO] Limpiando archivos compilados...
if exist "target" (
    rmdir /s /q "target"
    echo [SUCCESS] Carpeta target eliminada.
) else (
    echo [INFO] No hay archivos compilados que limpiar.
)

echo.
echo [INFO] Creando estructura de directorios...
mkdir "target" 2>nul
mkdir "target\classes" 2>nul

echo [SUCCESS] Proyecto limpio y listo para compilar.
echo.
pause
