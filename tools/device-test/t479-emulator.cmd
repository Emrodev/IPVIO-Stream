@echo off
rem T-479: full performance test, part "emulator", in a window of its own. Guide: docs/quality/full-perf-howto.md
rem Examples: t479-emulator.cmd
start "IPVIO emulator test" powershell -NoProfile -ExecutionPolicy Bypass -NoExit -File "%~dp0t479-full-perf.ps1" -Part emulator %*
echo The test runs in its own window. State: %USERPROFILE%\ipvio-perf\latest-emulator.txt
