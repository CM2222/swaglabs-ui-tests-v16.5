$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$Browser = if ($env:GRID_BROWSER) { $env:GRID_BROWSER } elseif ($env:BROWSER) { $env:BROWSER } else { 'firefox' }
$GridUrl = if ($env:GRID_URL) { $env:GRID_URL } else { 'http://localhost:4444' }
$Threads = if ($env:GRID_THREADS) { $env:GRID_THREADS } else { '2' }
$WaitForGrid = if ($env:WAIT_FOR_GRID) { $env:WAIT_FOR_GRID } else { '1' }
$GridWaitSeconds = if ($env:GRID_WAIT_SECONDS) { [int]$env:GRID_WAIT_SECONDS } else { 30 }

function Wait-ForGrid {
    if ($WaitForGrid -eq '0') {
        Write-Host '[INFO] Skipping Grid readiness wait because WAIT_FOR_GRID=0'
        return
    }

    $statusUrl = "$GridUrl/status"
    Write-Host "[INFO] Waiting for Selenium Grid readiness at $statusUrl (timeout ${GridWaitSeconds}s)"
    $deadline = (Get-Date).AddSeconds($GridWaitSeconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $response = Invoke-RestMethod -Uri $statusUrl -Method Get -TimeoutSec 5
            if ($null -ne $response.value -and $response.value.ready -eq $true) {
                Write-Host '[INFO] Selenium Grid reported ready.'
                return
            }
        } catch {
            Start-Sleep -Seconds 1
            continue
        }
        Start-Sleep -Seconds 1
    }

    Write-Host "[WARN] Grid readiness check timed out after ${GridWaitSeconds}s. Continuing with the Maven launch."
}

Push-Location $ProjectRoot
try {
    Wait-ForGrid
    & .\mvnw.cmd clean verify -Pgrid "-Dbrowser=$Browser" "-Dgrid.url=$GridUrl" "-Dthreads=$Threads" @Args
} finally {
    Pop-Location
}
