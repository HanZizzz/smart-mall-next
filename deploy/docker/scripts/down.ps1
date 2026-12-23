#Requires -Version 5.1
param(
    [switch]$FullStack,
    [switch]$Volumes
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

$composeFile = if ($FullStack) { "docker-compose.fullstack.yml" } else { "docker-compose.yml" }
$args = @("-f", $composeFile, "down")
if ($Volumes) { $args += "-v" }

docker compose @args
Write-Host "已停止 Smart-Mall 容器$(if ($Volumes) { '（含数据卷）' } else { '' })" -ForegroundColor Yellow
