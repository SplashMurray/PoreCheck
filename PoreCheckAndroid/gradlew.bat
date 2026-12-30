@echo off
setlocal
set "APP_HOME=%~dp0"
set "WRAPPER_DIR=%APP_HOME%gradle\wrapper"
set "WRAPPER_JAR=%WRAPPER_DIR%\gradle-wrapper.jar"
set "WRAPPER_URL=https://github.com/gradle/gradle/raw/refs/tags/v8.13.0/gradle/wrapper/gradle-wrapper.jar"
set "WRAPPER_SHA256=81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f"

if not exist "%WRAPPER_JAR%" call :downloadWrapper
if errorlevel 1 exit /b 1

for /f "usebackq delims=" %%H in (`powershell -NoProfile -Command "(Get-FileHash -Algorithm SHA256 -LiteralPath '%WRAPPER_JAR%').Hash.ToLowerInvariant()"`) do set "ACTUAL_SHA256=%%H"
if /I not "%ACTUAL_SHA256%"=="%WRAPPER_SHA256%" (
    del /q "%WRAPPER_JAR%" >nul 2>&1
    call :downloadWrapper
    if errorlevel 1 exit /b 1
)

if defined JAVA_HOME (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_EXE=java.exe"
)

"%JAVA_EXE%" -version >nul 2>&1
if errorlevel 1 (
    echo.
    echo ERROR: Java was not found. Install JDK 17 and set JAVA_HOME. 1>&2
    exit /b 1
)

"%JAVA_EXE%" -Dfile.encoding=UTF-8 -Dorg.gradle.appname=gradlew -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%

:downloadWrapper
if not exist "%WRAPPER_DIR%" mkdir "%WRAPPER_DIR%"
echo Downloading verified Gradle wrapper bootstrap... 1>&2
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ProgressPreference='SilentlyContinue';" ^
  "Invoke-WebRequest -UseBasicParsing -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%';" ^
  "$hash=(Get-FileHash -Algorithm SHA256 -LiteralPath '%WRAPPER_JAR%').Hash.ToLowerInvariant();" ^
  "if ($hash -ne '%WRAPPER_SHA256%') { Remove-Item -Force '%WRAPPER_JAR%'; throw 'Gradle wrapper checksum verification failed.' }"
if errorlevel 1 (
    echo ERROR: Unable to download or verify the Gradle wrapper. 1>&2
    exit /b 1
)
exit /b 0
