# 导入 Smart-Mall 演示测试数据（需先执行 schema.sql + data.sql）
param(
    [string]$Mysql = "mysql",
    [string]$User = "root",
    [string]$Password = "root"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$TestData = Join-Path $Root "SQL\test_data.sql"

if (-not (Test-Path $TestData)) {
    throw "未找到 $TestData"
}

Write-Host "执行 test_data.sql ..."
$SqlPath = ($TestData -replace '\\', '/')
& $Mysql -u$User "-p$Password" --default-character-set=utf8mb4 smart_mall -e "source $SqlPath"
if ($LASTEXITCODE -ne 0) { throw "test_data.sql 执行失败" }

Write-Host "完成。测试账号: demo / testmerchant / testadmin，密码均为 123456"
