@echo off
setlocal
cd /d "%~dp0"
rem Set FINDIT_API if the server runs on another computer.
rem Example: set FINDIT_API=http://192.168.1.10:8080/api
cd findit-client
call mvn javafx:run
pause
