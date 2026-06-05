$projectRoot = "D:\code\workbody\kg_agent\medical-agent-graph-rag"
$env:JAVA_HOME = "$projectRoot\tools\jdk\jdk-17.0.12+7"
$env:NEO4J_HOME = "$projectRoot\tools\neo4j\neo4j-community-5.26.26"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

Write-Host "Starting Neo4j in console mode..."
Write-Host "JAVA_HOME: $env:JAVA_HOME"
Write-Host "NEO4J_HOME: $env:NEO4J_HOME"

# Start Neo4j in console mode
& "$env:NEO4J_HOME\bin\neo4j.ps1" console
