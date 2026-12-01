@echo off
chcp 65001 >nul
title SQLPub 导入向导 - EduShare

echo ========================================
echo   SQLPub 导入向导（Web SQL）
echo ========================================
echo.
echo 接下来会自动打开：
echo   1. SQLPub 实例详情页（点“连接数据库”进入 Web SQL）
echo   2. 记事本：01_schema.sql（建表）
echo   3. 记事本：02_seed.sql（种子数据）
echo.
echo 在 Web SQL 里按顺序操作：
echo   第一步：复制 01_schema.sql 全部内容，粘贴，执行
echo   第二步：复制 02_seed.sql 全部内容，粘贴，执行
echo   第三步：执行下面的验证 SQL：
echo.
echo   SELECT (SELECT COUNT(*) FROM users) AS users,
echo          (SELECT COUNT(*) FROM categories) AS categories,
echo          (SELECT COUNT(*) FROM resources) AS resources;
echo.
echo 看到三个数字都不为 0 就说明导入成功。
echo.

start "" "https://console.sqlpub.com/dashboard/userDb/detail/45557"
start "" notepad "%~dp0sql\01_schema.sql"
start "" notepad "%~dp0sql\02_seed.sql"

echo 已打开页面和文件，按上面的步骤操作即可。
pause
