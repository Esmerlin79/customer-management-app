@REM Maven Wrapper script for Windows
@echo off

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_OPTS=-Xmx512m

if not exist "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" (
    echo Downloading Maven Wrapper...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar' -OutFile '%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar'"
)

java %MAVEN_OPTS% ^
    -classpath "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" ^
    org.apache.maven.wrapper.MavenWrapperMain %*
