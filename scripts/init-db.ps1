# Smart-Mall 本地空库初始化（见 SQL/README.md）
param(
    [string]$Mysql = "mysql",
    [string]$User = "root",
    [string]$Password = "root"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$Schema = Join-Path $Root "SQL\schema.sql"
$Data = Join-Path $Root "SQL\data.sql"

Write-Host "执行 schema.sql ..."
Get-Content -Raw $Schema | & $Mysql -u$User "-p$Password"
if ($LASTEXITCODE -ne 0) { throw "schema.sql 执行失败" }

Write-Host "执行 data.sql ..."
Get-Content -Raw $Data | & $Mysql -u$User "-p$Password" smart_mall
if ($LASTEXITCODE -ne 0) { throw "data.sql 执行失败" }

Write-Host "完成。启动后端后 Flyway 将执行增量迁移（若尚未执行）。"
Write-Host "验证: cd Smart-Mall-Backend\Smart-Mall; mvn test -Dtest=SmartMallApplicationTests"
