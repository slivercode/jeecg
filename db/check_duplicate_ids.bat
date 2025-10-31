@echo off
chcp 65001 >nul
echo ========================================
echo 检查JeecgBoot数据库中的重复ID
echo ========================================
echo.

set /p MYSQL_USER="请输入MySQL用户名 (默认: root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

set /p MYSQL_DB="请输入数据库名 (默认: jeecgboot): "
if "%MYSQL_DB%"=="" set MYSQL_DB=jeecgboot

echo.
echo 正在连接数据库 %MYSQL_DB%...
echo.

mysql -u %MYSQL_USER% -p %MYSQL_DB% < check_duplicate_ids.sql

echo.
echo 检查完成！
echo.
pause




