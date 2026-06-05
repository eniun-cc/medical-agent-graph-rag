@echo off
REM Medical Agent Graph RAG - Environment Setup

set PROJECT_DIR=%~dp0..
set TOOLS_DIR=%PROJECT_DIR%\tools

:: JDK
set "JAVA_HOME=%TOOLS_DIR%\jdk\jdk-17.0.12+7"
set "PATH=%JAVA_HOME%\bin;%PATH%"

:: Maven
set "MAVEN_HOME=%TOOLS_DIR%\maven\apache-maven-3.9.9"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

:: Local Maven repo (avoid polluting user home)
set "MAVEN_OPTS=-Dmaven.repo.local=%PROJECT_DIR%\.m2-repository"

:: Neo4j
set "NEO4J_HOME=%TOOLS_DIR%\neo4j\neo4j-community-5.26.26"

echo =============================================
echo  Environment Setup Complete
echo =============================================
echo  JAVA_HOME: %JAVA_HOME%
echo  MAVEN_HOME: %MAVEN_HOME%
echo  NEO4J_HOME: %NEO4J_HOME%
echo =============================================
