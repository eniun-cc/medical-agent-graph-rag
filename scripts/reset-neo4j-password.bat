@echo off
set PROJECT_DIR=%~dp0..
set TOOLS_DIR=%PROJECT_DIR%\tools
set "JAVA_HOME=%TOOLS_DIR%\jdk\jdk-17.0.12+7"
set "NEO4J_HOME=%TOOLS_DIR%\neo4j\neo4j-community-5.26.26"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo === Setting Neo4j password to 123456 ===
"%NEO4J_HOME%\bin\neo4j-admin.bat" dbms set-initial-password 123456
if %ERRORLEVEL% equ 0 (
    echo SUCCESS: Password set to 123456
) else (
    echo FAILED: Try alternative command...
    "%NEO4J_HOME%\bin\neo4j-admin.bat" set-initial-password 123456
)
