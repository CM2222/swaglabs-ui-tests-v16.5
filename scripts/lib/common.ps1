$script:ExitReady = 0
$script:ExitNotReady = 10
$script:ExitWarningsStrict = 20
$script:ExitValidationError = 30
$script:Warnings = 0
$script:Failures = 0
$script:StrictModeEnabled = $false
$script:JsonModeEnabled = $false
$script:CiModeEnabled = $false
$script:Items = New-Object System.Collections.Generic.List[Object]

function Add-ResultItem {
    param(
        [string]$Level,
        [string]$Code,
        [string]$Message
    )
    $script:Items.Add([pscustomobject]@{
        level = $Level
        code = $Code
        message = $Message
    }) | Out-Null
}

function Parse-CommonArgs {
    param([string[]]$ArgsToParse)
    foreach ($arg in $ArgsToParse) {
        switch ($arg) {
            '--json' { $script:JsonModeEnabled = $true }
            '--strict' { $script:StrictModeEnabled = $true }
            '--ci' { $script:CiModeEnabled = $true }
            default {
                Fail-Result "Unknown option: $arg"
            }
        }
    }
}

function Write-Display {
    param([string]$Message)
    if (-not $script:JsonModeEnabled) {
        Write-Host $Message
    }
}

function Info-Result {
    param([string]$Message)
    Add-ResultItem -Level 'info' -Code 'info' -Message $Message
    Write-Display "[INFO] $Message"
}

function Warn-Result {
    param([string]$Message)
    $script:Warnings++
    Add-ResultItem -Level 'warn' -Code 'warn' -Message $Message
    Write-Display "[WARN] $Message"
}

function Fail-Result {
    param([string]$Message)
    $script:Failures++
    Add-ResultItem -Level 'error' -Code 'error' -Message $Message
    Write-Display "[ERROR] $Message"
}

function Note-Result {
    param([string]$Message)
    Add-ResultItem -Level 'note' -Code 'note' -Message $Message
    Write-Display $Message
}

function Finish-Results {
    $result = 'READY'
    $exitCode = $script:ExitReady
    if ($script:Failures -gt 0) {
        $result = 'NOT_READY'
        $exitCode = $script:ExitNotReady
    } elseif ($script:Warnings -gt 0 -and $script:StrictModeEnabled) {
        $result = 'READY_WITH_WARNINGS'
        $exitCode = $script:ExitWarningsStrict
    } elseif ($script:Warnings -gt 0) {
        $result = 'READY_WITH_WARNINGS'
    }

    if ($script:JsonModeEnabled) {
        [pscustomobject]@{
            result = $result
            failures = $script:Failures
            warnings = $script:Warnings
            strict = $script:StrictModeEnabled
            ci = $script:CiModeEnabled
            items = $script:Items
        } | ConvertTo-Json -Depth 5
    } else {
        Write-Host ''
        Write-Host 'Validation summary'
        Write-Host '------------------'
        Write-Host "Errors  : $($script:Failures)"
        Write-Host "Warnings: $($script:Warnings)"
        Write-Host ''
        switch ($result) {
            'NOT_READY' {
                Write-Host 'Result: NOT READY'
                Write-Host 'Next step: fix the errors above, then run this script again.'
            }
            'READY_WITH_WARNINGS' {
                Write-Host 'Result: READY WITH WARNINGS'
                if ($script:StrictModeEnabled) {
                    Write-Host 'Strict mode is enabled, so warnings produce a non-zero exit code.'
                }
                Write-Host 'Next step: you can usually continue, but address the warnings that apply to your environment.'
            }
            default {
                Write-Host 'Result: READY'
                Write-Host 'Next step: continue with the recommended project command.'
            }
        }
    }

    exit $exitCode
}
