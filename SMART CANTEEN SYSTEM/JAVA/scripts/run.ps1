$ErrorActionPreference = 'Stop'
$scriptDirectory = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaDirectory = Split-Path -Parent $scriptDirectory
Set-Location -LiteralPath $javaDirectory

function Get-ConnectorJars {
    return @(Get-ChildItem -LiteralPath (Join-Path $javaDirectory 'lib') -Filter '*.jar' -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match '(?i)mysql.*connector|connector.*mysql' })
}

function Invoke-DriverDownload {
    $downloader = Join-Path $scriptDirectory 'download-driver.ps1'
    Write-Host ''
    & powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File $downloader | ForEach-Object { Write-Host $_ }
    return [bool]($LASTEXITCODE -eq 0)
}

Write-Host ''
Write-Host '=============================================' -ForegroundColor Cyan
Write-Host '  SMART CANTEEN MANAGEMENT SYSTEM - LAUNCH' -ForegroundColor Cyan
Write-Host '=============================================' -ForegroundColor Cyan

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    Write-Host 'ERROR: javac was not found. Install a JDK (Java 8 or newer) and add its bin folder to PATH.' -ForegroundColor Red
    exit 1
}
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Host 'ERROR: java was not found. Install a JDK and add its bin folder to PATH.' -ForegroundColor Red
    exit 1
}
if (-not (Test-Path -LiteralPath (Join-Path $javaDirectory 'src\main\SmartCanteenApp.java'))) {
    Write-Host 'ERROR: src\main\SmartCanteenApp.java was not found. Make sure you extracted the complete project ZIP.' -ForegroundColor Red
    exit 1
}

$drivers = Get-ConnectorJars
if ($drivers.Count -eq 0) {
    $answer = Read-Host 'No MySQL Connector/J JAR found. Download the recommended driver (26.10.0) now? [Y/n]'
    if ([string]::IsNullOrWhiteSpace($answer) -or $answer.Trim().ToLowerInvariant() -eq 'y' -or $answer.Trim().ToLowerInvariant() -eq 'yes') {
        if (-not (Invoke-DriverDownload)) {
            Write-Host 'The driver could not be downloaded. Check internet access, or download it manually from https://dev.mysql.com/downloads/connector/j/ and copy the JAR into JAVA\lib.' -ForegroundColor Red
            exit 1
        }
        $drivers = Get-ConnectorJars
    } else {
        Write-Host 'Download a Connector/J JAR and put it in JAVA\lib, then run this script again.' -ForegroundColor Yellow
        exit 1
    }
}

# Connector/J 26.7 specifically documents support for Server 8.4+. Prompt to switch
# to 26.10.0 when this is the only installed driver; it supports MySQL Server 8.0+.
if ($drivers.Count -eq 1 -and $drivers[0].Name -match '26\.7\.0') {
    Write-Host 'Connector/J 26.7.0 is documented for MySQL Server 8.4+. Connector/J 26.10.0 is recommended for MySQL Server 8.0+.' -ForegroundColor Yellow
    $answer = Read-Host 'Download Connector/J 26.10.0 now? [Y/n]'
    if ([string]::IsNullOrWhiteSpace($answer) -or $answer.Trim().ToLowerInvariant() -eq 'y' -or $answer.Trim().ToLowerInvariant() -eq 'yes') {
        if (Invoke-DriverDownload) { $drivers = Get-ConnectorJars }
        else { Write-Host 'Could not download the newer driver; will try the existing JAR.' -ForegroundColor Yellow }
    }
}

$preferredNames = @(
    'mysql-connector-j-26.10.0.jar',
    'mysql-connector-j-9.7.0.jar',
    'mysql-connector-j-9.6.0.jar',
    'mysql-connector-j-9.5.0.jar',
    'mysql-connector-j-8.4.0.jar',
    'mysql-connector-j-8.0.33.jar',
    'mysql-connector-java-5.1.49.jar',
    'mysql-connector-j-26.7.0.jar'
)
$driver = $null
foreach ($preferredName in $preferredNames) {
    $match = $drivers | Where-Object { $_.Name -ieq $preferredName } | Select-Object -First 1
    if ($match) { $driver = $match; break }
}
if (-not $driver) { $driver = $drivers | Sort-Object Name | Select-Object -First 1 }
if ($drivers.Count -gt 1) {
    Write-Host "Multiple Connector/J JARs found. Using: $($driver.Name)" -ForegroundColor Yellow
    Write-Host 'Only one connector JAR is needed; the launcher deliberately selects one file.'
}
if ($driver.Name -match '26\.7\.0') {
    Write-Host 'WARNING: The current driver is documented for MySQL Server 8.4+. If you use MySQL Server 8.0 and the connection fails, install Connector/J 26.10.0.' -ForegroundColor Yellow
}

# Always rebuild. Sourcepath compilation handles spaces in the project folder path.
Write-Host ''
Write-Host 'Compiling Java source files...'
$outDirectory = Join-Path $javaDirectory 'out'
if (Test-Path -LiteralPath $outDirectory) { Remove-Item -LiteralPath $outDirectory -Recurse -Force }
New-Item -ItemType Directory -Path $outDirectory -Force | Out-Null
& javac -encoding UTF-8 -sourcepath 'src' -d 'out' 'src\main\SmartCanteenApp.java'
if ($LASTEXITCODE -ne 0) {
    Write-Host 'Compilation failed. Read the javac error above.' -ForegroundColor Red
    exit $LASTEXITCODE
}
Write-Host 'Compilation successful.' -ForegroundColor Green

Write-Host ''
Write-Host 'Database login. This is NOT the Smart Canteen console administrator login.' -ForegroundColor Cyan
$enteredUser = Read-Host 'MySQL database username [canteen_app] (press Enter for canteen_app)'
if ([string]::IsNullOrWhiteSpace($enteredUser)) { $dbUser = 'canteen_app' } else { $dbUser = $enteredUser.Trim() }
$securePassword = Read-Host -Prompt "MySQL password for database user '$dbUser' (input is hidden)" -AsSecureString
$pointer = [IntPtr]::Zero
$plainPassword = $null
try {
    $pointer = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $plainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
} finally {
    if ($pointer -ne [IntPtr]::Zero) { [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
    if ($securePassword) { $securePassword.Dispose() }
}
if ([string]::IsNullOrEmpty($plainPassword)) {
    Write-Host 'ERROR: The MySQL password was empty. Run the launcher again and enter the database account password.' -ForegroundColor Red
    exit 1
}

$env:CANTEEN_DB_USER = $dbUser
$env:CANTEEN_DB_PASSWORD = $plainPassword
$env:CANTEEN_DB_URL = 'jdbc:mysql://localhost:3306/smart_canteen?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=UTC'
$classPath = 'out;' + $driver.FullName
$appExitCode = 0
try {
    Write-Host ''
    Write-Host "Starting application with $($driver.Name)..." -ForegroundColor Cyan
    & java -cp $classPath 'main.SmartCanteenApp'
    $appExitCode = $LASTEXITCODE
} finally {
    Remove-Item Env:CANTEEN_DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:CANTEEN_DB_USER -ErrorAction SilentlyContinue
    Remove-Item Env:CANTEEN_DB_URL -ErrorAction SilentlyContinue
    $plainPassword = $null
}
exit $appExitCode
