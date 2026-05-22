@echo off
setlocal EnableDelayedExpansion

set WRAPPER_DIR=%~dp0.mvn\wrapper
set WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar
set WRAPPER_PROPERTIES=%WRAPPER_DIR%\maven-wrapper.properties

if not exist "%WRAPPER_JAR%" (
    if not exist "%WRAPPER_PROPERTIES%" (
        echo Maven Wrapper properties file not found: %WRAPPER_PROPERTIES%
        exit /b 1
    )

    for /f "tokens=1,* delims==" %%A in ('findstr /b "wrapperUrl=" "%WRAPPER_PROPERTIES%"') do set WRAPPER_URL=%%B

    if "!WRAPPER_URL!"=="" (
        echo wrapperUrl not found in %WRAPPER_PROPERTIES%
        exit /b 1
    )

    echo Downloading Maven Wrapper from !WRAPPER_URL!
    powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; New-Item -ItemType Directory -Force -Path '%WRAPPER_DIR%' | Out-Null; Invoke-WebRequest -Uri '!WRAPPER_URL!' -OutFile '%WRAPPER_JAR%'"
    if errorlevel 1 (
        echo Failed to download Maven Wrapper.
        exit /b 1
    )
)

java -Dmaven.multiModuleProjectDirectory="%~dp0." -classpath "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
