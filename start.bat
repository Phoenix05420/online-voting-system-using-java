@echo off
title WebVoteHub - OVS
echo ================================
echo   Starting Online Voting System
echo ================================

echo.
echo [1/2] Starting Spring Boot Backend...
cd /d "%~dp0backend"
start "WebVoteHub Backend" cmd /c "start.bat"

echo.
echo [2/2] Waiting for Backend to initialize and opening Frontend...
timeout /t 15 /nobreak >nul

start "" "%~dp0frontend\index.html"
