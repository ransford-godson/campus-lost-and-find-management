@echo off
setlocal
cd /d "%~dp0"
echo Configure DB_URL, DB_USER, DB_PASSWORD and JWT_SECRET before running.
cd findit-server
call mvn spring-boot:run
pause
