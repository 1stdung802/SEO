# SEO Analyzer - experiment runner for Chapter 3
# Usage (from the project folder, with the app running on port 8080):
#   powershell -ExecutionPolicy Bypass -File experiment\run-experiment.ps1
# Output: experiment\results\summary.csv and one JSON file per run.
# The PageSpeed key is read from secret.properties and is never written to any output file.

$ErrorActionPreference = 'Stop'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$root = Split-Path -Parent $here
$app = 'http://localhost:8080'
$outDir = Join-Path $here 'results'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

# --- Read PageSpeed key (for the Lighthouse SEO reference score) ---
$secret = Join-Path $root 'src\main\resources\secret.properties'
$psiKey = $null
if (Test-Path $secret) {
    $line = Get-Content $secret | Where-Object { $_ -match '^\s*pagespeed\.api\.key\s*=' } | Select-Object -First 1
    if ($line) { $psiKey = ($line -split '=', 2)[1].Trim() }
}
if (-not $psiKey) { Write-Host 'WARNING: pagespeed.api.key not found - Lighthouse SEO score will be skipped.' -ForegroundColor Yellow }

# --- Read the app account for the REST API (HTTP Basic). Never printed or written to output files. ---
function Get-Secret([string]$name) {
    if (-not (Test-Path $secret)) { return $null }
    $l = Get-Content $secret | Where-Object { $_ -match ('^\s*' + [regex]::Escape($name) + '\s*=') } | Select-Object -First 1
    if ($l) { return ($l -split '=', 2)[1].Trim() }
    return $null
}
$appUser = Get-Secret 'experiment.username'
$appPass = Get-Secret 'experiment.password'
if (-not $appUser -or -not $appPass) {
    Write-Host 'ERROR: add experiment.username and experiment.password to secret.properties (an account registered in the app).' -ForegroundColor Red
    exit 1
}
$basic = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("${appUser}:${appPass}"))
$authHeader = @{ Authorization = "Basic $basic" }

# --- Check the app is running ---
try { Invoke-WebRequest -Uri "$app/login" -UseBasicParsing -TimeoutSec 10 | Out-Null }
catch { Write-Host 'ERROR: app is not running at http://localhost:8080. Start it first (.\mvnw.cmd spring-boot:run).' -ForegroundColor Red; exit 1 }

function Get-LighthouseSeo([string]$url) {
    if (-not $psiKey) { return '' }
    $q = 'https://www.googleapis.com/pagespeedonline/v5/runPagespeed?category=SEO&strategy=MOBILE&url=' +
         [uri]::EscapeDataString($url) + '&key=' + $psiKey
    try {
        $r = Invoke-RestMethod -Uri $q -TimeoutSec 120
        $s = $r.lighthouseResult.categories.seo.score
        if ($null -eq $s) { return '' }
        return [math]::Round([double]$s * 100)
    } catch { return '' }
}

$codes = 'TITLE','META_DESC','H1','HEADING_HIERARCHY','IMAGE_ALT','CANONICAL','INTERNAL_LINKS','CORE_WEB_VITALS'
$rows = @()
$list = Import-Csv (Join-Path $here 'urls.csv')
$i = 0
foreach ($item in $list) {
    $i++
    $lh = Get-LighthouseSeo $item.url
    for ($run = 1; $run -le [int]$item.runs; $run++) {
        Write-Host ("[{0}/{1}] {2}  run {3}" -f $i, $list.Count, $item.url, $run)
        $row = [ordered]@{ group = $item.group; url = $item.url; run = $run; status = 'ok'; seconds = '';
                           totalScore = ''; lighthouseSeo = $lh; cwvSource = ''; lcpMs = ''; inpMs = ''; cls = '';
                           title = ''; titleLen = ''; metaLen = ''; h1Count = ''; h2 = ''; h3 = '';
                           images = ''; imagesMissingAlt = ''; internalLinks = ''; error = '' }
        foreach ($c in $codes) { $row["s_$c"] = ''; $row["w_$c"] = '' }
        $sw = [Diagnostics.Stopwatch]::StartNew()
        try {
            $resp = Invoke-WebRequest -Uri ("$app/api/analyze?url=" + [uri]::EscapeDataString($item.url)) -Headers $authHeader -UseBasicParsing -TimeoutSec 240
            $sw.Stop()
            $json = [Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
            $slug = ($item.url -replace '^https?://', '' -replace '[^A-Za-z0-9]+', '_').Trim('_')
            if ($slug.Length -gt 60) { $slug = $slug.Substring(0, 60) }
            [IO.File]::WriteAllText((Join-Path $outDir "$slug-run$run.json"), $json, (New-Object Text.UTF8Encoding $false))
            $d = $json | ConvertFrom-Json
            $p = $d.pageData
            $row.totalScore = $d.totalScore
            $row.title = $d.title
            if ($p.title) { $row.titleLen = $p.title.Trim().Length }
            if ($p.metaDescription) { $row.metaLen = $p.metaDescription.Trim().Length } else { $row.metaLen = 0 }
            $row.h1Count = @($p.h1List).Count; $row.h2 = $p.h2Count; $row.h3 = $p.h3Count
            $row.images = $p.totalImages; $row.imagesMissingAlt = $p.imagesMissingAlt; $row.internalLinks = $p.internalLinks
            $v = $p.coreWebVitals
            if ($v -and $v.available) { $row.cwvSource = $v.source; $row.lcpMs = $v.lcpMs; $row.inpMs = $v.inpMs; $row.cls = $v.cls }
            elseif ($v) { $row.cwvSource = 'NONE' }
            foreach ($r in $d.results) { $row["s_$($r.code)"] = $r.score; $row["w_$($r.code)"] = $r.weight }
        } catch {
            $sw.Stop(); $row.status = 'error'
            $row.error = ($_.Exception.Message -replace '[\r\n]+', ' ')
            Write-Host "   -> error: $($row.error)" -ForegroundColor Yellow
        }
        $row.seconds = [math]::Round($sw.Elapsed.TotalSeconds, 1)
        $rows += [pscustomobject]$row
        $rows | Export-Csv (Join-Path $outDir 'summary.csv') -NoTypeInformation -Encoding UTF8
        Start-Sleep -Seconds 5
    }
}
Write-Host "Done. Results: $outDir\summary.csv" -ForegroundColor Green
