@echo off
rem Starts the automatic weak-device test (see weak1-autotest.ps1). Arguments are passed on, e.g.:
rem   weak1-autotest.cmd -Avd weak1
rem   weak1-autotest.cmd -Apk C:\path\app-debug.apk -NoEmulatorStart
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0weak1-autotest.ps1" %*
