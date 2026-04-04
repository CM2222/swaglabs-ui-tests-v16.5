$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\lib\common.ps1"
Parse-CommonArgs $args

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$WrapperBat = Join-Path $ProjectRoot 'mvnw.cmd'
$WrapperProps = Join-Path $ProjectRoot '.mvn\wrapper\maven-wrapper.properties'
$MavenDistUrl = $null
$MavenDistSha256 = $null
$MavenDistSha512 = $null
$SeleniumCachePath = if ($env:SE_CACHE_PATH) { $env:SE_CACHE_PATH } else { Join-Path $HOME '.cache/selenium' }
$ChromeForTestingUrl = 'https://googlechromelabs.github.io/chrome-for-testing/known-good-versions-with-downloads.json'

function Get-JavaMajorVersion {
    $versionLine = & java -version 2>&1 | Select-Object -First 1
    if ($versionLine -match '"(?<version>[^"]+)"') {
        $version = $Matches.version
        if ($version.StartsWith('1.')) {
            return [int]($version.Split('.')[1])
        }
        return [int]($version.Split('.')[0])
    }
    return $null
}

function Get-WrapperProperty {
    param([string]$PropertyName)

    if (-not (Test-Path $WrapperProps)) {
        return $null
    }

    $line = Get-Content $WrapperProps | Where-Object { $_ -like "$PropertyName=*" } | Select-Object -First 1
    if (-not $line) {
        return $null
    }

    return $line.Substring($PropertyName.Length + 1)
}

Note-Result 'Swag Labs UI Tests - Local prerequisite validation'
Note-Result "Project root: $ProjectRoot"
Note-Result 'This script validates readiness. It does not install or modify tools.'
Note-Result ''

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Fail-Result "Java was not found on PATH. Install JDK 17+ and ensure 'java' is available in your terminal."
} else {
    $javaLine = & java -version 2>&1 | Select-Object -First 1
    Info-Result "Detected Java: $javaLine"
    $javaMajor = Get-JavaMajorVersion
    if ($null -eq $javaMajor) {
        Warn-Result 'Could not confidently parse the Java major version. The project expects JDK 17+.'
    } elseif ($javaMajor -lt 17) {
        Fail-Result "Detected Java $javaMajor. This project requires JDK 17 or above."
    }
    if ($env:JAVA_HOME) {
        Info-Result "JAVA_HOME is set to: $($env:JAVA_HOME)"
    } else {
        Warn-Result 'JAVA_HOME is not set. Maven Wrapper may still work if java is on PATH, but setting JAVA_HOME is recommended.'
    }
}

if (Get-Command git -ErrorAction SilentlyContinue) {
    Info-Result ((git --version | Select-Object -First 1))
} else {
    Warn-Result 'Git was not found on PATH. It is not required to run tests locally, but is recommended for normal team workflows.'
}

if (Test-Path $WrapperBat) {
    Info-Result 'Maven Wrapper batch file is present.'
} else {
    Fail-Result "Wrapper script 'mvnw.cmd' is missing from the project root."
}

if (Test-Path $WrapperProps) {
    Info-Result 'Wrapper properties file is present.'
    $MavenDistUrl = Get-WrapperProperty -PropertyName 'distributionUrl'
    $MavenDistSha256 = Get-WrapperProperty -PropertyName 'distributionSha256Sum'
    $MavenDistSha512 = Get-WrapperProperty -PropertyName 'distributionSha512Sum'

    if ($MavenDistUrl) {
        Info-Result "Wrapper Maven distribution: $MavenDistUrl"
    } else {
        Warn-Result 'Could not read the wrapper distributionUrl. Wrapper bootstrap may not behave as expected.'
    }

    if ($MavenDistSha256) {
        Info-Result 'Wrapper distribution SHA-256 checksum is configured.'
    } elseif ($MavenDistSha512) {
        Info-Result 'Wrapper distribution SHA-512 checksum is configured.'
    } else {
        Warn-Result 'No wrapper distribution checksum is configured. First-time Maven bootstrap has less integrity protection than recommended.'
    }

    if ($env:MVNW_REPOURL) {
        Info-Result "MVNW_REPOURL is set. Wrapper downloads will be routed through: $($env:MVNW_REPOURL)"
    } else {
        Info-Result 'MVNW_REPOURL is not set. Wrapper will use the distributionUrl declared in maven-wrapper.properties.'
    }
} else {
    Fail-Result "Wrapper properties file '.mvn/wrapper/maven-wrapper.properties' is missing."
}

if (Test-Path (Join-Path $env:USERPROFILE '.m2\wrapper\dists')) {
    Info-Result "Wrapper cache directory exists at $env:USERPROFILE\.m2\wrapper\dists"
} else {
    Warn-Result 'Wrapper cache directory does not exist yet. That is normal on a first-time run.'
}

if ($MavenDistSha256 -or $MavenDistSha512) {
    if (Get-Command Get-FileHash -ErrorAction SilentlyContinue) {
        Info-Result 'Checksum tooling detected for wrapper integrity verification.'
    } else {
        Fail-Result 'Checksum verification is configured, but Get-FileHash is unavailable in this PowerShell session.'
    }
}

$browserCandidates = @(
    'C:\Program Files\Google\Chrome\Application\chrome.exe',
    'C:\Program Files (x86)\Google\Chrome\Application\chrome.exe',
    'C:\Program Files\Mozilla Firefox\firefox.exe',
    'C:\Program Files\Microsoft\Edge\Application\msedge.exe',
    'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
)
$foundBrowser = $false
foreach ($candidate in $browserCandidates) {
    if (Test-Path $candidate) {
        Info-Result "Browser detected: $candidate"
        $foundBrowser = $true
    }
}
if (-not $foundBrowser) {
    Warn-Result 'No supported browser was detected automatically. Local UI execution may fail until Chrome, Firefox, or Edge is installed.'
}

Info-Result "Selenium Manager cache path: $SeleniumCachePath"
if (Test-Path $SeleniumCachePath) {
    Info-Result 'Selenium Manager cache directory exists. Cached drivers and browser metadata may already be available.'
} else {
    Warn-Result 'Selenium Manager cache directory does not exist yet. On the first local browser run, Selenium may need outbound access to vendor endpoints to resolve and download drivers.'
}

if ($env:SE_OFFLINE -eq 'true') {
    if (Test-Path $SeleniumCachePath) {
        Warn-Result 'SE_OFFLINE=true is set. Selenium Manager will avoid network requests, so local runs depend on the required driver already being cached.'
    } else {
        Fail-Result 'SE_OFFLINE=true is set but no Selenium Manager cache directory exists yet. The first browser session is likely to fail offline.'
    }
} else {
    Info-Result 'SE_OFFLINE is not forcing offline mode. First-run driver resolution can use the network when needed.'
}

if ($MavenDistUrl) {
    try {
        Invoke-WebRequest -Uri $MavenDistUrl -Method Head -TimeoutSec 5 | Out-Null
        Info-Result 'Network check succeeded for wrapper Maven download URL.'
    } catch {
        Warn-Result 'Could not reach the wrapper Maven distribution URL right now. First-time wrapper bootstrap may fail on restricted or offline networks.'
    }
}

try {
    Invoke-WebRequest -Uri $ChromeForTestingUrl -Method Head -TimeoutSec 5 | Out-Null
    Info-Result 'Network check succeeded for the Chrome for Testing metadata endpoint used by Selenium Manager for Chrome-family resolution.'
} catch {
    Warn-Result 'Could not reach the Chrome for Testing metadata endpoint right now. Chrome/Edge first-run driver resolution may fail on restricted networks.'
}

if (Get-Command docker -ErrorAction SilentlyContinue) {
    Info-Result 'Docker CLI detected. Grid execution is possible if Docker Desktop is running.'
    try {
        docker info *> $null
        Info-Result 'Docker daemon is reachable.'
    } catch {
        Warn-Result 'Docker CLI exists but the daemon is not reachable right now. Grid scripts will fail until Docker Desktop is running.'
    }
} else {
    Warn-Result 'Docker was not detected. That is fine for local browser runs, but Grid execution will not be available.'
}

if ((Test-Path $WrapperBat) -and $script:Failures -eq 0) {
    Info-Result "Running '.\mvnw.cmd -version' to validate wrapper startup..."
    Push-Location $ProjectRoot
    try {
        & .\mvnw.cmd -version
        Info-Result 'Maven Wrapper started successfully.'
    } catch {
        Fail-Result 'Maven Wrapper did not start successfully. Common causes: missing Java, blocked network, corporate proxy/certificate issues, checksum mismatch, or incompatible shell tooling.'
    } finally {
        Pop-Location
    }
}

Finish-Results
