# Runs the automatic check of the packaged program on a Windows runner and looks for processes that stay behind.
# Usage: check.ps1 -Program <folder with the exe> -Out <folder> [-Full]
param([string]$Program, [string]$Out, [switch]$Full)
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force $Out | Out-Null
$Out = (Resolve-Path $Out).Path
$exe = (Resolve-Path (Join-Path $Program 'IPVIO-Player-Proof.exe')).Path

# A runner has no sound card and a small display
try { Set-DisplayResolution -Width 1920 -Height 1080 -Force } catch { Write-Host "Display size unchanged: $_" }
if ($Full) { $env:JAVA_TOOL_OPTIONS = '-Dproof.full=true' }

$process = Start-Process $exe -ArgumentList '--check', $Out -PassThru -RedirectStandardError "$Out\stderr.txt" -RedirectStandardOutput "$Out\stdout.txt"
$null = $process.Handle  # without it PowerShell loses the exit code
$ended = $process.WaitForExit(8 * 60 * 1000)
$failed = $false

if (-not $ended) {
    Add-Content "$Out\result.txt" 'FAIL  the program ends by itself  (still running after 8 minutes)'
    $failed = $true
} else {
    Add-Content "$Out\result.txt" "INFO  exit code $($process.ExitCode)"
    if ($process.ExitCode -ne 0) { $failed = $true }
}
Start-Sleep -Seconds 3
$left = @(Get-CimInstance Win32_Process | Where-Object { $_.ExecutablePath -and $_.ExecutablePath.StartsWith((Split-Path $exe)) })
if ($left.Count -eq 0) { Add-Content "$Out\result.txt" 'PASS  no process is left after closing' }
else {
    Add-Content "$Out\result.txt" "FAIL  no process is left after closing  ($($left.Count) left)"
    $failed = $true
    $left | ForEach-Object { Stop-Process -Id $_.ProcessId -Force }
}
Get-Content "$Out\result.txt"
if (Test-Path "$Out\channel-changes.txt") { Get-Content "$Out\channel-changes.txt" }

# Small copies of the screenshots go into the log, for readers who cannot open the artifact
Add-Type -AssemblyName System.Drawing
Get-ChildItem "$Out\*.png" | ForEach-Object {
    $image = [System.Drawing.Image]::FromFile($_.FullName)
    $copy = New-Object System.Drawing.Bitmap $image, 640, ([int](640 * $image.Height / $image.Width))
    $stream = New-Object System.IO.MemoryStream
    $copy.Save($stream, [System.Drawing.Imaging.ImageFormat]::Jpeg)
    "SCREENSHOT $($_.BaseName) $([Convert]::ToBase64String($stream.ToArray()))"
    $copy.Dispose(); $image.Dispose()
}
if (Test-Path "$Out\report.txt") { Get-Content "$Out\report.txt" -TotalCount 60 }
if ($failed) { Get-Content "$Out\stderr.txt" -Tail 60 -ErrorAction SilentlyContinue; exit 1 }
