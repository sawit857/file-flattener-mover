@echo off
setlocal
set SCRIPT_DIR=%~dp0
for /f "delims=" %%F in ('dir /b "%SCRIPT_DIR%\..\target\file-flattener-mover-*-shaded.jar" 2^>nul') do set JAR=%%F
if "%JAR%"=="" (
  echo Jar not found. Build first: mvn -q -DskipTests package
  exit /b 1
)
java -jar "%SCRIPT_DIR%\..\target\%JAR%" %*
