$ErrorActionPreference = 'Stop'
$scriptDirectory = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaDirectory = Split-Path -Parent $scriptDirectory
$libDirectory = Join-Path $javaDirectory 'lib'
$target = Join-Path $libDirectory 'mysql-connector-j-26.10.0.jar'
$uri = 'https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar'

try {
    if (-not (Test-Path -LiteralPath $libDirectory)) {
        New-Item -ItemType Directory -Path $libDirectory -Force | Out-Null
    }
    Write-Host 'Downloading MySQL Connector/J 26.10.0 for MySQL Server 8.0+...'
    Write-Host 'Source: Maven Central (official MySQL Connector/J artifact)'
    Invoke-WebRequest -Uri $uri -OutFile $target -UseBasicParsing

    $file = Get-Item -LiteralPath $target
    if ($file.Length -lt 1000000) {
        Remove-Item -LiteralPath $target -Force -ErrorAction SilentlyContinue
        throw 'The downloaded JAR is unexpectedly small. Check your internet connection and try again.'
    }
    $stream = [System.IO.File]::OpenRead($target)
    try {
        $first = $stream.ReadByte()
        $second = $stream.ReadByte()
    } finally {
        $stream.Dispose()
    }
    if ($first -ne 80 -or $second -ne 75) {
        Remove-Item -LiteralPath $target -Force -ErrorAction SilentlyContinue
        throw 'The downloaded file is not a valid ZIP/JAR archive.'
    }
    Write-Host "Driver installed: $target" -ForegroundColor Green
    Write-Host 'You can now run scripts\run.bat.'
} catch {
    Write-Host "Driver download failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host 'Manual option: open https://dev.mysql.com/downloads/connector/j/, download Connector/J 26.10.0, extract the JAR, and copy it into JAVA\lib.'
    exit 1
}
