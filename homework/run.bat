@echo off
cd /d "%~dp0"

if "%~1"=="" (
    set "CONFIG=examples/server.txt"
) else (
    set "CONFIG=%~1"
)

call gradlew.bat run --args="%CONFIG%"