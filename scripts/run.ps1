# One-command launcher for TenderNova.
#   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1          # start (keeps data)
#   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1 -Reset   # wipe and reseed
#   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1 -Smoke   # start, then run the smoke suite
#
# Steps: locate JDK -> start MariaDB/MySQL -> ensure database user -> load schema (first run or -Reset)
#        -> build WAR -> deploy to Tomcat -> wait until the login page answers.
param(
    [switch]$Reset,
    [switch]$SkipTests,
    [switch]$Smoke,
    [string]$MysqlBin = "C:\xampp\mysql\bin",
    [string]$DbRootUser = "root",
    [string]$DbRootPassword = ""
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$base = "http://localhost:8080/tendernova"

function Step([string]$msg) { Write-Host "==> $msg" -ForegroundColor Cyan }

function Test-Port([int]$port) {
    $c = New-Object Net.Sockets.TcpClient
    try { $c.Connect("127.0.0.1", $port); return $true } catch { return $false } finally { $c.Close() }
}

# 1. JDK -------------------------------------------------------------------------------
Step "Locating a JDK"
if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    $candidates = @()
    $candidates += Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue | ForEach-Object FullName
    $candidates += Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Directory -ErrorAction SilentlyContinue | ForEach-Object FullName
    $candidates += Get-ChildItem "C:\Program Files\JetBrains" -Directory -ErrorAction SilentlyContinue | ForEach-Object { Join-Path $_.FullName "jbr" }
    $jdk = $candidates | Where-Object { Test-Path (Join-Path $_ "bin\javac.exe") } | Select-Object -First 1
    if (-not $jdk) { throw "No JDK 17+ found. Install one and set JAVA_HOME." }
    $env:JAVA_HOME = $jdk
}
Write-Host "    JAVA_HOME = $env:JAVA_HOME"

# 2. Database server -------------------------------------------------------------------
$mysql = Join-Path $MysqlBin "mysql.exe"
if (-not (Test-Path $mysql)) { throw "mysql.exe not found in $MysqlBin. Pass -MysqlBin <dir>." }
$rootArgs = @("-u$DbRootUser")
if ($DbRootPassword) { $rootArgs += "-p$DbRootPassword" }

Step "Starting MariaDB/MySQL"
if (Test-Port 3306) {
    Write-Host "    already listening on 3306"
} else {
    $mysqld = Join-Path $MysqlBin "mysqld.exe"
    $ini = Join-Path $MysqlBin "my.ini"
    $dbArgs = @("--standalone")
    if (Test-Path $ini) { $dbArgs = @("--defaults-file=`"$ini`"") + $dbArgs }
    Start-Process -FilePath $mysqld -ArgumentList $dbArgs -WindowStyle Hidden
    for ($i = 0; $i -lt 30 -and -not (Test-Port 3306); $i++) { Start-Sleep -Seconds 1 }
    if (-not (Test-Port 3306)) { throw "Database did not start on port 3306." }
}

# 3. Schema and application user -------------------------------------------------------
$hasSchema = (& $mysql @rootArgs -N -e "select count(*) from information_schema.tables where table_schema='tendernova' and table_name='users'") -eq "1"
if ($Reset -or -not $hasSchema) {
    Step "Loading schema (all data in 'tendernova' is replaced; demo data is seeded on startup)"
    Get-Content (Join-Path $root "tendernova\db\schema.sql") -Raw | & $mysql @rootArgs
    if ($LASTEXITCODE -ne 0) { throw "Schema load failed." }
}
Step "Ensuring database user 'tendernova'"
$grant = @"
CREATE USER IF NOT EXISTS 'tendernova'@'localhost' IDENTIFIED BY 'tendernova';
CREATE USER IF NOT EXISTS 'tendernova'@'127.0.0.1' IDENTIFIED BY 'tendernova';
CREATE USER IF NOT EXISTS 'tendernova'@'::1' IDENTIFIED BY 'tendernova';
GRANT ALL PRIVILEGES ON tendernova.* TO 'tendernova'@'localhost';
GRANT ALL PRIVILEGES ON tendernova.* TO 'tendernova'@'127.0.0.1';
GRANT ALL PRIVILEGES ON tendernova.* TO 'tendernova'@'::1';
FLUSH PRIVILEGES;
"@
$grant | & $mysql @rootArgs
if ($LASTEXITCODE -ne 0) { throw "Could not create the database user." }

# 4. Build and deploy ------------------------------------------------------------------
Step "Building"
& (Join-Path $PSScriptRoot "build.ps1") -SkipTests:$SkipTests
Step "Deploying to Tomcat"
& (Join-Path $PSScriptRoot "deploy.ps1")

# 5. Wait for the app ------------------------------------------------------------------
Step "Waiting for $base/auth/login"
$ok = $false
for ($i = 0; $i -lt 90; $i++) {
    try {
        if ((Invoke-WebRequest "$base/auth/login" -UseBasicParsing -TimeoutSec 3).StatusCode -eq 200) { $ok = $true; break }
    } catch { }
    Start-Sleep -Seconds 2
}
if (-not $ok) { throw "TenderNova did not come up. Check tools\tomcat\logs." }

Write-Host ""
Write-Host "TenderNova is running at $base/" -ForegroundColor Green
Write-Host "  admin@tendernova.test      / Admin@123"
Write-Host "  evaluator1@tendernova.test / Eval@123"
Write-Host "  acme@supplier.test         / Supplier@123"
Write-Host "  scheduler@tendernova.test  / Sched@123"
Write-Host "Stop with: tools\tomcat\bin\shutdown.bat"

if ($Smoke) {
    Step "Running smoke suite"
    & (Join-Path $PSScriptRoot "smoke-test.ps1") -Base $base
}
