@echo off
cd /d "%~dp0"
if not exist gradle-8.10.2\bin\gradle.bat (
  echo Downloading Gradle...
  curl -L -o gradle.zip https://services.gradle.org/distributions/gradle-8.10.2-bin.zip
  tar -xf gradle.zip
)
echo Building the mod, please wait 5-15 minutes. Do not close this window.
call gradle-8.10.2\bin\gradle.bat build > build-log.txt 2>&1
if errorlevel 1 (
  echo BUILD FAILED. Send build-log.txt
  notepad build-log.txt
) else (
  echo DONE. The jar is in build\libs
  explorer build\libs
)
pause
