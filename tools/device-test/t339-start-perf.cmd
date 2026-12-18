@echo off
rem T-339: start timing (three cold starts) with the bench APK on the Fire TV stick, see t339-start-perf.ps1 and docs/quality/start-perf-howto.md.
rem Install the bench APK of the CI run first (artifact ipvio-stream-bench). Examples:
rem   t339-start-perf.cmd
rem   t339-start-perf.cmd -StickIp <stick-ip> -Runs 3
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0t339-start-perf.ps1" %*
set RC=%ERRORLEVEL%
echo.
echo t339 start timing finished, exit code %RC%
pause
exit /b %RC%
