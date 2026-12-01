@echo off
chcp 65001 >nul
title 学习资源分享平台 - 启动器
setlocal

set "APP_DIR=%~dp0"
set "JAVA_HOME=C:\Users\86191\.jdks\ms-21.0.10"
set "JAR=%APP_DIR%target\learning-resource-platform-1.0.0.jar"

echo ========================================
echo   EduShare 学习资源分享平台 - 启动器
echo ========================================
echo.

if not exist "%JAR%" (
    echo [错误] 没有找到 jar 包：
    echo        %JAR%
    echo 请先执行打包命令：mvn package
    pause
    exit /b 1
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [错误] 没有找到 JDK 21：%JAVA_HOME%
    echo 请检查 JDK 路径后修改本脚本中的 JAVA_HOME。
    pause
    exit /b 1
)

rem ---------- 检查 MySQL 3307 ----------
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [提示] MySQL(3307) 未启动，正在尝试启动 XAMPP MySQL...
    start "" "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
    timeout /t 8 /nobreak >nul
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
    if errorlevel 1 (
        echo [错误] MySQL 启动失败，请打开 XAMPP 控制面板点击 MySQL 的 Start。
        pause
        exit /b 1
    )
)
echo [OK] MySQL 已运行（3307）

rem ---------- 检查 8080 ----------
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if not errorlevel 1 (
    echo [提示] 服务已经在运行，直接打开登录页面。
    start "" "http://localhost:8080/"
    pause
    exit /b 0
)

rem ---------- 启动 Spring Boot ----------
echo [启动] 正在启动后端服务，请稍候...
start "EduShare 后端服务（关闭此窗口即停止）" "%JAVA_HOME%\bin\java.exe" -Dfile.encoding=UTF-8 -jar "%JAR%"

echo [等待] 正在等待服务就绪...
timeout /t 15 /nobreak >nul
start "" "http://localhost:8080/"

echo.
echo 系统入口：http://localhost:8080/（Vue 单页应用）
echo 接口自测：http://localhost:8080/test.html
echo 管理员账号：admin / admin123
echo 学习者账号：linshen / 12345678
echo.
echo 关闭“EduShare 后端服务”窗口即可停止服务。
pause
