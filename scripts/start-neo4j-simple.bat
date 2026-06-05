@echo off
set PROJECT_DIR=%~dp0..
set TOOLS_DIR=%PROJECT_DIR%\tools
set "JAVA_HOME=%TOOLS_DIR%\jdk\jdk-17.0.12+7"
set "NEO4J_HOME=%TOOLS_DIR%\neo4j\neo4j-community-5.26.26"
set "PATH=%JAVA_HOME%\bin;%PATH%"

:: Set initial password (first-time only)
"%NEO4J_HOME%\bin\neo4j-admin.bat" set-initial-password 123456 2>nul

:: Configure data directory
set CONF_FILE=%NEO4J_HOME%\conf\neo4j.conf
set DATA_DIR=%PROJECT_DIR:\=/%/neo4j-data/data
findstr /C:"dbms.directories.data" "%CONF_FILE%" >nul
if errorlevel 1 (
    echo dbms.directories.data=%DATA_DIR%>> "%CONF_FILE%"
    echo server.default_listen_address=127.0.0.1>> "%CONF_FILE%"
    echo server.http.port=7474>> "%CONF_FILE%"
    echo server.bolt.port=7687>> "%CONF_FILE%"
)

echo Starting Neo4j...
echo HTTP: http://localhost:7474
echo Bolt: localhost:7687

call "%NEO4J_HOME%\bin\neo4j.bat" console
