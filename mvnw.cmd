@echo off
rem Wrapper minimo: descarga Maven la primera vez y lo ejecuta. Solo requiere Java 17+.
setlocal
set "MVN_VERSION=3.9.9"
set "MVN_DIR=%USERPROFILE%\.m2\wrapper"
set "MVN_HOME=%MVN_DIR%\apache-maven-%MVN_VERSION%"
if exist "%MVN_HOME%\bin\mvn.cmd" goto run
echo Descargando Maven %MVN_VERSION%, solo la primera vez...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $d=$env:MVN_DIR; New-Item -ItemType Directory -Force $d | Out-Null; $z=Join-Path $d 'maven.zip'; $u='https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/'+$env:MVN_VERSION+'/apache-maven-'+$env:MVN_VERSION+'-bin.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive $z -DestinationPath $d -Force; Remove-Item $z"
if errorlevel 1 exit /b 1
:run
call "%MVN_HOME%\bin\mvn.cmd" %*
