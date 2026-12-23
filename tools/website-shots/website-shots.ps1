<#
 Screenshots of the app for the website, taken over adb. File names are the numbers the website import expects (01.png, 25a.png, m03.png).
 Automatic: the script opens the page itself. Guided: it says what to open with the remote, you press Enter on the PC.
 If a page cannot be opened automatically, that number becomes guided.

 Needs: adb (Android SDK platform-tools), the device connected, the app open-able with a playlist already set up, app language English.
 Default app is the test build (com.ipvio.stream.test); only test builds can open Home, the Sports Hub and a channel directly.
 It changes no setting and installs nothing. Existing pictures are kept: run it again to continue, or use -Only to redo numbers.
 Check every picture before you send it: no provider name, server address, login, MAC address, API key or active QR code.
#>
param(
  [ValidateSet("tv", "phone", "tablet")][string]$Set = "tv",
  [string]$Ip = "",            # connect over Wi-Fi first (port 5555 unless given)
  [string]$Serial = "",        # needed only when several devices are connected (see: adb devices)
  [string]$Package = "com.ipvio.stream.test",
  [string]$Only = "",          # for example 05,07,25a
  [string]$Out = "",           # default: website-shots next to the current folder
  [int]$Wait = 5,              # seconds a page gets to load its pictures
  [int]$Channel = 1,           # channel for number 05, counted from the top of the live list
  [switch]$AutoOnly            # skip the guided numbers
)
$ErrorActionPreference = "Continue"
$Act = "com.ipvio.stream.MainActivity"
$Remote = "/data/local/tmp/ipvio-shot"
function Die($m) { Write-Host "ERROR: $m" -ForegroundColor Red; exit 1 }
# Not named Adb: PowerShell ignores case, so it would call itself instead of adb.exe.
function Dev { $a = @($args); if ($script:Serial) { $a = @("-s", $script:Serial) + $a }; & adb $a 2>&1 | ForEach-Object { "$_" } }
function Key([string[]]$names) { foreach ($n in $names) { Dev shell input keyevent "KEYCODE_$n" | Out-Null; Start-Sleep -Milliseconds 500 } }
function Extra([string[]]$x) { $a = @("shell", "am", "start", "-n", "$Package/$Act", "--activity-single-top") + $x; $o = (Dev @a) -join " "; return ($o -notmatch "Error|Exception") }

# The centre of the element with exactly this name (screen reader name first, then text); the leftmost one, because the menu is there.
function Find([string]$name) {
  $local = [System.IO.Path]::GetTempFileName()
  try {
    Dev shell rm -f "$Remote.xml" | Out-Null
    Dev shell uiautomator dump "$Remote.xml" | Out-Null
    Dev pull "$Remote.xml" $local | Out-Null
    $doc = New-Object System.Xml.XmlDocument
    try { $doc.Load($local) } catch { return $null }   # no dump, for example while a video plays
    foreach ($attr in "content-desc", "text") {
      $hits = @($doc.SelectNodes("//node") | Where-Object { $_.GetAttribute($attr) -eq $name } | ForEach-Object {
        $m = [regex]::Match($_.GetAttribute("bounds"), '\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]')
        if ($m.Success) { New-Object PSObject -Property @{ X = [int](([int]$m.Groups[1].Value + [int]$m.Groups[3].Value) / 2); Y = [int](([int]$m.Groups[2].Value + [int]$m.Groups[4].Value) / 2) } }
      } | Sort-Object X, Y)
      if ($hits.Count) { return $hits[0] }
    }
    return $null
  } finally { Remove-Item $local -ErrorAction SilentlyContinue }
}
function Tap([string]$name) {
  $p = Find $name
  if (-not $p) { return $false }
  Dev shell input tap $p.X $p.Y | Out-Null
  Start-Sleep 1
  return $true
}
function GoHome {
  if ($IsTest) { if (-not (Extra @("--ez", "autotest_home", "true"))) { return $false } }
  else { if (-not (Tap "Home")) { return $false } }
  Start-Sleep 2
  return $true
}
function Menu([string]$name) { if (-not (GoHome)) { return $false }; return (Tap $name) }
function SettingsPage([string]$name) { if (-not (Menu "Settings")) { return $false }; Start-Sleep 2; return (Tap $name) }

function Shot([string]$nr) {
  $file = Join-Path $Out "$nr.png"
  $tmp = Join-Path $Out "$nr.tmp"
  Dev shell rm -f "$Remote.png" | Out-Null
  Dev shell screencap -p "$Remote.png" | Out-Null
  Dev pull "$Remote.png" $tmp | Out-Null
  Dev shell rm -f "$Remote.png" | Out-Null
  $ok = $false
  if (Test-Path $tmp) {
    $b = [System.IO.File]::ReadAllBytes($tmp)
    if ($b.Length -gt 24 -and $b[0] -eq 0x89 -and $b[1] -eq 0x50) {
      $w = $b[18] * 256 + $b[19]; $h = $b[22] * 256 + $b[23]
      Move-Item $tmp $file -Force
      Write-Host "  saved $nr.png ($w x $h)" -ForegroundColor Green
      if ($Set -eq "tv" -and [math]::Abs($w / $h - 16 / 9) -gt 0.01) { Write-Host "  note: not 16:9, the website expects 1920 x 1080" -ForegroundColor Yellow }
      if ($b.Length -lt 30000) { Write-Host "  note: very small file, the picture may be black" -ForegroundColor Yellow }
      $ok = $true
    }
  }
  if (Test-Path $tmp) { Remove-Item $tmp }
  if (-not $ok) { Write-Host "  no picture received from the device" -ForegroundColor Red }
  return $ok
}

# Number, what to open (guided text), and for automatic numbers the way there.
$Video = "Some devices leave the video black in screenshots: look at the picture; if it is black, use an emulator."
$All = @{
  tv = @(
    @("01", "Home, top of the page", { GoHome }),
    @("02", "Home, scrolled down to the rows", { if (GoHome) { Key @("DPAD_DOWN", "DPAD_DOWN", "DPAD_DOWN"); $true } else { $false } }),
    @("03", "Live TV with the channel list", { Menu "Live TV" }),
    @("04", "TV guide with several channels", $null),
    @("05", "Live channel playing, press OK so that the control bar shows. $Video", { if ($IsTest -and (GoHome) -and (Extra @("--ei", "autotest_open", "$Channel"))) { Start-Sleep 8; Key @("DPAD_CENTER"); $script:Quick = $true; $true } else { $false } }),
    @("06", "Movies, categories with posters", $null),
    @("07", "Page of one movie", $null),
    @("08", "Series", { Menu "Series" }),
    @("09", "Page of one series with the episode list", $null),
    @("10", "Search with some results", $null),
    @("11", "Settings overview", { Menu "Settings" }),
    @("12", "Discover: the mood question", $null),
    @("13", "Discover: a suggested title", $null),
    @("14", "Home, scrolled to rows of smart categories", $null),
    @("15", "Anime hub", { Menu "Anime" }),
    @("16", "Sports Hub, overview", { if ($IsTest) { if (GoHome) { Extra @("--ez", "autotest_sport", "true") } else { $false } } else { Menu "Sports" } }),
    @("17", "Sports Hub: page of one game, or a table", $null),
    @("18", "Boomer Mode (switch it on in the settings, switch it off again afterwards)", $null),
    @("19", "Downloads: best with one running and one finished", { Menu "Downloads" }),
    @("20", "Settings > API keys. The fields must be EMPTY or hidden, no key may be readable", $null),
    @("21", "Movie playing with the control bar. $Video", $null),
    @("22", "Player: Search subtitles online, with results", $null),
    @("23", "Multi view with several channels. $Video", $null),
    @("24", "Settings > Design and color", { SettingsPage "Design and color" }),
    @("25a", "Home in another style (Settings > Design and color > Style)", $null),
    @("25b", "Home in a second other style", $null),
    @("25c", "Home in a third other style", $null),
    @("30", "Movies in the cinema view", $null),
    @("26", "Profile choice: Who's watching?", $null))
  phone = @(
    @("27", "Phone browser: remote control page of the TV", $null),
    @("28", "Phone browser: search page with results", $null),
    @("29", "Phone browser: Setup page", $null),
    @("m01", "App on the phone, landscape: Home", $null),
    @("m02", "App on the phone, landscape: page of one movie", $null),
    @("m03", "App on the phone, landscape: player with controls", $null),
    @("m04", "App on the phone, upright: Home", $null))
  tablet = @(
    @("m05", "App on the tablet: Home", $null),
    @("m06", "App on the tablet: Sports Hub with a game open", $null))
}

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { Die "adb not found. Install the Android SDK platform-tools and add them to PATH." }
if ($Ip) {
  if ($Ip -notmatch ":") { $Ip = "${Ip}:5555" }
  & adb connect $Ip 2>&1 | Out-Null; Start-Sleep 2
  if (-not $Serial) { $Serial = $Ip }
}
if (-not $Serial) {
  $dev = @(& adb devices 2>&1 | ForEach-Object { "$_" } | Where-Object { $_ -match "^(\S+)\s+device$" } | ForEach-Object { ($_ -split "\s+")[0] })
  if ($dev.Count -eq 0) { Die "no device connected. TV: use -Ip <address of the TV> with ADB debugging on. Phone: USB with USB debugging on." }
  if ($dev.Count -gt 1) { Die "several devices connected, choose one with -Serial: $($dev -join ', ')" }
  $Serial = $dev[0]
}
if (((Dev get-state) -join "").Trim() -ne "device") { Die "$Serial does not answer. Confirm the debugging question on its screen and try again." }
if (@(Dev shell pm list packages $Package | Where-Object { $_.Trim() -eq "package:$Package" }).Count -eq 0) { Die "$Package is not installed on $Serial. Install a test build, or use -Package com.ipvio.stream." }
$IsTest = $Package -like "*.test"
if (-not $Out) { $Out = Join-Path (Get-Location) "website-shots" }
New-Item -ItemType Directory -Force $Out | Out-Null
$Out = (Resolve-Path $Out).Path

$list = @($All[$Set])
if ($Only) {
  $want = @($Only -split "[,\s]+" | Where-Object { $_ })
  $unknown = @($want | Where-Object { $n = $_; -not ($list | Where-Object { $_[0] -eq $n }) })
  if ($unknown.Count) { Die "unknown number for -Set ${Set}: $($unknown -join ', ')" }
  $list = @($list | Where-Object { $want -contains $_[0] })
} else {
  $list = @($list | Where-Object { -not (Test-Path (Join-Path $Out "$($_[0]).png")) })
}
if ($list.Count -eq 0) { Write-Host "Nothing to do: all pictures are in $Out. Use -Only to redo numbers."; exit 0 }

Write-Host "Device $Serial, app $Package, pictures go to $Out"
if ($Set -eq "tv") {
  Extra @() | Out-Null
  Start-Sleep 8
  if ((Find "Einstellungen") -and -not (Find "Settings")) { Die "the app is in German. Switch it to English first (Einstellungen > Sprache)." }
}
$guided = @(); $done = 0
foreach ($s in $list) {
  if (-not $s[2]) { $guided += ,$s; continue }
  Write-Host "$($s[0])  $($s[1])"
  $script:Quick = $false
  $open = @(& $s[2])[-1]
  if ($open -ne $true) { Write-Host "  could not open it automatically, comes later as a guided picture" -ForegroundColor Yellow; $guided += ,$s; continue }
  if ($script:Quick) { Start-Sleep 1 } else { Start-Sleep $Wait }   # the player hides its bar after a few seconds
  if (Shot $s[0]) { $done++ } else { $guided += ,$s }
  if ($s[0] -eq "05") { Key @("BACK", "BACK") }
}
$left = @()
if ($guided.Count -and -not $AutoOnly) {
  Write-Host ""
  Write-Host "Guided pictures: open the page on the device, then press Enter here. s = skip, q = stop."
  :outer foreach ($s in $guided) {
    while ($true) {
      Write-Host ""
      $a = Read-Host "$($s[0])  $($s[1])"
      if ($a -eq "q") { break outer }
      if ($a -eq "s") { break }
      if (Shot $s[0]) {
        $done++
        $a = Read-Host "  Enter = next, r = take it again"
        if ($a -eq "r") { $done--; continue }
        break
      }
    }
  }
}
Dev shell rm -f "$Remote.xml" | Out-Null
$left = @($All[$Set] | Where-Object { -not (Test-Path (Join-Path $Out "$($_[0]).png")) } | ForEach-Object { $_[0] })
$png = @(Get-ChildItem $Out -Filter *.png)
if ($png.Count) { Compress-Archive -Path ($png | ForEach-Object { $_.FullName }) -DestinationPath (Join-Path $Out "website-shots.zip") -Force }
Write-Host ""
Write-Host "$done new pictures. All pictures: $(Join-Path $Out 'website-shots.zip')"
if ($left.Count) { Write-Host "Still missing for -Set ${Set}: $($left -join ', ')" }
Write-Host "Look at every picture before you send it: no provider name, address, login, MAC address, API key or QR code." -ForegroundColor Yellow
