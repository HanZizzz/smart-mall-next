#Requires -Version 5.1
<#
.SYNOPSIS
  本地运行后端 + 前端（需先 .\scripts\up.ps1 启动 MySQL/Redis）
.EXAMPLE
  .\scripts\run-local.ps1
  .\scripts\run-local.ps1 -BackendOnly
  .\scripts\run-local.ps1 -FrontendOnly
#>
param(
    [switch]$BackendOnly,
    [switch]$FrontendOnly,
    [switch]$NoNewWindow
)

$ErrorActionPreference = "Stop"
$DockerRoot = Split-Path -Parent $PSScriptRoot
$RepoRoot = Resolve-Path (Join-Path $DockerRoot "..\..")
$BackendDir = Join-Path $RepoRoot "Smart-Mall-Backend\Smart-Mall"
$FrontendDir = Join-Path $RepoRoot "Smart-Mall-Frontend\Smart-Mall"

function Test-DockerInfra {
    $mysql = docker ps --filter "name=smart-mall-mysql" --filter "status=running" -q
    $redis = docker ps --filter "name=smart-mall-redis" --filter "status=running" -q
    if (-not $mysql -or -not $redis) {
        Write-Host "请先启动中间件: cd deploy\docker && .\scripts\up.ps1" -ForegroundColor Red
        exit 1
    }
}

function Start-ProcessInWindow {
    param([string]$Title, [string]$WorkDir, [string]$Command)
    if ($NoNewWindow) {
        Push-Location $WorkDir
        Invoke-Expression $Command
        Pop-Location
    } else {
        Start-Process powershell -ArgumentList @(
            "-NoExit", "-Command",
            "Set-Location '$WorkDir'; Write-Host '[$Title]' -ForegroundColor Cyan; $Command"
        )
    }
}

if (-not $FrontendOnly) {
    Test-DockerInfra
    if (-not (Test-Path $BackendDir)) {
        Write-Error "找不到后端目录: $BackendDir"
    }
    Write-Host "启动后端 (Spring Boot) → http://localhost:8080" -ForegroundColor Green
    Start-ProcessInWindow -Title "Smart-Mall Backend" -WorkDir $BackendDir `
        -Command "mvn spring-boot:run -DskipTests"
}

if (-not $BackendOnly) {
    if (-not (Test-Path $FrontendDir)) {
        Write-Error "找不到前端目录: $FrontendDir"
    }
    if (-not $FrontendOnly) { Start-Sleep -Seconds 2 }
    Write-Host "启动前端 (Vite) → http://localhost:5173" -ForegroundColor Green
    Start-ProcessInWindow -Title "Smart-Mall Frontend" -WorkDir $FrontendDir `
        -Command "npm run dev"
}

if (-not $NoNewWindow) {
    Write-Host ""
    Write-Host "已在独立窗口启动；关闭窗口即可停止对应进程。" -ForegroundColor Yellow
}
