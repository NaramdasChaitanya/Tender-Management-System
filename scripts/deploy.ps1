# Deploys the built WAR to a local Tomcat 9 and restarts it.
# Usage: powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\deploy.ps1
# Set CATALINA_HOME (or place Tomcat in tools\tomcat) before running.
param(
    [string]$CatalinaHome = $env:CATALINA_HOME,
    [switch]$NoRestart
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

if (-not $CatalinaHome) {
    $candidate = Join-Path $root "tools\tomcat"
    if (Test-Path $candidate) { $CatalinaHome = $candidate }
}
if (-not $CatalinaHome) { throw "CATALINA_HOME is not set and tools\tomcat does not exist." }

$war = Join-Path $root "tendernova\target\tendernova.war"
if (-not (Test-Path $war)) { throw "WAR not found. Run scripts\build.ps1 first." }

$env:CATALINA_HOME = $CatalinaHome
$webapps = Join-Path $CatalinaHome "webapps"

function Test-TomcatUp {
    $c = New-Object Net.Sockets.TcpClient
    try { $c.Connect("127.0.0.1", 8080); return $true } catch { return $false } finally { $c.Close() }
}

# Batch files are run through cmd so JVM notices on stderr do not abort the script (PowerShell 5.1).
if (-not $NoRestart -and (Test-TomcatUp)) {
    cmd /c "`"$(Join-Path $CatalinaHome 'bin\shutdown.bat')`" >nul 2>&1"
    for ($i = 0; $i -lt 20 -and (Test-TomcatUp); $i++) { Start-Sleep -Seconds 1 }
}

Copy-Item $war (Join-Path $webapps "tendernova.war") -Force
Remove-Item (Join-Path $webapps "tendernova") -Recurse -Force -ErrorAction SilentlyContinue
Write-Host "Deployed tendernova.war to $webapps" -ForegroundColor Green

if (-not $NoRestart) {
    # Start-Process does not hand our stdout to Tomcat, so callers piping this script are not held open.
    Start-Process -FilePath (Join-Path $CatalinaHome "bin\startup.bat") -WorkingDirectory (Join-Path $CatalinaHome "bin") -WindowStyle Minimized
    Write-Host "Tomcat starting on http://localhost:8080/tendernova/" -ForegroundColor Green
}
