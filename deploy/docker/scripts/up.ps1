#Requires -Version 5.1
<#
.SYNOPSIS
  启动 Docker 中间件（端口映射），前后端请在本地运行。
.EXAMPLE
  .\scripts\up.ps1                  # MySQL + Redis → localhost
  .\scripts\up.ps1 -Profile ai        # 再加 Ollama → localhost:11434
  .\scripts\up.ps1 -FullStack         # 可选：前后端也容器化（演示/CI）
#>
param(
    [switch]$FullStack,
    [switch]$Build,
    [string]$Profile = ""
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
    Write-Host "已生成 .env（来自 .env.example）" -ForegroundColor Yellow
}

# 读取 .env 中的端口用于提示
$mysqlPort = "3306"
$redisPort = "6379"
if (Test-Path ".env") {
    Get-Content ".env" | ForEach-Object {
        if ($_ -match '^\s*MYSQL_PORT=(.+)$') { $mysqlPort = $Matches[1].Trim() }
        if ($_ -match '^\s*REDIS_PORT=(.+)$') { $redisPort = $Matches[1].Trim() }
    }
}

$composeFile = if ($FullStack) { "docker-compose.fullstack.yml" } else { "docker-compose.yml" }
$composeArgs = @("-f", $composeFile)
if ($Profile) {
    $composeArgs += "--profile", $Profile
}
$composeArgs += "up", "-d"
if ($FullStack -or $Build) {
    $composeArgs += "--build"
}

Write-Host "docker compose $($composeArgs -join ' ')" -ForegroundColor Cyan
docker compose @composeArgs
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host ""
if ($FullStack) {
    Write-Host "全栈容器已启动（演示模式）：" -ForegroundColor Green
    Write-Host "  前端  http://localhost" -ForegroundColor Green
    Write-Host "  后端  http://localhost:8080" -ForegroundColor Green
} else {
    Write-Host "中间件已启动（端口映射到本机）：" -ForegroundColor Green
    Write-Host "  MySQL  127.0.0.1:$mysqlPort  用户 root，密码见 .env" -ForegroundColor Green
    Write-Host "  Redis  127.0.0.1:$redisPort" -ForegroundColor Green
    if ($Profile -eq "ai") {
        Write-Host "  Ollama 127.0.0.1:11434" -ForegroundColor Green
    }
    Write-Host ""
    Write-Host "请在本地启动应用（不要打进容器）：" -ForegroundColor Yellow
    Write-Host "  .\scripts\run-local.ps1           # 一键开后端+前端" -ForegroundColor Cyan
    Write-Host "  或 IDE 运行 SmartMallApplication + npm run dev" -ForegroundColor DarkGray
    Write-Host ""
    Write-Host "  后端默认连 jdbc:mysql://localhost:$mysqlPort/smart_mall" -ForegroundColor DarkGray
    Write-Host "  前端 .env.development → VITE_API_BASE_URL=http://localhost:8080" -ForegroundColor DarkGray
}
Write-Host ""
Write-Host "停止: .\scripts\down.ps1" -ForegroundColor DarkGray
