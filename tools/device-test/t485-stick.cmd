@echo off
rem T-485: full performance test, part "stick", in a window of its own. Guide: docs/quality/full-perf-howto.md
rem Examples: t485-stick.cmd -StickIp <stick-ip>     (the address is needed only the first time)
start "IPVIO stick test" powershell -NoProfile -ExecutionPolicy Bypass -NoExit -File "%~dp0t485-full-perf.ps1" -Part stick %*
echo The test runs in its own window. State: %USERPROFILE%\ipvio-perf\latest-stick.txt
