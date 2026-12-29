@echo off
setlocal
cd /d "%~dp0"
set "JAR=target\SkyPatrol.jar"
if not exist "%JAR%" (
  call mvn -q package
  if errorlevel 1 goto fail
)
java -jar "%JAR%"
goto end
:fail
echo Build failed. Check JDK 21 and Maven 3.9.
:end
pause
