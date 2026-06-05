@echo off
REM Start Neo4j database (run setup-env.bat first)

call %~dp0setup-env.bat

set NEO4J_CONF=%NEO4J_HOME%\conf

:: Configure data directory pointing to project
if not exist "%NEO4J_CONF%\neo4j.conf.bak" (
    copy "%NEO4J_CONF%\neo4j.conf" "%NEO4J_CONF%\neo4j.conf.bak"
    echo dbms.directories.data=../../../../neo4j-data/data >> "%NEO4J_CONF%\neo4j.conf"
    echo server.default_listen_address=127.0.0.1 >> "%NEO4J_CONF%\neo4j.conf"
    echo server.http.port=7474 >> "%NEO4J_CONF%\neo4j.conf"
    echo server.bolt.port=7687 >> "%NEO4J_CONF%\neo4j.conf"
    echo dbms.security.auth_enabled=true >> "%NEO4J_CONF%\neo4j.conf"
)

echo =============================================
echo  Starting Neo4j Database
echo  HTTP: http://localhost:7474
echo  Bolt: localhost:7687
echo =============================================

call "%NEO4J_HOME%\bin\neo4j.bat" console
