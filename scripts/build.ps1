# Builds the TenderNova WAR and runs the unit tests.
# Usage: powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1
param(
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

$mvn = Get-Command mvn -ErrorAction SilentlyContinue
$mvnPath = if ($mvn) { $mvn.Source } else { $null }
if (-not $mvnPath) {
    $candidate = Join-Path $root "tools\apache-maven-3.9.9\bin\mvn.cmd"
    if (Test-Path $candidate) { $mvnPath = $candidate }
}
if (-not $mvnPath) { throw "Maven not found. Install Maven or place it in tools\apache-maven-3.9.9." }

if (-not $env:JAVA_HOME) {
    Write-Warning "JAVA_HOME is not set; Maven will use the JDK on PATH."
}

$mvnArgs = @("-f", (Join-Path $root "tendernova\pom.xml"), "clean", "package")
if ($SkipTests) { $mvnArgs += "-DskipTests" }

& $mvnPath @mvnArgs
if ($LASTEXITCODE -ne 0) { throw "Build failed with exit code $LASTEXITCODE" }

$war = Join-Path $root "tendernova\target\tendernova.war"
Write-Host "Built $war" -ForegroundColor Green
