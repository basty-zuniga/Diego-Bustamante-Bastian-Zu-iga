$studio = Get-Process studio64 -ErrorAction SilentlyContinue | Select-Object -First 1
if ($studio) {
    $root = Split-Path (Split-Path $studio.Path)
    if (Test-Path "$root\jbr\bin\java.exe") { $env:JAVA_HOME = "$root\jbr" }
}
$mvnDir = "$env:TEMP\apache-maven-3.9.9"
if (-not (Test-Path "$mvnDir\bin\mvn.cmd")) {
    Write-Host "Preparando Maven..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" -OutFile "$env:TEMP\maven.zip"
    Expand-Archive -Path "$env:TEMP\maven.zip" -DestinationPath "$env:TEMP" -Force
}
& "$mvnDir\bin\mvn.cmd" spring-boot:run