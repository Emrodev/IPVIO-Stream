@echo off
rem Takes the numbered screenshots for the website over adb; see website-shots.ps1. Examples:
rem   website-shots.cmd -Ip 192.168.1.50          (TV or stick over Wi-Fi)
rem   website-shots.cmd -Only 05,07               (only these numbers again)
rem   website-shots.cmd -Set phone                (phone connected by USB)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0website-shots.ps1" %*
set RC=%ERRORLEVEL%
echo.
pause
exit /b %RC%
