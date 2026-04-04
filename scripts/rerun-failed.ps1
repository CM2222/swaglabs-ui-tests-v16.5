$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$FailedScenariosFile = Join-Path $ProjectRoot 'target\failed-scenarios.txt'
$RerunProfile = 'rerun-failed'
$ForwardArgs = New-Object System.Collections.Generic.List[string]
foreach ($arg in $Args) {
    if ($arg -eq '--serial') {
        $RerunProfile = 'rerun-failed-serial'
    } else {
        $ForwardArgs.Add($arg)
    }
}
if ($env:RERUN_MODE -eq 'serial') {
    $RerunProfile = 'rerun-failed-serial'
}
if (-not (Test-Path $FailedScenariosFile)) {
    Write-Host "[ERROR] $FailedScenariosFile was not found. Run the suite once before rerunning failures."
    exit 1
}
$fileInfo = Get-Item $FailedScenariosFile
if ($fileInfo.Length -eq 0) {
    Write-Host "[INFO] $FailedScenariosFile is empty. There are no failed scenarios to rerun."
    exit 0
}
Push-Location $ProjectRoot
try {
    & .\mvnw.cmd verify "-P$RerunProfile" @ForwardArgs
} finally {
    Pop-Location
}
