@echo off
chcp 65001 >nul
title EduShare 公网访问启动器
setlocal

set "APP_DIR=%~dp0"
set "JAR=%APP_DIR%target\learning-resource-platform-1.0.0.jar"
set "LOG=%TEMP%\edushare-tunnel.log"
set "SSH_EXE="

echo ========================================
echo   EduShare 学习资源分享平台 - 公网访问
echo ========================================
echo.

if not exist "%JAR%" (
    echo [错误] 没有找到 jar 包：
    echo        %JAR%
    pause
    exit /b 1
)

rem ---------- 选择 Java ----------
set "JAVA_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE (
    where java >nul 2>nul
    if not errorlevel 1 for /f "delims=" %%i in ('where java') do if not defined JAVA_EXE set "JAVA_EXE=%%i"
)
if not defined JAVA_EXE (
    echo [错误] 未检测到 Java。请安装 JDK 21，并配置 JAVA_HOME 或 PATH。
    pause
    exit /b 1
)
echo [OK] Java：%JAVA_EXE%

rem ---------- 选择 SSH ----------
where ssh >nul 2>nul
if not errorlevel 1 for /f "delims=" %%i in ('where ssh') do if not defined SSH_EXE set "SSH_EXE=%%i"
if not defined SSH_EXE (
    echo [错误] 未检测到 Windows OpenSSH 客户端（ssh）。
    echo        请在“设置 - 应用 - 可选功能”中安装 OpenSSH 客户端。
    pause
    exit /b 1
)
echo [OK] SSH：%SSH_EXE%

rem ---------- 检查 MySQL 3307 ----------
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [提示] 未检测到 MySQL(3307)，正在尝试启动 XAMPP MySQL...
    if exist "C:\xampp\mysql\bin\mysqld.exe" (
        start "" "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
        timeout /t 8 /nobreak >nul
    )
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
    if errorlevel 1 (
        echo [错误] MySQL(3307) 未启动，请先启动 MySQL 后重试。
        pause
        exit /b 1
    )
)
echo [OK] MySQL 已运行（3307）

rem ---------- 检查并启动后端 8080 ----------
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [启动] 正在启动后端服务...
    start "EduShare 后端服务（关闭此窗口即停止）" "%JAVA_EXE%" -Dfile.encoding=UTF-8 -jar "%JAR%"
    call :wait_backend
    if errorlevel 1 (
        echo [错误] 后端启动超时，请查看“EduShare 后端服务”窗口。
        pause
        exit /b 1
    )
)
echo [OK] 后端已运行（8080）
goto :tunnel

:wait_backend
set /a W=0
:wb_loop
timeout /t 2 /nobreak >nul
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if not errorlevel 1 exit /b 0
set /a W+=2
if %W% lss 40 goto wb_loop
exit /b 1

:tunnel

rem ---------- 启动公网隧道 ----------
if exist "%LOG%" del /f /q "%LOG%" >nul 2>nul
echo [启动] 正在建立公网隧道（serveo.net）...
start "EduShare 公网隧道（关闭即断开）" cmd /c "%SSH_EXE% -T -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -o ExitOnForwardFailure=yes -R 80:localhost:8080 serveo.net > %LOG% 2>&1"

echo [等待] 正在获取公网地址...
set "PUBLIC_URL="
for /l %%i in (1,1,15) do (
    timeout /t 2 /nobreak >nul
    for /f "delims=" %%u in ('powershell -NoProfile -Command "$m=@(Select-String -Path '%LOG%' -Pattern 'https://[a-z0-9-]+\.serveousercontent\.com' -ErrorAction SilentlyContinue)[0]; if ($m) { $m.Matches[0].Value }"') do set "PUBLIC_URL=%%u"
    if defined PUBLIC_URL goto goturl
)
:goturl
echo.
if defined PUBLIC_URL (
    echo ========================================
    echo   公网地址：%PUBLIC_URL%
    echo ========================================
    echo %PUBLIC_URL% | clip
    echo 已复制到剪贴板，直接发给别人即可在任何网络访问。
) else (
    echo 暂时没有取到地址，请查看“EduShare 公网隧道”窗口里的 https:// 链接。
)

start "" "http://localhost:8080/"

echo.
echo 注意：
echo   1. 本窗口可以关闭，但“EduShare 公网隧道”窗口不能关；
echo   2. 关闭隧道窗口后，公网地址立即失效；
echo   3. 免费隧道地址会变化，重新运行本脚本会生成新地址；
echo   4. 别人首次打开若出现 serveo 提示页，点 Continue 即可进入系统。
echo.
pause
