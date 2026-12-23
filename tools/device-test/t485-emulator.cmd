@echo off
rem T-485: full performance test, part "emulator", in a window of its own. Guide: docs/quality/full-perf-howto.md
rem Examples: t485-emulator.cmd
start "IPVIO emulator test" powershell -NoProfile -ExecutionPolicy Bypass -NoExit -File "%~dp0t485-full-perf.ps1" -Part emulator %*
echo The test runs in its own window. State: %USERPROFILE%\ipvio-perf\latest-emulator.txt
