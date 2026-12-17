# TenderNova end-to-end smoke test.
# Requires the app on http://localhost:8080/tendernova and the seeded demo data.
param(
    [string]$Base = "http://localhost:8080/tendernova"
)

$ErrorActionPreference = "Stop"
$tmp = Join-Path $env:TEMP ("tendernova-smoke-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Force $tmp | Out-Null
$script:pass = 0
$script:fail = 0

function Http([string[]]$curlArgs) {
    $out = & curl.exe -s @curlArgs
    return ($out -join "`n")
}

function Get-Csrf([string]$html) {
    $m = [regex]::Match($html, 'name="_csrf" value="([^"]+)"')
    if (-not $m.Success) { throw "CSRF token not found in page" }
    return $m.Groups[1].Value
}

function Check([string]$name, [string]$html, [string]$needle) {
    if ($html -match [regex]::Escape($needle)) {
        Write-Host ("  PASS  " + $name) -ForegroundColor Green
        $script:pass++
    } else {
        Write-Host ("  FAIL  " + $name + " (missing: " + $needle + ")") -ForegroundColor Red
        $script:fail++
    }
}

function CheckStatus([string]$name, [string]$url, [string]$jar, [string]$needle) {
    $html = Http @("-b", $jar, $url)
    Check $name $html $needle
}

function Login([string]$email, [string]$password, [string]$jar) {
    $html = Http @("-c", $jar, "$Base/auth/login")
    $csrf = Get-Csrf $html
    $response = Http @("-b", $jar, "-c", $jar,
        "-d", "email=$email&password=$password&_csrf=$csrf",
        "-w", "`nSTATUS:%{http_code}", "$Base/auth/login")
    if ($response -match "STATUS:302") {
        Write-Host ("  PASS  login " + $email) -ForegroundColor Green
        $script:pass++
    } else {
        Write-Host ("  FAIL  login " + $email + "`n" + $response) -ForegroundColor Red
        $script:fail++
    }
    return $csrf
}

Write-Host "`n== Public pages ==" -ForegroundColor Cyan
$loginHtml = Http @("$Base/auth/login")
Check "login page renders" $loginHtml "Sign in"
Check "login page has demo accounts" $loginHtml "admin@tendernova.test"
$registerHtml = Http @("$Base/auth/register")
Check "registration page renders" $registerHtml "Supplier registration"

Write-Host "`n== Supplier ==" -ForegroundColor Cyan
$supplierJar = Join-Path $tmp "supplier.txt"
$supplierCsrf = Login "acme@supplier.test" "Supplier@123" $supplierJar
CheckStatus "supplier dashboard" "$Base/supplier/" $supplierJar "Supplier dashboard"
CheckStatus "browse tenders" "$Base/supplier/tenders" $supplierJar "Open tenders"
CheckStatus "tender detail" "$Base/supplier/tender?id=4" $supplierJar "Bridge Retrofit"
CheckStatus "bid history" "$Base/supplier/bids" $supplierJar "Bid history"
CheckStatus "empanelment" "$Base/supplier/empanelment" $supplierJar "Empanelment"
CheckStatus "award result" "$Base/supplier/awards" $supplierJar "Award result"
CheckStatus "notifications" "$Base/supplier/notifications" $supplierJar "Notifications"

$proof = Join-Path $tmp "smoke-proposal.txt"
"Smoke-test technical and financial proposal for the Ward 7 bridge retrofit." | Set-Content -Path $proof -Encoding utf8
$submit = Http @("-b", $supplierJar, "-c", $supplierJar,
    "-F", "_csrf=$supplierCsrf", "-F", "tenderId=4", "-F", "amount=27000000",
    "-F", "documents=@$proof;type=text/plain",
    "-w", "`nSTATUS:%{http_code}", "$Base/supplier/bid")
if ($submit -match "STATUS:302") { Write-Host "  PASS  sealed bid submitted" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  sealed bid submitted`n" + $submit) -ForegroundColor Red; $script:fail++ }
CheckStatus "new bid appears in history" "$Base/supplier/bids" $supplierJar "27000000"

$tenderPage = Http @("-b", $supplierJar, "$Base/supplier/tender?id=4")
$bidIdMatch = [regex]::Match($tenderPage, 'bid/edit\?bidId=(\d+)')
if ($bidIdMatch.Success) {
    $bidId = $bidIdMatch.Groups[1].Value
    $edit = Http @("-b", $supplierJar, "-c", $supplierJar,
        "-F", "_csrf=$supplierCsrf", "-F", "bidId=$bidId", "-F", "amount=27500000",
        "-w", "`nSTATUS:%{http_code}", "$Base/supplier/bid/edit")
    if ($edit -match "STATUS:302") { Write-Host "  PASS  bid revised" -ForegroundColor Green; $script:pass++ }
    else { Write-Host ("  FAIL  bid revised`n" + $edit) -ForegroundColor Red; $script:fail++ }
    $withdraw = Http @("-b", $supplierJar, "-c", $supplierJar,
        "-d", "_csrf=$supplierCsrf&bidId=$bidId&reason=Smoke+test",
        "-w", "`nSTATUS:%{http_code}", "$Base/supplier/bid/withdraw")
    if ($withdraw -match "STATUS:302") { Write-Host "  PASS  bid withdrawn" -ForegroundColor Green; $script:pass++ }
    else { Write-Host ("  FAIL  bid withdrawn`n" + $withdraw) -ForegroundColor Red; $script:fail++ }
} else {
    Write-Host "  FAIL  could not locate the bid edit link" -ForegroundColor Red
    $script:fail++
}
CheckStatus "tender document download" "$Base/supplier/documents/download?id=5" $supplierJar "Structural assessment"

Write-Host "`n== Evaluator ==" -ForegroundColor Cyan
$evalJar = Join-Path $tmp "evaluator.txt"
$evalCsrf = Login "evaluator1@tendernova.test" "Eval@123" $evalJar
CheckStatus "evaluation queue" "$Base/evaluator/" $evalJar "Evaluation queue"
CheckStatus "bid board" "$Base/evaluator/tender?id=5" $evalJar "Bid board"
$scorePage = Http @("-b", $evalJar, "$Base/evaluator/score?bidId=2")
Check "score form renders" $scorePage "Save scores"
$criteria = [regex]::Matches($scorePage, 'name="score_(\d+)"') | ForEach-Object { $_.Groups[1].Value } | Select-Object -Unique
$form = "_csrf=$evalCsrf&bidId=2"
foreach ($c in $criteria) { $form += "&score_$c=87&comment_$c=Smoke+test" }
$scored = Http @("-b", $evalJar, "-c", $evalJar, "-d", $form,
    "-w", "`nSTATUS:%{http_code}", "$Base/evaluator/score")
if ($scored -match "STATUS:302") { Write-Host "  PASS  scores saved" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  scores saved`n" + $scored) -ForegroundColor Red; $script:fail++ }
$compare = Http @("-b", $evalJar, "$Base/evaluator/compare?tenderId=5")
Check "comparison report" $compare "Comparison report"
Check "comparison shows a score" $compare "87.00"

Write-Host "`n== Administrator ==" -ForegroundColor Cyan
$adminJar = Join-Path $tmp "admin.txt"
$adminCsrf = Login "admin@tendernova.test" "Admin@123" $adminJar
CheckStatus "admin dashboard" "$Base/admin/" $adminJar "Administrator dashboard"
CheckStatus "supplier register" "$Base/admin/suppliers" $adminJar "Registered suppliers"
CheckStatus "empanelment review" "$Base/admin/empanelment" $adminJar "Empanelment applications"
CheckStatus "tender register" "$Base/admin/tenders" $adminJar "Tender register"
CheckStatus "tender detail" "$Base/admin/tenders/view?id=5" $adminJar "Bids"
CheckStatus "awards" "$Base/admin/awards" $adminJar "Awards issued"
CheckStatus "notices" "$Base/admin/notices" $adminJar "Portal notices"
CheckStatus "audit trail" "$Base/admin/audit" $adminJar "Audit trail"
CheckStatus "deadline jobs" "$Base/admin/jobs" $adminJar "Scheduled deadline jobs"

$award = Http @("-b", $adminJar, "-c", $adminJar,
    "-d", "_csrf=$adminCsrf&tenderId=5&bidId=2&rationale=Smoke+test+award",
    "-w", "`nSTATUS:%{http_code}", "$Base/admin/award")
if ($award -match "STATUS:302") { Write-Host "  PASS  tender awarded" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  tender awarded`n" + $award) -ForegroundColor Red; $script:fail++ }
$awardedPage = Http @("-b", $adminJar, "$Base/admin/tenders/view?id=5")
Check "tender shows the award" $awardedPage "Smoke test award"

Write-Host "`n== Scheduler ==" -ForegroundColor Cyan
$schedJar = Join-Path $tmp "scheduler.txt"
$schedCsrf = Login "scheduler@tendernova.test" "Sched@123" $schedJar
CheckStatus "scheduler dashboard" "$Base/scheduler/" $schedJar "Deadline service"
$run = Http @("-b", $schedJar, "-c", $schedJar, "-d", "_csrf=$schedCsrf",
    "-w", "`nSTATUS:%{http_code}", "$Base/scheduler/run")
if ($run -match "STATUS:302") { Write-Host "  PASS  scheduler sweep runs" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  scheduler sweep runs`n" + $run) -ForegroundColor Red; $script:fail++ }

Write-Host "`n== Security ==" -ForegroundColor Cyan
$noCsrf = Http @("-b", $supplierJar, "-d", "tenderId=4&amount=1",
    "-w", "`nSTATUS:%{http_code}", "$Base/supplier/bid")
if ($noCsrf -match "STATUS:403") { Write-Host "  PASS  POST without CSRF rejected" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  POST without CSRF rejected`n" + $noCsrf) -ForegroundColor Red; $script:fail++ }
$anonymous = Http @("-w", "`nSTATUS:%{http_code}", "$Base/admin/")
if ($anonymous -match "STATUS:302") { Write-Host "  PASS  anonymous admin access redirected" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  anonymous admin access redirected`n" + $anonymous) -ForegroundColor Red; $script:fail++ }
$crossRole = Http @("-b", $supplierJar, "-w", "`nSTATUS:%{http_code}", "$Base/admin/")
if ($crossRole -match "STATUS:302") { Write-Host "  PASS  supplier blocked from admin area" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  supplier blocked from admin area`n" + $crossRole) -ForegroundColor Red; $script:fail++ }

Write-Host "`n== Registration ==" -ForegroundColor Cyan
$newJar = Join-Path $tmp "new.txt"
$newEmail = "smoke.$([guid]::NewGuid().ToString("N").Substring(0,8))@supplier.test"
$regHtml = Http @("-c", $newJar, "$Base/auth/register")
$regCsrf = Get-Csrf $regHtml
$reg = Http @("-b", $newJar, "-c", $newJar,
    "-d", "fullName=Smoke+Tester&company=Smoke+Ltd&email=$newEmail&password=Smoke%40123&categories=Construction&phone=1&address=Test&_csrf=$regCsrf",
    "-w", "`nSTATUS:%{http_code}", "$Base/auth/register")
if ($reg -match "STATUS:302") { Write-Host "  PASS  supplier registration" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  supplier registration`n" + $reg) -ForegroundColor Red; $script:fail++ }

Write-Host "`n== Account (profile and password) ==" -ForegroundColor Cyan
$acctJar = Join-Path $tmp "account.txt"
$acctCsrf = Login $newEmail "Smoke@123" $acctJar
CheckStatus "account page renders" "$Base/account" $acctJar "Change password"
CheckStatus "supplier sees company field" "$Base/account" $acctJar "Smoke Ltd"
Http @("-b", $acctJar, "-c", $acctJar, "-d",
    "_csrf=$acctCsrf&fullName=Smoke+Renamed&company=%3Cb%3EBold+Ltd%3C%2Fb%3E&categories=Construction&phone=2&address=New",
    "$Base/account/profile") | Out-Null
$acct = Http @("-b", $acctJar, "$Base/account")
Check "profile update persisted" $acct "Smoke Renamed"
Check "profile output is HTML-escaped" $acct "&lt;b&gt;Bold Ltd&lt;/b&gt;"
Http @("-b", $acctJar, "-c", $acctJar, "-d",
    "_csrf=$acctCsrf&currentPassword=wrong&newPassword=Smoke%40456&confirmPassword=Smoke%40456",
    "$Base/account/password") | Out-Null
CheckStatus "wrong current password rejected" "$Base/account" $acctJar "Current password is incorrect"
Http @("-b", $acctJar, "-c", $acctJar, "-d",
    "_csrf=$acctCsrf&currentPassword=Smoke%40123&newPassword=Smoke%40456&confirmPassword=Smoke%40456",
    "$Base/account/password") | Out-Null
CheckStatus "password change confirmed" "$Base/account" $acctJar "Password changed"
$acctJar2 = Join-Path $tmp "account2.txt"
Login $newEmail "Smoke@456" $acctJar2 | Out-Null
$anonAccount = Http @("-w", "`nSTATUS:%{http_code}", "$Base/account")
if ($anonAccount -match "STATUS:302") { Write-Host "  PASS  anonymous account access redirected" -ForegroundColor Green; $script:pass++ }
else { Write-Host ("  FAIL  anonymous account access redirected`n" + $anonAccount) -ForegroundColor Red; $script:fail++ }

Write-Host "`n== Evaluator empanelment view ==" -ForegroundColor Cyan
CheckStatus "evaluator sees empanelment register" "$Base/evaluator/empanelment" $evalJar "Empanelment register"
CheckStatus "evaluator sees pending supplier" "$Base/evaluator/empanelment?status=PENDING" $evalJar "Smoke"
$evalEmp = Http @("-b", $evalJar, "$Base/evaluator/empanelment")
if ($evalEmp -notmatch "empanelment/review") { Write-Host "  PASS  evaluator view is read-only" -ForegroundColor Green; $script:pass++ }
else { Write-Host "  FAIL  evaluator view is read-only" -ForegroundColor Red; $script:fail++ }
CheckStatus "admin account page" "$Base/account" $adminJar "Change password"

Write-Host "`n----------------------------------------"
Write-Host ("PASS " + $script:pass + "   FAIL " + $script:fail) -ForegroundColor $(if ($script:fail -eq 0) { "Green" } else { "Red" })
Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
if ($script:fail -gt 0) { exit 1 }
