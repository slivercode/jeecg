#!/bin/bash

echo "========================================"
echo "检查JeecgBoot数据库中的重复ID"
echo "========================================"
echo ""

# 读取MySQL用户名
read -p "请输入MySQL用户名 (默认: root): " MYSQL_USER
MYSQL_USER=${MYSQL_USER:-root}

# 读取数据库名
read -p "请输入数据库名 (默认: jeecgboot): " MYSQL_DB
MYSQL_DB=${MYSQL_DB:-jeecgboot}

echo ""
echo "正在连接数据库 $MYSQL_DB..."
echo ""

# 执行检查脚本
mysql -u $MYSQL_USER -p $MYSQL_DB < check_duplicate_ids.sql

echo ""
echo "检查完成！"
echo ""




