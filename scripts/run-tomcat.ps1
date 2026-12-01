param(
    [string]$CatalinaHome = "D:\mc_download\apache-tomcat-10.1.59\apache-tomcat-10.1.59",
    [string]$JdkHome = "D:\bellsoft-jdk17.0.12+10-windows-amd64\jdk-17.0.12",
    [string]$ContextPath = "petdiary"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$runtimeBase = Join-Path $projectRoot ".runtime\tomcat"

Write-Host "==> 构建 WAR" -ForegroundColor Cyan
Push-Location $projectRoot
try {
    & mvn -q clean package -DskipTests
    if ($LASTEXITCODE -ne 0) { throw "Maven 构建失败" }
} finally {
    Pop-Location
}

if (-not (Test-Path $CatalinaHome)) { throw "找不到 CATALINA_HOME：$CatalinaHome" }
if (-not (Test-Path $JdkHome)) { throw "找不到 JDK：$JdkHome" }

Write-Host "==> 准备独立 CATALINA_BASE：$runtimeBase" -ForegroundColor Cyan
foreach ($dir in @("conf", "logs", "temp", "webapps", "work")) {
    New-Item -ItemType Directory -Force (Join-Path $runtimeBase $dir) | Out-Null
}
Copy-Item (Join-Path $CatalinaHome "conf\*") (Join-Path $runtimeBase "conf") -Recurse -Force

$exploded = Join-Path $runtimeBase "webapps\$ContextPath"
if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
Copy-Item (Join-Path $projectRoot "target\$ContextPath.war") (Join-Path $runtimeBase "webapps\$ContextPath.war") -Force

Write-Host "==> 启动 Tomcat：http://localhost:8080/$ContextPath/" -ForegroundColor Green
$env:CATALINA_HOME = $CatalinaHome
$env:CATALINA_BASE = $runtimeBase
$env:JAVA_HOME = $JdkHome
& (Join-Path $CatalinaHome "bin\catalina.bat") run
