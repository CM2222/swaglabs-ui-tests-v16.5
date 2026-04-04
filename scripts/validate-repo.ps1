$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\lib\common.ps1"
Parse-CommonArgs $args
$ProjectRoot = Split-Path -Parent $PSScriptRoot

Note-Result 'Swag Labs UI Tests - Static repository validation'
Note-Result "Project root: $ProjectRoot"
Note-Result ''

$requiredFiles = @(
    'README.md',
    'docs\architecture.md',
    'docs\environment-strategy.md',
    'docs\ownership-and-support.md',
    'docs\onboarding-macos.md',
    'docs\onboarding-windows.md',
    'docs\running-tests.md',
    'docs\troubleshooting.md',
    'scripts\check-prereqs.ps1',
    'scripts\run-grid.ps1',
    'scripts\rerun-failed.ps1',
    '.vscode\tasks.json',
    '.vscode\launch.json'
)
foreach ($file in $requiredFiles) {
    $path = Join-Path $ProjectRoot $file
    if (Test-Path $path) {
        Info-Result "Found $file"
    } else {
        Fail-Result "Missing required file: $file"
    }
}

try {
    Get-Content (Join-Path $ProjectRoot '.vscode\tasks.json') -Raw | ConvertFrom-Json | Out-Null
    if (Test-Path (Join-Path $ProjectRoot '.vscode\launch.json')) {
        Get-Content (Join-Path $ProjectRoot '.vscode\launch.json') -Raw | ConvertFrom-Json | Out-Null
    }
    if (Test-Path (Join-Path $ProjectRoot '.devcontainer\devcontainer.json')) {
        Get-Content (Join-Path $ProjectRoot '.devcontainer\devcontainer.json') -Raw | ConvertFrom-Json | Out-Null
    }
    Info-Result 'JSON validation passed for VS Code and devcontainer files.'
} catch {
    Fail-Result 'JSON validation failed.'
}

if (Get-Command docker -ErrorAction SilentlyContinue) {
    try {
        & docker compose version *> $null
        foreach ($composeFile in @('docker\docker-compose-grid.yml', 'docker\docker-compose-standalone-browsers.yml')) {
            $composePath = Join-Path $ProjectRoot $composeFile
            try {
                & docker compose -f $composePath config -q *> $null
                Info-Result "Docker Compose validation passed: $composeFile"
            } catch {
                Warn-Result "Docker Compose validation failed or could not fully resolve: $composeFile"
            }
        }
    } catch {
        Info-Result "docker was found, but 'docker compose' is not available; skipping Compose validation."
    }
} else {
    Info-Result 'docker was not found; skipping Compose validation.'
}

Finish-Results
