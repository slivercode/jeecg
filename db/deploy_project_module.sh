#!/bin/bash

echo "========================================"
echo "项目管理模块 - 数据库部署工具"
echo "========================================"
echo ""
echo "本工具将执行以下操作："
echo "1. 检查数据库ID是否冲突"
echo "2. 部署项目管理模块数据库"
echo ""
echo "========================================"
echo ""

# 读取MySQL用户名
read -p "请输入MySQL用户名 (默认: root): " MYSQL_USER
MYSQL_USER=${MYSQL_USER:-root}

# 读取数据库名
read -p "请输入数据库名 (默认: jeecgboot): " MYSQL_DB
MYSQL_DB=${MYSQL_DB:-jeecgboot}

echo ""
echo "========================================"
echo "步骤 1/2: 检查ID冲突"
echo "========================================"
echo ""

mysql -u $MYSQL_USER -p $MYSQL_DB < check_duplicate_ids.sql

echo ""
read -p "是否继续部署项目管理模块？(Y/N): " CONTINUE
if [ "$CONTINUE" != "Y" ] && [ "$CONTINUE" != "y" ]; then
    echo ""
    echo "部署已取消。"
    echo ""
    exit 0
fi

echo ""
echo "========================================"
echo "步骤 2/2: 部署项目管理模块"
echo "========================================"
echo ""
echo "正在执行数据库脚本..."
echo ""

mysql -u $MYSQL_USER -p $MYSQL_DB < prj_project.sql

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "✓ 部署成功！"
    echo "========================================"
    echo ""
    echo "已完成以下操作："
    echo "1. 创建 prj_project 表 (项目基本信息表)"
    echo "2. 创建 prj_project_member 表 (项目人员关系表)"
    echo "3. 创建 v_project_member_info 视图 (项目人员信息视图)"
    echo "4. 初始化数据字典 (项目状态、项目类型、项目角色)"
    echo "5. 初始化菜单权限 (项目管理一级菜单及子菜单)"
    echo ""
    echo "请继续以下步骤："
    echo "1. 启动后端服务"
    echo "2. 启动前端服务"
    echo "3. 在系统管理-权限管理中，为角色分配项目管理权限"
    echo "4. 访问项目管理菜单进行测试"
    echo ""
else
    echo ""
    echo "========================================"
    echo "✗ 部署失败！"
    echo "========================================"
    echo ""
    echo "请检查错误信息并参考 prj_project_修复说明.md"
    echo ""
fi




