<#
 T-485: full performance test without manual steps. Guide: docs/quality/full-perf-howto.md.
   -Part stick     Fire TV stick: normal setting, 15 minutes of live playback, then Device performance "Weak device".
   -Part emulator  weak emulator (1 GB RAM): crashes, memory and start. Its frame times are only information (PC hardware).
 Both parts can run at the same time (own device, own result folder). Start: t485-stick.cmd and t485-emulator.cmd.

 Uses only the test app (com.ipvio.stream.test). ITS data is cleared; the normal app (com.ipvio.stream) is not touched.
 Needs: adb, GitHub CLI "gh" (logged in), playlist address in %USERPROFILE%\.ipvio-autotest-url (never printed).
 The stick address is given once with -StickIp and then remembered in %USERPROFILE%\.ipvio-stick-ip (not in the repository).
 Results: %USERPROFILE%\ipvio-perf\<part>-<date>\SUMMARY.txt. Exit code: 0 no FAIL, 1 at least one FAIL, 2 stopped by an error.
#>
param(
  [ValidateSet("stick", "emulator")][string]$Part = "stick",
  [string]$StickIp = "",
  [string]$Run = "",            # CI run (build.yml); empty = the run of the newest commit of -Branch
  [string]$Branch = "dev",
  [string]$Repo = "Emrodev/IPVIO-Stream",
  [int]$PlayMinutes = 15,
  [int]$KeySeconds = 25,
  [string]$Avd = "weak1",
  [switch]$SkipWeakMode,        # stick: leave out the second pass with "Weak device"
  [switch]$PagesOnly            # stick: only the pages of the side menu, with the test app as it is installed (nothing is installed or cleared)
)
$ErrorActionPreference = "Continue"
$Pkg = "com.ipvio.stream.test"
$Act = "com.ipvio.stream.MainActivity"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { "$env:LOCALAPPDATA\Android\Sdk" }
$env:Path = "$sdk\platform-tools;$sdk\emulator;$env:Path"
$base = Join-Path $env:USERPROFILE "ipvio-perf"
$out = Join-Path $base ($Part + "-" + (Get-Date -Format "yyyyMMdd-HHmmss"))
New-Item -ItemType Directory -Force $out | Out-Null
$summary = Join-Path $out "SUMMARY.txt"
$latest = Join-Path $base "latest-$Part.txt"
$begin = Get-Date
$script:results = New-Object System.Collections.ArrayList
$script:seq = 0
$script:frameInfo = $false      # emulator: frame times are information, not a verdict
$script:startedEmu = $false
$isStick = $Part -eq "stick"

# ---- limits (targets of T-318, bench build)
$LimStart = 2000; $LimHome = 3000; $LimEarly = 50; $LimCalm = 33; $MinFrames = 30

function Log($m) { $l = (Get-Date -Format "HH:mm:ss") + "  " + $m; Write-Host $l; Add-Content -Path (Join-Path $out "run.log") -Value $l }
function State($s) { Set-Content -Path $latest -Value @("state: $s", "folder: $out", "summary: $summary") }
function Die($m) { throw "STOP: $m" }
function Result([string]$pass, [string]$name, [string]$verdict, [string]$detail) {
  $o = [pscustomobject]@{ Pass = $pass; Name = $name; Verdict = $verdict; Detail = $detail }
  [void]$script:results.Add($o)
  Log ("  {0}: {1} - {2}" -f $verdict, $name, $detail)
}
function Med($v) { $a = @($v | Where-Object { $null -ne $_ } | Sort-Object); if ($a.Count -eq 0) { return $null }; $a[[int][Math]::Floor(($a.Count - 1) / 2)] }

# ---- adb with a time limit; every call goes to the device in ANDROID_SERIAL
function AdbT([int]$sec, [string[]]$a, [string]$stdin = "") {
  $tmp = [System.IO.Path]::GetTempFileName()
  $opt = @{ FilePath = "adb"; ArgumentList = $a; RedirectStandardOutput = $tmp; NoNewWindow = $true; PassThru = $true }
  if ($stdin) { $opt.RedirectStandardInput = $stdin }
  $p = Start-Process @opt
  if (-not $p.WaitForExit($sec * 1000)) { try { $p.Kill() } catch { }; Log "  adb $($a[0]) $($a[1]) did not return in $sec s: skipped" }
  else { $p.WaitForExit() }   # the output file is complete only now
  $o = Get-Content $tmp -Raw -ErrorAction SilentlyContinue
  Remove-Item $tmp -ErrorAction SilentlyContinue
  if ($o) { $o } else { "" }
}
function Sh([int]$sec, [string]$cmd) { AdbT $sec (@("shell") + ($cmd -split " ")) }
function Prop([string]$n) { (Sh 15 "getprop $n").Trim() }
function Connected { (AdbT 15 @("get-state")).Trim() -eq "device" }
function EnsureDevice {
  $t = Get-Date
  while (-not (Connected)) {
    if (-not $isStick -and ((Get-Date) - $t).TotalMinutes -gt 3) {
      # says which of the two failed: the emulator program itself or only its connection
      $q = @(Get-Process -Name "qemu-system*" -ErrorAction SilentlyContinue).Count
      Log "  adb devices: $(((AdbT 20 @('devices')) -split "`r?`n" | Where-Object { $_ -match '^emulator-' }) -join ', ')"
      Die $(if ($q -gt 0) { "the emulator still runs on the PC, but Android in it does not answer any more (the Android system hangs or restarts)" } else { "the emulator program on the PC has ended by itself" })
    }
    if (((Get-Date) - $t).TotalMinutes -gt 5) { Die "the device is not reachable (TV and stick on? ADB debugging on? For the first connection confirm the question on the TV)" }
    if ($isStick) { AdbT 20 @("connect", $env:ANDROID_SERIAL) | Out-Null } else { AdbT 20 @("reconnect", "offline") | Out-Null }
    Start-Sleep 5
  }
}
function Wake { Sh 10 "input keyevent 224" | Out-Null }
function Key([string]$codes) { Sh 20 "input keyevent $codes" | Out-Null }
function Intent([string]$extra) { Sh 20 "am start -n $Pkg/$Act --activity-single-top $extra" | Out-Null }
function GoHome { Intent "--ez autotest_home true"; Start-Sleep 2 }
function ClearLog { Sh 15 "logcat -b main -c" | Out-Null }
function PerfLines { @((Sh 20 "logcat -d -s StartPerf:D") -split "`r?`n" | Where-Object { $_ -match "StartPerf\s*:" } | ForEach-Object { ($_ -replace '^.*?StartPerf\s*:\s*', '').Trim() } | Where-Object { $_ -notmatch "^preview-frame" }) }
function AppPid { (Sh 15 "pidof $Pkg").Trim() }
function Shot([string]$name) {
  Sh 30 "screencap -p /sdcard/ipvio-t485.png" | Out-Null
  AdbT 60 @("pull", "/sdcard/ipvio-t485.png", ('"' + (Join-Path $out ($name + ".png")) + '"')) | Out-Null
  Sh 10 "rm /sdcard/ipvio-t485.png" | Out-Null
}
# The tab the app shows (test extra autotest_tab), or $null without an answer
function TabNow {
  $script:seq++
  $n = "t" + $script:seq
  Intent "--es autotest_tab $n"
  for ($i = 0; $i -lt 5; $i++) {
    Start-Sleep 1
    $m = [regex]::Match((Sh 20 "logcat -d -s IPVIO-AUTO:I"), "KEYTEST-END $n tab=(-?\d+)")
    if ($m.Success) { return [int]$m.Groups[1].Value }
  }
  return $null
}

# ---- one key test: arrow keys for some seconds, then the frame times of exactly this time (gfxinfo) and the stalls (StallPerf)
function FrameStats([string]$g) {
  function N($re) { $m = [regex]::Match($g, $re); if ($m.Success) { [int]$m.Groups[1].Value } else { -1 } }
  $over = 0
  foreach ($m in [regex]::Matches([regex]::Match($g, "HISTOGRAM:([^\r\n]*)").Groups[1].Value, "(\d+)ms=(\d+)")) { if ([int]$m.Groups[1].Value -ge 200) { $over += [int]$m.Groups[2].Value } }
  [pscustomobject]@{ Frames = N "Total frames rendered:\s+(\d+)"; P50 = N "50th percentile:\s+(\d+)ms"; P95 = N "95th percentile:\s+(\d+)ms"; P99 = N "99th percentile:\s+(\d+)ms"; Over200 = $over }
}
function KeyTest([string]$pass, [string]$name, [int[]]$pattern, [int]$limit, [int]$seconds = $KeySeconds, [switch]$KeepLog) {
  EnsureDevice
  if (-not $KeepLog) { ClearLog }
  Sh 20 "dumpsys gfxinfo $Pkg reset" | Out-Null
  $t0 = Get-Date; $n = 0
  while (((Get-Date) - $t0).TotalSeconds -lt $seconds) { Key "$($pattern[$n % $pattern.Count])"; $n++; Start-Sleep -Milliseconds 400 }
  $g = Sh 30 "dumpsys gfxinfo $Pkg"
  $file = ($pass + "-" + $name) -replace '[^A-Za-z0-9-]+', '_'
  Set-Content (Join-Path $out "$file.gfx.txt") $g
  $f = FrameStats $g
  $durs = @(PerfLines | ForEach-Object { if ($_ -match "^stall at=\d+ dur=(\d+)") { [int]$Matches[1] } })
  $worst = ($durs | Measure-Object -Maximum).Maximum; if (-not $worst) { $worst = 0 }
  $d = "95% of frames within $($f.P95) ms (target $limit), median $($f.P50) ms, frames of 200 ms or more: $($f.Over200), longest stall $worst ms, $($f.Frames) frames, $n keys"
  if ($f.Frames -lt 0) { Result $pass $name "NOT MEASURED" "the device gave no frame times (app closed or device gone, $n keys)" }
  elseif ($f.Frames -lt $MinFrames -or $f.P95 -lt 0) { Result $pass $name "NOT MEASURED" "only $($f.Frames) frames were drawn ($n keys)" }
  elseif ($script:frameInfo) { Result $pass $name "INFO" $d }
  elseif ($f.P95 -le $limit -and $f.Over200 -eq 0) { Result $pass $name "PASS" $d }
  else { Result $pass $name "FAIL" $d }
  Shot $file
}

# ---- the app's own diagnostics log. An unknown autotest phase makes the app write its whole log and stop at once; the activity is
# started new in the same process (clear-task), so the log of everything before is still there. Works once per app process.
function DiagDump([string]$pass) {
  $script:seq++
  $ph = "diag" + $script:seq
  ClearLog
  Sh 30 "am start -n $Pkg/$Act --activity-clear-task --es autotest $ph" | Out-Null
  $text = ""
  for ($i = 0; $i -lt 10 -and -not $text; $i++) {
    Start-Sleep 3
    # logcat format: AUTO1|W|<id>|<file>|<part>/<parts>|<text>, see AutoLogLogic.kt
    $parts = @{}; $total = 0
    foreach ($m in [regex]::Matches((Sh 30 "logcat -d -s IPVIO-AUTO:I"), "AUTO1\|W\|[^|]+\|autotest-$ph\.txt\|(\d+)/(\d+)\|([^\r\n]*)")) { $parts[[int]$m.Groups[1].Value] = $m.Groups[3].Value; $total = [int]$m.Groups[2].Value }
    if ($total -gt 0 -and $parts.Count -eq $total) { $text = ((1..$total | ForEach-Object { $parts[$_] }) -join "") -replace '\\n', "`n" }
  }
  Set-Content (Join-Path $out "$pass-diagnostics.txt") $text
  if (-not $text) { Log "  the app's diagnostics log could not be read" }
  $text
}

# ---- CI run and APKs (debug and bench APK of one run have the same key, so the playlist stays when they replace each other)
function FindRun {
  if ($Run) { return $Run }
  $sha = ((& gh api "repos/$Repo/commits/$Branch" --jq ".sha") -join "").Trim()
  if ($sha -notmatch "^[0-9a-f]{40}$") { Die "GitHub did not answer (gh auth login?)" }
  $t = Get-Date
  while ($true) {
    $r = @(& gh api "repos/$Repo/actions/workflows/build.yml/runs?head_sha=$sha&branch=$Branch&per_page=1" --jq ".workflow_runs[0].id,.workflow_runs[0].status,.workflow_runs[0].conclusion")
    if ($r.Count -ge 3 -and $r[1] -eq "completed") {
      if ($r[2] -eq "success") { return $r[0] }
      Die "the CI run $($r[0]) of the newest $Branch commit ended with '$($r[2])', so there is no app to test. Start it again on GitHub (Re-run failed jobs), or name another run with -Run"
    }
    if (((Get-Date) - $t).TotalMinutes -gt 45) { Die "no finished CI run for the newest $Branch commit after 45 minutes" }
    Log "waiting for the CI build of $Branch ($($sha.Substring(0, 8)))"
    Start-Sleep 60
  }
}
function GetApk([string]$kind) {
  $d = Join-Path $out "apk-$kind"
  & gh run download $script:runId -R $Repo -n "ipvio-stream-$kind" -D $d 2>&1 | Out-Null
  $f = Get-ChildItem $d -Recurse -Filter *.apk -ErrorAction SilentlyContinue | Select-Object -First 1
  if (-not $f) { Die "the $kind APK of CI run $($script:runId) was not found" }
  $f.FullName
}
function Install([string]$apk) {
  EnsureDevice
  $r = AdbT 300 @("install", "-r", ('"' + $apk + '"'))
  if ($r -notmatch "Success") { Die "the test app could not be installed (storage full? see run.log)" }
}
function InstallBench {
  Install $script:bench
  Sh 90 "am start -W -n $Pkg/$Act" | Out-Null
  Start-Sleep 12
  Sh 30 "am force-stop $Pkg" | Out-Null
  Sh 300 "cmd package compile -m speed-profile -f $Pkg" | Out-Null
}
# Playlist with the debug build: weak1-autotest.ps1 -Quick (it also starts the emulator). It runs in its own folder.
function AddPlaylist([string[]]$more) {
  Log "adding the playlist with the debug build (stick about 5 to 10 minutes, emulator about 15 to 30)"
  $wd = Join-Path $out "playlist"; New-Item -ItemType Directory -Force $wd | Out-Null
  $a = @("-NoProfile", "-ExecutionPolicy", "Bypass", "-File", ('"' + (Join-Path $here "weak1-autotest.ps1") + '"'), "-Quick", "-Run", "$($script:runId)", "-Restarts", "1", "-KeySeconds", "0", "-IdleSeconds", "10", "-Phase1Minutes", "45") + $more
  $p = Start-Process -FilePath "powershell" -ArgumentList $a -WorkingDirectory $wd -NoNewWindow -PassThru
  $null = $p.Handle   # Windows PowerShell keeps the exit code only when the handle was read
  if (-not $p.WaitForExit(90 * 60000)) { try { $p.Kill() } catch { }; Die "adding the playlist took more than 90 minutes" }
  $rep = Get-ChildItem $wd -Recurse -Filter "autotest-a.txt" | Select-Object -First 1
  $txt = if ($rep) { Get-Content $rep.FullName -Raw } else { "" }
  if ($p.ExitCode -eq 2) { Die "the playlist step stopped with an error, see playlist\...\SUMMARY.txt in the result folder" }
  if ($txt -match "Titles shown: 0\b") { Die "the playlist holds no titles in the test app, see playlist\...\SUMMARY.txt" }
}
# Device performance (General, key device_perf: 0 Automatic, 1 Weak device). Only the debug build can change its files (run-as).
function SetPerf([int]$v) {
  Log "Device performance -> $(if ($v -eq 1) { 'Weak device' } else { 'Automatic' })"
  Sh 30 "am force-stop $Pkg" | Out-Null
  Install $script:debug
  $f = "shared_prefs/ipvio_general.xml"
  $sh = @("mkdir -p shared_prefs", "[ -f $f ] || echo '<map></map>' > $f",
    "sed -e 's#<int name=`"device_perf`"[^>]*/>##g' -e 's#<map */>#<map></map>#' -e 's#</map>#<int name=`"device_perf`" value=`"$v`" /></map>#' $f > cache/t485.xml",
    "grep -q '</map>' cache/t485.xml && cat cache/t485.xml > $f", "rm cache/t485.xml", "grep -c 'name=`"device_perf`" value=`"$v`"' $f", "exit") -join "`n"
  $file = Join-Path $out "setperf.sh"
  [System.IO.File]::WriteAllText($file, $sh + "`n")
  $ok = (AdbT 30 @("shell", "run-as", $Pkg, "sh") $file).Trim() -match "(?m)^1\s*$"
  InstallBench
  $ok
}

# ---- parts of a pass
function StartTest([string]$pass, [int]$runs) {
  $cold = @(); $homeMs = @()
  for ($i = 1; $i -le $runs; $i++) {
    EnsureDevice; Wake
    Sh 20 "am force-stop $Pkg" | Out-Null
    Start-Sleep 4
    ClearLog
    $t0 = Get-Date
    $m = [regex]::Match((Sh 90 "am start -W -n $Pkg/$Act"), "TotalTime:\s*(\d+)")
    if ($m.Success) { $cold += [int]$m.Groups[1].Value }
    Start-Sleep 2
    KeyTest $pass "Arrow keys right after start $i" @(20, 22, 22, 22, 22, 22, 20, 22, 22, 22, 22, 22, 19, 19) $LimEarly 20 -KeepLog
    while ($true) {
      $l = PerfLines
      $h = $l | Where-Object { $_ -match "^home-rows-shown at=\d+" } | Select-Object -First 1
      if ($h -or ((Get-Date) - $t0).TotalSeconds -gt 180) { break }
      Start-Sleep 3
    }
    Set-Content (Join-Path $out "$pass-start$i.txt") $l
    if ($h -match "at=(\d+)") { $homeMs += [int]$Matches[1] }
  }
  foreach ($x in @(@("Cold start", $cold, $LimStart), @("Home rows shown", $homeMs, $LimHome))) {
    $v = Med $x[1]
    if ($null -eq $v) { Result $pass $x[0] "NOT MEASURED" "no value from the device" }
    else {
      $d = "median $v ms of $(@($x[1]).Count) starts (target $($x[2]) ms)"
      Result $pass $x[0] $(if ($script:frameInfo) { "INFO" } elseif ($v -le $x[2]) { "PASS" } else { "FAIL" }) $d
    }
  }
}
# ---- side menu with the arrow keys. Place of each page in the default menu (MenuLogic.DEFAULT_ORDER without the hidden entries);
# the hubs Anime (14) and Kids (15) are between Series and Sports Hub when they are switched on.
$tabNames = @{ 0 = "Home"; 1 = "Movies"; 2 = "Series"; 3 = "Live TV"; 4 = "Search"; 5 = "Settings"; 6 = "TV guide"; 7 = "Favorites"; 8 = "My List"; 9 = "History"; 10 = "Sports Hub"; 11 = "Downloads"; 12 = "Archive"; 13 = "Discover"; 14 = "Anime"; 15 = "Kids" }
$place = @{ 3 = 1; 1 = 2; 2 = 3; 14 = 3.4; 15 = 3.7; 10 = 4; 7 = 5; 8 = 6; 9 = 7; 5 = 9 }
function TabName($t) { if ($null -eq $t) { "no answer" } elseif ($tabNames.ContainsKey([int]$t)) { $tabNames[[int]$t] } else { "Tab $t" } }
function Steps([int]$n) { $code = if ($n -lt 0) { "19" } else { "20" }; for ($k = 0; $k -lt [Math]::Abs($n); $k++) { Key $code } }
# Opens page $want and says whether the app reports it. After "back to Home" the focus can stay in the menu on the entry of the
# page before, so counting from there opens a wrong page. The second call puts the focus into the content (Home is already
# open then), and from the content the menu is always entered at the open page. A wrong page is corrected from that page.
function GoTab([string]$pass, [int]$want) {
  $name = TabName $want; $from = $null
  for ($try = 1; $try -le 6; $try++) {
    EnsureDevice
    if ($null -eq $from) {
      GoHome; GoHome
      Key "22"; Start-Sleep -Milliseconds 600     # out of the menu, if the focus is still there
      # a retry goes all the way up first: that ends at the first menu entry or in the header, and both lead to "Home" in the menu
      Key $(if ($try -eq 1) { "20" } else { "19 19 19 19 19 19 19 19 19 19 19 19" }); Start-Sleep -Milliseconds 600
      # Settings is the last entry; how many are shown above it differs (Discover, hubs)
      $n = if ($want -eq 5) { @(9, 10, 9, 10, 11, 12)[$try - 1] } else { $place[$want] }
      $start = "Home"
    } else {
      $d = $place[$want] - $place[$from]
      $n = [int]$(if ($d -gt 0) { [Math]::Ceiling($d) } else { [Math]::Floor($d) }); $start = TabName $from
    }
    Key "21 21 21 21 21 21 21 21"; Start-Sleep 1  # to the left into the menu
    Steps $n
    Start-Sleep -Milliseconds 500
    if ($try -gt 1) { Shot "$pass-menu-$($name -replace ' ', '')-try$try" }
    Key "23"; Start-Sleep 4
    $tab = TabNow
    Log "  menu: $name, try ${try}: $n down from $start -> $(TabName $tab)"
    if ($tab -eq $want) { return $true }
    if ($null -ne $tab -and $tab -ne $from -and $tab -gt 0 -and $place.ContainsKey([int]$tab)) { $from = [int]$tab; continue }
    # nothing opened, or a page that does not report itself (Downloads, Discover, phone search): close it, start at Home again.
    Key "4"; Start-Sleep 2
    $from = $null
  }
  Shot "$pass-menu-$($name -replace ' ', '')-failed"
  return $false
}
function PagesTest([string]$pass) {
  EnsureDevice; Wake; GoHome; GoHome
  KeyTest $pass "Home top" @(20, 19) $LimCalm
  GoHome; Key "20"; Start-Sleep 1; Key "20"; Start-Sleep 1
  KeyTest $pass "Home rows" @(22, 22, 22, 22, 22, 22, 21, 21, 21, 21, 21, 21) $LimCalm
  foreach ($t in 1, 2, 3, 10, 7, 8, 9, 5) {
    if (@(GoTab $pass $t)[-1]) {
      # no OK and few Left keys: nothing is started or changed. Settings: only up and down
      $keys = if ($t -eq 5) { @(20, 20, 20, 20, 19, 19) } else { @(20, 20, 22, 22, 22, 20, 22, 22, 20, 22, 19, 22) }
      KeyTest $pass $tabNames[$t] $keys $LimCalm
    } else { Result $pass $tabNames[$t] "NOT MEASURED" "the page was not reached with the arrow keys, see the lines 'menu:' in run.log and the pictures $pass-menu-*.png" }
  }
  if (@(GoTab $pass 1)[-1]) {
    Key "20"; Start-Sleep 1; Key "20"; Start-Sleep 1; Key "23"; Start-Sleep 5
    KeyTest $pass "Detail page" @(20, 20, 19, 22, 22, 21, 19) $LimCalm
    Key "4"; Start-Sleep 2
  } else { Result $pass "Detail page" "NOT MEASURED" "Movies was not reached" }
  GoHome
}
# Opens the n-th live channel; returns the time to the first picture in ms, or $null
function OpenChannel([int]$n) {
  ClearLog
  Intent "--ei autotest_open $n"
  for ($i = 0; $i -lt 12; $i++) {
    Start-Sleep 2
    foreach ($l in (PerfLines)) { if ($l -match "^channel-open .*total=(\d+)") { return [int]$Matches[1] } }
  }
  return $null
}
function OpenWorking {
  foreach ($n in @($script:good) + @(20..29)) { if ($n) { if ($null -ne (OpenChannel $n)) { $script:good = $n; return $true }; Key "4"; Start-Sleep 3 } }
  return $false
}
function PlayerTest([string]$pass) {
  EnsureDevice; Wake; GoHome
  $ms = @(); $script:good = 0
  foreach ($n in 20..25) {
    $v = OpenChannel $n
    if ($null -ne $v) { $ms += $v; $script:good = $n }
    Start-Sleep 2; Key "4"; Start-Sleep 3
  }
  if ($ms.Count -eq 0) { Result $pass "Channel start" "NOT MEASURED" "none of 6 channels showed a picture" }
  else { Result $pass "Channel start" "INFO" "median $(Med $ms) ms to the picture, $($ms.Count) of 6 channels (mostly the provider's answer time)" }
  if (-not (OpenWorking)) { Result $pass "Player" "NOT MEASURED" "no channel plays"; return $false }
  Start-Sleep 10
  Key "21"; Start-Sleep 2
  KeyTest $pass "Player channel list" @(20, 20, 20, 20, 20, 19, 19) $LimCalm
  Key "4"; Start-Sleep 3
  Key "22"; Start-Sleep 3
  KeyTest $pass "Player TV guide" @(20, 20, 22, 22, 20, 19, 22) $LimCalm
  Key "4"; Start-Sleep 2; Key "4"; Start-Sleep 3
  # channel changes like with the remote; every playback of 10 s or more gets a line in the app's log
  GoHome
  if (OpenWorking) { Start-Sleep 14; 1..6 | ForEach-Object { Key "19"; Start-Sleep 14 }; Key "4"; Start-Sleep 3 }
  return $true
}
function LongPlay([string]$pass) {
  Log "playing one channel for $PlayMinutes minutes"
  GoHome
  if (-not (OpenWorking)) { return $false }
  $t0 = Get-Date; $script:pss = @()
  while (((Get-Date) - $t0).TotalMinutes -lt $PlayMinutes) {
    Start-Sleep 60
    $m = [regex]::Match((Sh 40 "dumpsys meminfo $Pkg"), "TOTAL(?: PSS)?:?\s+(\d+)")
    if ($m.Success) { $script:pss += [int][Math]::Round([int]$m.Groups[1].Value / 1024) }
  }
  Shot "$pass-long-playback"
  Key "4"; Start-Sleep 4
  return $true
}
# Reads the app's own playback lines: "Playback live 900 s: join 1.2 s, rebuffer 0x/0.0 s, dropped 0/min, ..., smooth"
function PlaybackResults([string]$pass, [string]$diag, [bool]$long) {
  $pl = @(foreach ($m in [regex]::Matches($diag, "Playback live (\d+) s: join ([\d.]+|\?)[^\r\n]*")) { [pscustomobject]@{ Sec = [int]$m.Groups[1].Value; Join = $m.Groups[2].Value; Text = $m.Value } })
  $want = $PlayMinutes * 60
  if ($long) {
    $b = $pl | Sort-Object Sec | Select-Object -Last 1
    if (-not $b) { Result $pass "Long playback" "NOT MEASURED" "no playback line in the app's log" }
    elseif ($b.Sec -lt $want * 0.9) { Result $pass "Long playback" "FAIL" "longest playback without a break only $($b.Sec) of $want s: $($b.Text)" }
    elseif ($b.Text -match ", smooth" -and $b.Text -match "rebuffer 0x") { Result $pass "Long playback" "PASS" $b.Text }
    else { Result $pass "Long playback" "FAIL" ($b.Text + " (rebuffer = network, provider or buffer; dropped = the device was too slow)") }
    if ($script:pss.Count -gt 1) { Result $pass "Memory while playing" "INFO" "$($script:pss[0]) MB at first, $($script:pss[-1]) MB at the end, highest $(($script:pss | Measure-Object -Maximum).Maximum) MB" }
  }
  $z = @($pl | Where-Object { $_.Sec -lt 60 -and $_.Join -ne "?" })
  if ($z.Count -gt 0) {
    $bad = @($z | Where-Object { $_.Text -notmatch ", smooth" }).Count
    Result $pass "Channel changes" "INFO" "$($z.Count) short playbacks, median $(Med @($z | ForEach-Object { [double]$_.Join })) s to the picture, $bad not smooth"
  }
}
function CrashResult([string]$pass, [string]$pid0, [string]$p1) {
  $c = Sh 30 "logcat -b crash -d"
  Set-Content (Join-Path $out "$pass-crash.txt") $c
  $n = [regex]::Matches($c, "Process: $([regex]::Escape($Pkg))").Count
  $oom = [regex]::Matches($c, "OutOfMemoryError").Count
  if ($n -gt 0) { Result $pass "No crash" "FAIL" "$n crash(es), $oom with too little memory, see $pass-crash.txt" }
  elseif (-not $pid0) { Result $pass "No crash" "NOT MEASURED" "the app process was not found" }
  elseif ($pid0 -ne $p1) { Result $pass "No crash" "FAIL" "the app was closed by the system or restarted during the test (often too little memory)" }
  else { Result $pass "No crash" "PASS" "the same app process from the last start to the end" }
}
# The detail page counts only when the app's log says that it was open
function DetailCheck([string]$pass, [string]$diag) {
  $dp = $script:results | Where-Object { $_.Pass -eq $pass -and $_.Name -eq "Detail page" -and $_.Verdict -ne "NOT MEASURED" } | Select-Object -First 1
  if ($dp -and $diag -notmatch "Opened Detail") { $dp.Verdict = "NOT MEASURED"; $dp.Detail = "the app's log does not show an opened detail page" }
}
# -PagesOnly: the pages alone, in the test app as it is on the stick
function PagesPass {
  $pass = "pages"
  try {
    Sh 10 "setprop log.tag.StartPerf D" | Out-Null
    Sh 15 "logcat -b crash -c" | Out-Null
    Wake; Sh 20 "am force-stop $Pkg" | Out-Null; Start-Sleep 3
    Sh 90 "am start -W -n $Pkg/$Act" | Out-Null
    Log "waiting 60 s for the background work after the start"
    Start-Sleep 60
    $pid0 = AppPid
    PagesTest $pass
    $p1 = AppPid
    DetailCheck $pass "$(@(DiagDump $pass)[-1])"
    CrashResult $pass $pid0 $p1
  } catch { Log "$_"; Result $pass "Whole pass" "NOT MEASURED" "stopped early: $_" }
}
function OnePass([string]$pass, [int]$starts, [bool]$player, [bool]$long) {
  Log "=== $pass"
  try {
    EnsureDevice
    Sh 10 "setprop log.tag.StartPerf D" | Out-Null   # Fire OS drops debug lines otherwise
    Sh 15 "logcat -b crash -c" | Out-Null
    StartTest $pass $starts
    $pid0 = AppPid
    Log "waiting 60 s for the background work after the start"
    Start-Sleep 60
    PagesTest $pass
    $played = $false; $longOk = $false
    if ($player) { $played = @(PlayerTest $pass)[-1]; if ($long -and $played) { $longOk = @(LongPlay $pass)[-1] } }
    if ($long -and -not $longOk) { Result $pass "Long playback" "NOT MEASURED" "no channel plays" }
    $p1 = AppPid
    $diag = @(DiagDump $pass)[-1]
    if ($played) { PlaybackResults $pass "$diag" $longOk }
    DetailCheck $pass "$diag"
    CrashResult $pass $pid0 $p1
  } catch { Log "$_"; Result $pass "Whole pass" "NOT MEASURED" "stopped early: $_" }
}

# ---- main
$rc = 2; $stop = ""
try {
  State "running since $(Get-Date -Format 'HH:mm')"
  # Windows must not go to sleep while the test runs (ends with this window)
  try { Add-Type -Namespace T485 -Name Power -MemberDefinition '[DllImport("kernel32.dll")] public static extern uint SetThreadExecutionState(uint f);'; [T485.Power]::SetThreadExecutionState([uint32]2147483649) | Out-Null } catch { Log "note: switch off the sleep mode of this PC by hand" }
  if ($PagesOnly -and -not $isStick) { Die "-PagesOnly is only for the part stick" }
  foreach ($c in $(if ($PagesOnly) { , "adb" } else { "adb", "gh" })) { if (-not (Get-Command $c -ErrorAction SilentlyContinue)) { Die "$c was not found on this PC" } }
  if (-not $PagesOnly) {
    $uf = Join-Path $env:USERPROFILE ".ipvio-autotest-url"
    if (-not (Test-Path $uf) -or (Get-Item $uf -Force).Length -eq 0) { Die "the file .ipvio-autotest-url with the playlist address is missing in the user folder" }
    $script:runId = @(FindRun)[-1]
    $sha = ((& gh api "repos/$Repo/actions/runs/$($script:runId)" --jq ".head_sha") -join "").Trim()
    Log "part $Part, CI run $($script:runId), commit $sha"
  }

  if ($isStick) {
    $ipFile = Join-Path $env:USERPROFILE ".ipvio-stick-ip"
    if (-not $StickIp -and (Test-Path $ipFile)) { $StickIp = (Get-Content $ipFile -Raw).Trim() }
    if ($StickIp -notmatch "^\d{1,3}(\.\d{1,3}){3}$") { Die "the address of the stick is missing: start once with -StickIp <address>" }
    $env:ANDROID_SERIAL = "$($StickIp):5555"
    EnsureDevice
    Set-Content $ipFile $StickIp
    Wake
  } else {
    $emu = Join-Path $sdk "emulator\emulator.exe"
    if (-not (Test-Path $emu)) { Die "the Android emulator is not installed (Android Studio > SDK Manager > SDK Tools > Android Emulator)" }
    if ((AdbT 20 @("devices")) -match "emulator-\d+") { Die "an emulator is already running: close it and start again" }
    $list = @(& $emu -list-avds | ForEach-Object { "$_".Trim() } | Where-Object { $_ })
    if ($list -notcontains $Avd) {
      $other = $list | Where-Object { $_ -match "^weak" } | Select-Object -First 1
      if ($other) { $Avd = $other }
      else {
        $bin = Get-ChildItem (Join-Path $sdk "cmdline-tools") -Recurse -Filter "avdmanager.bat" -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $bin) { Die "no emulator named '$Avd': install 'Android SDK Command-line Tools' in Android Studio (SDK Manager > SDK Tools), then this script creates it" }
        $img = "system-images;android-30;android-tv;x86"
        Log "creating the weak emulator '$Avd' (Android 11 TV, 1 GB RAM)"
        # licences are not accepted here: "n" makes sdkmanager stop when one is still open
        "n" | & (Join-Path $bin.DirectoryName "sdkmanager.bat") $img 2>&1 | Out-Null
        "no" | & $bin.FullName create avd -n $Avd -k $img -d "tv_1080p" 2>&1 | Out-Null
        if (@(& $emu -list-avds) -notcontains $Avd) { Die "the emulator could not be created: in Android Studio download the image 'Android 11 (API 30) Android TV' (accept its licence) and start again" }
      }
    }
    Log "emulator: $Avd"
    $env:ANDROID_SERIAL = "emulator-5554"       # the first emulator always gets this name
    $script:startedEmu = $true
  }

  if ($PagesOnly) {
    $info = Sh 30 "dumpsys package $Pkg"
    if ($info -notmatch "versionName=") { Die "the test app is not installed on the stick: run the whole test once, without -PagesOnly" }
    if ($info -match "DEBUGGABLE") { Die "the installed test app is the slow debug build: install ipvio-stream-bench, or run the whole test" }
  } else {
    $script:debug = GetApk "debug"
    $script:bench = GetApk "bench"
    AddPlaylist $(if ($isStick) { @("-NoEmulatorStart", "-KeepAvdConfig") } else { @("-Avd", $Avd) })
    EnsureDevice
  }
  $ram = [regex]::Match((Sh 15 "cat /proc/meminfo"), "MemTotal:\s+(\d+)").Groups[1].Value
  $device = "$(Prop 'ro.product.model'), Android $(Prop 'ro.build.version.release'), $([int]([double]('0' + $ram) / 1024)) MB RAM, app memory limit $(Prop 'dalvik.vm.heapsize')"
  Log "device: $device"
  if (-not $PagesOnly) { Log "installing the optimised build (bench)"; InstallBench }

  if ($PagesOnly) { PagesPass }
  elseif ($isStick) {
    OnePass "normal" 3 $true $true
    if (-not $SkipWeakMode) {
      $set = $false
      try {
        $set = @(SetPerf 1)[-1]
        if ($set) { OnePass "weak-setting" 2 $true $false } else { Result "weak-setting" "Whole pass" "NOT MEASURED" "the setting 'Weak device' could not be switched on" }
      } catch { Log "$_"; Result "weak-setting" "Whole pass" "NOT MEASURED" "$_" }
      finally { try { if (-not @(SetPerf 0)[-1]) { Log "note: set Device performance back to Automatic in the test app" } } catch { Log "note: set Device performance back to Automatic in the test app ($_)" } }
    }
  } else {
    $script:frameInfo = $true
    OnePass "emulator" 2 $false $false
  }
  $rc = if (@($script:results | Where-Object { $_.Verdict -eq "FAIL" }).Count -gt 0) { 1 } else { 0 }
} catch { $stop = "$_"; Log $stop }
finally {
  if ($env:ANDROID_SERIAL) { try { Sh 20 "am force-stop $Pkg" | Out-Null; if ($script:startedEmu) { AdbT 30 @("emu", "kill") | Out-Null } } catch { } }
  $c = @{}; foreach ($v in "PASS", "FAIL", "NOT MEASURED", "INFO") { $c[$v] = @($script:results | Where-Object { $_.Verdict -eq $v }).Count }
  $t = @("T-485 full performance test, part $Part, $($begin.ToString('yyyy-MM-dd HH:mm')), $([int]((Get-Date) - $begin).TotalMinutes) minutes")
  if ($device) { $t += "device: $device" }
  if ($sha) { $t += "build: CI run $($script:runId), commit $sha, bench (optimised like the release)" }
  elseif ($PagesOnly) { $t += "build: the test app as it was installed (only the pages, -PagesOnly)" }
  if ($stop) { $t += "THE TEST STOPPED EARLY: $stop" }
  $t += "result: $($c['PASS']) PASS, $($c['FAIL']) FAIL, $($c['NOT MEASURED']) NOT MEASURED, $($c['INFO']) INFO"
  foreach ($p in ($script:results | ForEach-Object { $_.Pass } | Select-Object -Unique)) {
    $t += ""; $t += "--- $p"
    foreach ($r in ($script:results | Where-Object { $_.Pass -eq $p })) { $t += ("{0,-13} {1,-30} {2}" -f $r.Verdict, $r.Name, $r.Detail) }
  }
  $t += ""
  $t += "PASS for key tests: 95% of the frames within the target and no frame of 200 ms or more. NOT MEASURED is not a pass."
  if (-not $isStick) { $t += "The emulator uses the PC's processor and graphics: it shows crashes and memory problems of a 1 GB device, not whether a real one stutters." }
  else { $t += "'weak-setting' is this stick with 'Weak device' on; it does not replace a device with 1 GB RAM." }
  Set-Content $summary $t
  Write-Host ""; $t | ForEach-Object { Write-Host $_ }
  State "finished, exit code $rc"
}
exit $rc
