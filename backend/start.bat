@echo off
title WebVoteHub - Spring Boot Backend
echo ================================
echo   Starting WebVoteHub Backend
echo ================================

set JAVA_HOME=C:\Java\jdk-25.0.2
set PATH=%JAVA_HOME%\bin;%PATH%

cd /d "%~dp0"
echo Starting the WebVoteHub Backend...
call .\mvnw.cmd spring-boot:run
pause
