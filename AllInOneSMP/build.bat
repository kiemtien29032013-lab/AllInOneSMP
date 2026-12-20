@echo off
chcp 65001 >nul
echo Dang build AllInOneSMP...
call mvn clean package
if %ERRORLEVEL% EQU 0 (
    echo.
    echo [THANH CONG] File jar nam tai: target\AllInOneSMP-1.0.0.jar
) else (
    echo.
    echo [LOI] Hay kiem tra da cai Java 21 (JDK) va Maven chua.
)
pause
