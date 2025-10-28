#!/bin/bash
# 等待 SQL Server 啟動
sleep 30s

# 執行初始化腳本
/opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P $SA_PASSWORD -d master -i /docker-entrypoint-initdb.d/01-init.sql
