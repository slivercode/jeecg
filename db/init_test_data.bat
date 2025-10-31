@echo off
chcp 65001 >nul
echo ========================================
echo 初始化测试数据
echo ========================================
echo.
echo 本脚本将添加：
echo 1. 3个测试项目
echo 2. 3个测试员工（张三、李四、王五）
echo 3. 1个测试部门（技术部）
echo.
echo ========================================
echo.

set /p MYSQL_USER="请输入MySQL用户名 (默认: root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

set /p MYSQL_DB="请输入数据库名 (默认: jeecgboot): "
if "%MYSQL_DB%"=="" set MYSQL_DB=jeecgboot

echo.
echo 正在初始化数据...
echo.

mysql -u %MYSQL_USER% -p %MYSQL_DB% < init_test_data.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo ✓ 数据初始化成功！
    echo ========================================
    echo.
    echo 下一步操作：
    echo 1. 刷新前端页面 (按F5)
    echo 2. 进入"项目人员管理"页面
    echo 3. 点击"新增"按钮
    echo 4. 项目下拉框应该可以看到测试项目
    echo 5. 员工下拉框应该可以看到张三、李四、王五
    echo.
) else (
    echo.
    echo ========================================
    echo ✗ 数据初始化失败！
    echo ========================================
    echo.
    echo 请检查错误信息
    echo.
)

pause

