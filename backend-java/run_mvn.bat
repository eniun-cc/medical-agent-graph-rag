@echo off
set JAVA_HOME=D:\code\workbody\kg_agent\medical-agent-graph-rag\tools\jdk\jdk-17.0.12+7
cd /d "D:\code\workbody\kg_agent\medical-agent-graph-rag\backend-java"
"D:\code\workbody\kg_agent\medical-agent-graph-rag\tools\maven\apache-maven-3.9.9\bin\mvn.cmd" compile -f pom.xml > compile_stdout.txt 2> compile_stderr.txt
echo EXIT_CODE=%ERRORLEVEL% >> compile_stdout.txt
