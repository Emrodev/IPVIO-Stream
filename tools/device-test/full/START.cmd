@echo off
rem Double click: the full device test. "START.cmd -Resume" goes on after an abort.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1" %*
