#Requires -Version 5.1
# 向 Docker MySQL 导入 test_data.sql（需 compose 已启动 mysql）
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$SqlFile = Join-Path $Root "SQL\test_data.sql"
$EnvFile = Join-Path (Split-Path -Parent $PSScriptRoot) ".env"

$password = "root"
if (Test-Path $EnvFile) {
    Get-Content $EnvFile | ForEach-Object {
        if ($_ -match '^\s*MYSQL_ROOT_PASSWORD=(.+)$') { $password = $Matches[1].Trim() }
    }
}

if (-not (Test-Path $SqlFile)) {
    Write-Error "找不到 $SqlFile"
}

Write-Host "导入演示数据到 smart-mall-mysql ..." -ForegroundColor Cyan
Get-Content $SqlFile -Raw | docker exec -i smart-mall-mysql mysql -uroot "-p$password" smart_mall
Write-Host "完成。" -ForegroundColor Green
