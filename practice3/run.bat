@echo off
cd /d "%~dp0"
call gradlew.bat -q run --args="%*"