$urls = @(
    @{ Name = 'JDK'; Url = 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' },
    @{ Name = 'MAVEN'; Url = 'https://archive.apache.org/dist/maven/maven-3/3.9.10/binaries/apache-maven-3.9.10-bin.zip' }
)
foreach ($entry in $urls) {
    try {
        $r = Invoke-WebRequest -Uri $entry.Url -Method Head -UseBasicParsing -TimeoutSec 30
        Write-Host "$($entry.Name)-HEAD: $($r.StatusCode)"
    } catch {
        Write-Host "$($entry.Name)-ERR: $($_.Exception.Message)"
    }
}