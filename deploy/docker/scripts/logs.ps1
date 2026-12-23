#Requires -Version 5.1
param(
    [string]$Service = "",
    [switch]$Follow,
    [switch]$FullStack
)

Set-Location (Split-Path -Parent $PSScriptRoot)
$composeFile = if ($FullStack) { "docker-compose.fullstack.yml" } else { "docker-compose.yml" }
$args = @("-f", $composeFile, "logs")
if ($Follow) { $args += "-f" }
if ($Service) { $args += $Service }

docker compose @args
