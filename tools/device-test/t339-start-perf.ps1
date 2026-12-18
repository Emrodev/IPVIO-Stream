<#
 T-339: start timing on the Fire TV stick with the "bench" APK (optimized like the release, test app ID com.ipvio.stream.test).
 Does NOT install anything: install the bench APK of the CI run first (artifact ipvio-stream-bench, "adb install -r"). It installs over
 the debug test app of the same run and keeps the playlist.
 For each run: force stop, clear logcat, "am start -W" (cold), wait, read the logcat lines of tag StartPerf and the
 "Start:" lines of the app. Writes t339-start-perf-<date>-<HHmm>\SUMMARY.txt (the numbers to send) and the raw logcat.
 Needs: adb, the stick connected (adb connect <ip>:5555, or -StickIp), TV on and showing the stick, screensaver off.
#>
param(
  [string]$StickIp = "",
  [int]$Runs = 3,
  [int]$WaitSeconds = 45
)
$ErrorActionPreference = "Stop"
$Pkg = "com.ipvio.stream.test"
function Die($m) { Write-Host "ERROR: $m"; exit 1 }
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { Die "adb not found (Android SDK platform-tools)" }
if ($StickIp) { & adb connect "$($StickIp):5555" 2>&1 | Out-Null; Start-Sleep 3 }
if (((& adb get-state 2>$null) -join "").Trim() -ne "device") { Die "no device connected (adb connect <stick-ip>:5555, or use -StickIp <ip>)" }
if (((if (-not ((& adb shell pm list packages $Pkg) -join " ") -match $Pkg) adb shell pm list packages $Pkg) -join " ") -notmatch $Pkg) { Die "$Pkg is not installed (install the bench APK first)" }
$out = Join-Path (Get-Location) ("t339-start-perf-" + (Get-Date -Format "yyyyMMdd-HHmm"))
New-Item -ItemType Directory -Force $out | Out-Null
$summary = Join-Path $out "SUMMARY.txt"
Add-Content $summary ("device: " + ((& adb shell getprop ro.product.model) -join "").Trim() + ", Android " + ((& adb shell getprop ro.build.version.release) -join "").Trim())
Add-Content $summary ("package: $Pkg, runs: $Runs")
$total = @(); $frame = @(); $home = @()
for ($i = 1; $i -le $Runs; $i++) {
  & adb shell am force-stop $Pkg | Out-Null
  Start-Sleep 3
  & adb logcat -c
  $w = (& adb shell am start -W -n "$Pkg/com.ipvio.stream.MainActivity") -join "`n"
  $tt = if ($w -match "TotalTime:\s*(\d+)") { [int]$Matches[1] } else { -1 }
  Start-Sleep $WaitSeconds
  $log = (& adb logcat -d -s StartPerf:D) -join "`n"
  Set-Content (Join-Path $out "run$i-logcat.txt") $log
  $lines = $log -split "`n" | Where-Object { $_ -match "StartPerf" } | ForEach-Object { ($_ -replace '^.*StartPerf\s*:\s*', '').Trim() }
  Add-Content $summary ""
  Add-Content $summary "run $i  am start -W TotalTime: $tt ms"
  $lines | ForEach-Object { Add-Content $summary ("  " + $_) }
  $total += $tt
  foreach ($l in $lines) {
    if ($l -match "^first-frame-drawn at=(\d+)") { $frame += [int]$Matches[1] }
    if ($l -match "^home-rows-shown at=(\d+)") { $home += [int]$Matches[1] }
  }
}
function Med($a) { if ($a.Count -eq 0) { return "n/a" }; $s = $a | Sort-Object; $n = $s.Count; if ($n % 2) { "$($s[[int](($n-1)/2)])" } else { "$(($s[$n/2-1] + $s[$n/2]) / 2)" } }
Add-Content $summary ""
Add-Content $summary "MEDIAN over $Runs runs: am start -W $(Med $total) ms, first frame (after process start) $(Med $frame) ms, Home rows shown $(Med $home) ms"
Add-Content $summary "(compare with the debug APK numbers of T-339: 6.5 s / 8.9 s / 9.6 s; bench numbers are not measured until this runs)"
Get-Content $summary
