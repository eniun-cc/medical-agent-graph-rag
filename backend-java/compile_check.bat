@echo off
set JAVA_HOME=D:\code\workbody\kg_agent\medical-agent-graph-rag\tools\jdk\jdk-17.0.12+7
set MAVEN_HOME=D:\code\workbody\kg_agent\medical-agent-graph-rag\tools\maven\apache-maven-3.9.9
echo Starting mvn compile... > compile_result.log
echo JAVA_HOME=%JAVA_HOME% >> compile_result.log
%JAVA_HOME%\bin\java -version >> compile_result.log 2>&1
"D:\code\workbody\kg_agent\medical-agent-graph-rag\tools\maven\apache-maven-3.9.9\bin\mvn.cmd" clean compile -f "D:\code\workbody\kg_agent\medical-agent-graph-rag\backend-java\pom.xml" >> compile_result.log 2>&1
set MVN_EXIT=%ERRORLEVEL%
echo Maven exit code: %MVN_EXIT% >> compile_result.log
echo Done. >> compile_result.log
exit /b %MVN_EXIT%
