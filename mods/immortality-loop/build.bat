@echo off
setlocal

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java 25 or newer is required.
  pause
  exit /b 1
)

java -version 2>&1 | findstr /C:"25." /C:"26." >nul
if errorlevel 1 (
  echo [ERROR] Minecraft 26.3 modding requires JDK 25 or newer.
  pause
  exit /b 1
)

set GRADLE_VERSION=9.9.3
set GRADLE_HOME_LOCAL=%CD%\.tools\gradle-%GRADLE_VERSION%
set GRADLE_EXE=%GRADLE_HOME_LOCAL%\bin\gradle.bat

if not exist "%GRADLE_EXE%" (
  if not exist ".tools" mkdir ".tools"
  echo Downloading Gradle %GRADLE_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '.tools\gradle.zip'; Expand-Archive -Path '.tools\gradle.zip' -DestinationPath '.tools' -Force; Remove-Item '.tools\gradle.zip'"
  if errorlevel 1 (
    echo [ERROR] Could not download Gradle.
    pause
    exit /b 1
  )
)

call "%GRADLE_EXE%" --no-daemon clean build
if errorlevel 1 (
  echo [ERROR] Build failed.
  pause
  exit /b 1
)

echo BUILD COMPLETE
echo JAR: %CD%\build\libs\immortality-loop-1.0.0.jar
pause
