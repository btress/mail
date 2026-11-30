@echo off

title MAIL SERVER

cd /d "%~dp0"

echo ========================================
echo          MAIL SERVER SYSTEM
echo ========================================
echo.

mvn compile exec:java "-Dexec.mainClass=com.mailserver.Main"

pause