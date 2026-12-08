param(
    [string]$CatalinaHome = "D:\mc_download\apache-tomcat-10.1.59\apache-tomcat-10.1.59",
    [string]$JdkHome = "D:\bellsoft-jdk17.0.12+10-windows-amd64\jdk-17.0.12",
    [string]$ContextPath = "petdiary",
    [int]$Port = 8081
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

# 修改 HTTP Connector 端口（默认 8081，避免与本机 Docker/WSL 占用的 8080 冲突）
$serverXml = Join-Path $runtimeBase "conf\server.xml"
[xml]$serverConfig = Get-Content $serverXml -Raw
# 关闭端口容易与其他 Tomcat 实例冲突；脚本以前台 run 方式启动，不需要 shutdown 端口
$serverNode = $serverConfig.SelectSingleNode("/Server")
if ($serverNode) { $serverNode.SetAttribute("port", "-1") }
$connectors = $serverConfig.SelectNodes("//Connector[@port='8080']")
if ($connectors.Count -gt 0) {
    $connectors[0].SetAttribute("port", "$Port")
    # 开启静态资源压缩，减少 Three.js / CSS 等首屏传输体积
    $connectors[0].SetAttribute("compression", "on")
    $connectors[0].SetAttribute("compressionMinSize", "1024")
    $connectors[0].SetAttribute("compressibleMimeType", "text/html,text/plain,text/css,text/javascript,application/javascript,application/json,image/svg+xml")
    $serverConfig.Save($serverXml)
}

$exploded = Join-Path $runtimeBase "webapps\$ContextPath"
if (Test-Path $exploded) { Remove-Item $exploded -Recurse -Force }
Copy-Item (Join-Path $projectRoot "target\$ContextPath.war") (Join-Path $runtimeBase "webapps\$ContextPath.war") -Force

Write-Host "==> 启动 Tomcat：http://localhost:$Port/$ContextPath/" -ForegroundColor Green
$env:CATALINA_HOME = $CatalinaHome
$env:CATALINA_BASE = $runtimeBase
$env:JAVA_HOME = $JdkHome
& (Join-Path $CatalinaHome "bin\catalina.bat") run
