# IPVIO Stream: the full device test on your TV stick. Start with START.cmd (or the line below), enter the stick's IP
# once, confirm once, leave. Everything else runs alone and the report opens at the end.
#   powershell -ExecutionPolicy Bypass -File .\run.ps1            (-Resume goes on after an abort, -Ip 192.168.1.20)
# Needs no admin rights and nothing installed: adb and Python are fetched into tools-win\ next to this script.
# Keep this file ASCII: Windows PowerShell 5.1 reads it without a byte order mark.
[CmdletBinding(PositionalBinding = $false)]
param(
  [string]$Ip = "",
  [switch]$Resume,
  [switch]$Yes,
  [switch]$CheckOnly,                       # only find or fetch the tools and show what would be started
  [Parameter(ValueFromRemainingArguments = $true)][string[]]$More = @()   # passed on to full_test.py
)
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"    # downloads are many times faster without the progress bar
try { [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12 } catch { }

$Root = $PSScriptRoot
$Windows = $env:OS -eq "Windows_NT"
$Exe = if ($Windows) { ".exe" } else { "" }
$Tools = Join-Path $Root "tools-win"
$PythonVersion = "3.12.7"
function Die($m) { Write-Host ""; Write-Host "STOPPED: $m" -ForegroundColor Red; if (-not $Yes) { Read-Host "Press Enter to close" | Out-Null }; exit 1 }

# The zip has this script at the top; in the repository it lies next to the Python files
$Script = Join-Path $Root "tools/device-test/full/full_test.py"
if (-not (Test-Path $Script)) { $Script = Join-Path $Root "full_test.py" }
if (-not (Test-Path $Script)) { Die "full_test.py not found. Unpack the whole zip first, then start again." }

function Get-Zip([string]$url, [string]$name, [string]$into) {
  New-Item -ItemType Directory -Force $into | Out-Null
  $zip = Join-Path $Tools "$name.zip"
  Write-Host "Downloading $name (once) ..."
  try { Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zip } catch { Die "download of $name failed: $($_.Exception.Message). Is this PC online?" }
  Expand-Archive -Path $zip -DestinationPath $into -Force
  Remove-Item $zip
}

function Find-Adb {
  $own = Join-Path $Tools "platform-tools/adb$Exe"
  if (Test-Path $own) { return $own }
  $found = Get-Command adb -ErrorAction SilentlyContinue
  if ($found) { return $found.Source }
  Get-Zip "https://dl.google.com/android/repository/platform-tools-latest-windows.zip" "platform-tools" $Tools
  if (-not (Test-Path $own)) { Die "adb is missing after the download" }
  return $own
}

function Test-Python([string]$path) {
  # "python" on Windows can be a shortcut to the Microsoft Store that runs nothing
  try { $v = & $path -c "import sys, ctypes, zipfile; print(sys.version_info >= (3, 8))" 2>$null; return ($v -join "") -eq "True" } catch { return $false }
}

function Find-Python {
  $own = Join-Path $Tools "python/tools/python.exe"
  if (Test-Path $own) { return $own }
  foreach ($n in "python", "python3") {
    $found = Get-Command $n -ErrorAction SilentlyContinue
    if ($found -and (Test-Python $found.Source)) { return $found.Source }
  }
  Get-Zip "https://api.nuget.org/v3-flatcontainer/python/$PythonVersion/python.$PythonVersion.nupkg" "python" (Join-Path $Tools "python")
  if (-not (Test-Python $own)) { Die "Python does not start after the download" }
  return $own
}

New-Item -ItemType Directory -Force $Tools | Out-Null
Write-Host "IPVIO Stream device test" -ForegroundColor Cyan
$Adb = Find-Adb
$Python = Find-Python

$IpFile = Join-Path $Root "stick-ip.txt"
if (-not $Ip -and (Test-Path $IpFile)) { $Ip = (Get-Content $IpFile -TotalCount 1).Trim() }
while (-not $CheckOnly -and $Ip -notmatch '^(\d{1,3}(\.\d{1,3}){3}(:\d+)?|emulator-\d+)$') {
  Write-Host ""
  Write-Host "On the stick: Settings > My Fire TV > Developer options > ADB debugging: ON"
  Write-Host "Its address:  Settings > My Fire TV > About > Network"
  $Ip = (Read-Host "IP address of the stick (for example 192.168.178.40)").Trim()
}
if ($Ip -and -not $CheckOnly) { Set-Content -Path $IpFile -Value $Ip -Encoding ASCII }

$a = @("-u", "-X", "utf8", $Script, "--device", $Ip, "--adb", $Adb,
  "--apks", (Join-Path $Root "apks"), "--media", (Join-Path $Root "media"), "--out", (Join-Path $Root "results"))
if ($Resume) { $a += "--resume" }
if ($Yes) { $a += "--yes" }
if ($More) { $a += $More }
if ($CheckOnly) {
  Write-Host "adb:    $Adb"
  Write-Host "python: $Python"
  Write-Host "start:  $Python $($a -join ' ')"
  exit 0
}

& $Python @a
$code = $LASTEXITCODE

$report = Get-ChildItem (Join-Path $Root "results") -Recurse -Filter report.html -ErrorAction SilentlyContinue |
  Sort-Object LastWriteTime | Select-Object -Last 1
if ($report -and $code -eq 0) {
  Write-Host ""
  Write-Host "Report: $($report.FullName)" -ForegroundColor Green
  if ($Windows) { Start-Process $report.FullName }
}
elseif ($code -ne 0) { Write-Host "The test did not start or was cancelled (code $code)." -ForegroundColor Yellow }
if (-not $Yes) { Read-Host "Press Enter to close" | Out-Null }
exit $code
