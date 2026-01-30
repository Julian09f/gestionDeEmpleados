# Maven Wrapper for PowerShell
# Downloads and caches Maven if not available

$ErrorActionPreference = "Stop"
$MAVEN_VERSION = "3.9.6"
$MAVEN_DOWNLOAD_URL = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"

# Auto-configure JAVA_HOME if missing
$knownJava = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
if (-not $env:JAVA_HOME -and (Test-Path $knownJava)) {
    $env:JAVA_HOME = $knownJava
    $env:Path = "$knownJava\bin;$env:Path"
    Write-Host "Auto-configured JAVA_HOME to $knownJava" -ForegroundColor Cyan
}

# User-level maven home
$MAVEN_USER_HOME = if ($env:MAVEN_USER_HOME) { $env:MAVEN_USER_HOME } else { "$env:USERPROFILE\.m2" }
$MAVEN_WRAPPER_HOME = "$MAVEN_USER_HOME\wrapper\dists\apache-maven-$MAVEN_VERSION"
$mvnCmd = "$MAVEN_WRAPPER_HOME\bin\mvn.cmd"

# Check if Maven is already installed
if (-not (Test-Path $mvnCmd)) {
    Write-Host "Maven not found, downloading Maven $MAVEN_VERSION..." -ForegroundColor Yellow
    
    # Create directory
    $null = New-Item -ItemType Directory -Path $MAVEN_WRAPPER_HOME -Force
    $zipFile = "$MAVEN_WRAPPER_HOME\apache-maven-$MAVEN_VERSION-bin.zip"
    
    # Download
    if (-not (Test-Path $zipFile)) {
        Write-Host "Downloading from $MAVEN_DOWNLOAD_URL..."
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri $MAVEN_DOWNLOAD_URL -OutFile $zipFile -UseBasicParsing
    }
    
    # Extract
    Write-Host "Extracting Maven..."
    $extractDir = "$MAVEN_WRAPPER_HOME\temp"
    if (Test-Path $extractDir) { Remove-Item -Recurse -Force $extractDir }
    Expand-Archive -Path $zipFile -DestinationPath $extractDir -Force
    
    # Move contents
    $extractedDir = Get-ChildItem -Path $extractDir -Directory | Select-Object -First 1
    Get-ChildItem -Path $extractedDir.FullName | ForEach-Object {
        Move-Item -Path $_.FullName -Destination $MAVEN_WRAPPER_HOME -Force
    }
    Remove-Item -Recurse -Force $extractDir
    
    Write-Host "Maven $MAVEN_VERSION installed successfully!" -ForegroundColor Green
}

# Run Maven with all arguments
Write-Host "Using Maven at: $mvnCmd" -ForegroundColor Cyan
& $mvnCmd $args
exit $LASTEXITCODE
