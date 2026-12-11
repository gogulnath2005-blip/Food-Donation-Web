$ErrorActionPreference = "Stop"
$MavenVersion = "3.9.11"
$DistRoot = Join-Path $env:USERPROFILE ".m2\wrapper\dists\apache-maven-$MavenVersion-bin"
$MavenHome = Join-Path $DistRoot "apache-maven-$MavenVersion"
$ZipPath = Join-Path $DistRoot "apache-maven-$MavenVersion-bin.zip"

if (-not (Test-Path (Join-Path $MavenHome "bin\mvn.cmd"))) {
    New-Item -ItemType Directory -Force -Path $DistRoot | Out-Null
    if (-not (Test-Path $ZipPath)) {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Write-Host "Downloading Apache Maven $MavenVersion (first run only)..."
        Invoke-WebRequest -Uri "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MavenVersion/apache-maven-$MavenVersion-bin.zip" -OutFile $ZipPath
    }
    Write-Host "Extracting Maven..."
    Expand-Archive -LiteralPath $ZipPath -DestinationPath $DistRoot -Force
}
& (Join-Path $MavenHome "bin\mvn.cmd") @args
exit $LASTEXITCODE
