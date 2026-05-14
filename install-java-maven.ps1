$root = Join-Path $env:USERPROFILE 'Documents\BJWA\.tools'
New-Item -ItemType Directory -Force -Path $root | Out-Null

function Download-File($uri, $output) {
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        curl.exe -L -o $output $uri
    } else {
        Invoke-WebRequest -Uri $uri -OutFile $output -UseBasicParsing -MaximumRedirection 20
    }
}

$jdkZip = Join-Path $root 'temurin17.zip'
if (-not (Test-Path $jdkZip)) {
    Download-File 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' $jdkZip
}
Expand-Archive -Path $jdkZip -DestinationPath $root -Force
$jdkDir = Get-ChildItem $root -Directory | Where-Object { $_.Name -like 'jdk*' } | Select-Object -First 1
if ($jdkDir -and $jdkDir.Name -ne 'jdk17') {
    Remove-Item -LiteralPath (Join-Path $root 'jdk17') -Recurse -Force -ErrorAction SilentlyContinue
    Rename-Item -Path $jdkDir.FullName -NewName 'jdk17'
}
Remove-Item -Path $jdkZip -Force -ErrorAction SilentlyContinue

$mvnZip = Join-Path $root 'maven.zip'
if (-not (Test-Path $mvnZip)) {
    Download-File 'https://archive.apache.org/dist/maven/maven-3/3.9.10/binaries/apache-maven-3.9.10-bin.zip' $mvnZip
}
Expand-Archive -Path $mvnZip -DestinationPath $root -Force
$mvnDir = Get-ChildItem $root -Directory | Where-Object { $_.Name -like 'apache-maven*' } | Select-Object -First 1
if ($mvnDir -and $mvnDir.Name -ne 'maven') {
    Remove-Item -LiteralPath (Join-Path $root 'maven') -Recurse -Force -ErrorAction SilentlyContinue
    Rename-Item -Path $mvnDir.FullName -NewName 'maven'
}
Remove-Item -Path $mvnZip -Force -ErrorAction SilentlyContinue

$javaHome = Join-Path $root 'jdk17'
$mavenHome = Join-Path $root 'maven'
[Environment]::SetEnvironmentVariable('JAVA_HOME', $javaHome, 'User')
[Environment]::SetEnvironmentVariable('MAVEN_HOME', $mavenHome, 'User')
$userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
$add = "$javaHome\bin;$mavenHome\bin"
if ($userPath -notlike "*$javaHome*" -or $userPath -notlike "*$mavenHome*") {
    [Environment]::SetEnvironmentVariable('Path', ($userPath.TrimEnd(';') + ';' + $add).Trim(';'), 'User')
}
Write-Host "INSTALLED: $javaHome $mavenHome"
Write-Host "USER PATH: " ([Environment]::GetEnvironmentVariable('Path', 'User'))
