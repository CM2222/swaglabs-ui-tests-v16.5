@echo off
setlocal ENABLEDELAYEDEXPANSION
set "BASE_DIR=%~dp0"
set "PROPS_FILE=%BASE_DIR%.mvn\wrapper\maven-wrapper.properties"
set "MAVEN_CENTRAL_REPO=https://repo.maven.apache.org/maven2"
if not exist "%PROPS_FILE%" (
  echo [ERROR] Missing %PROPS_FILE%
  exit /b 1
)

for /f "tokens=1,* delims==" %%A in ('findstr /b "distributionUrl=" "%PROPS_FILE%"') do set "DISTRIBUTION_URL=%%B"
for /f "tokens=1,* delims==" %%A in ('findstr /b "distributionSha256Sum=" "%PROPS_FILE%"') do set "DISTRIBUTION_SHA256=%%B"
for /f "tokens=1,* delims==" %%A in ('findstr /b "distributionSha512Sum=" "%PROPS_FILE%"') do set "DISTRIBUTION_SHA512=%%B"
if "%DISTRIBUTION_URL%"=="" (
  echo [ERROR] distributionUrl not found in %PROPS_FILE%
  exit /b 1
)

if not "%MVNW_REPOURL%"=="" (
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$repoRoot = '%MVNW_REPOURL%'.TrimEnd('/'); $url = '%DISTRIBUTION_URL%'; if ($url.StartsWith('%MAVEN_CENTRAL_REPO%/')) { $suffix = $url.Substring('%MAVEN_CENTRAL_REPO%'.Length); Write-Output ($repoRoot + $suffix) } elseif ($url -match '/maven2(?<suffix>/.*)$') { Write-Output ($repoRoot + $Matches['suffix']) } else { Write-Output $url }" > "%TEMP%\mvnw-rewrite-url.txt"
  if errorlevel 1 exit /b 1
  set /p DISTRIBUTION_URL=<"%TEMP%\mvnw-rewrite-url.txt"
  del "%TEMP%\mvnw-rewrite-url.txt" >nul 2>&1
)

for %%F in ("%DISTRIBUTION_URL%") do set "ZIP_NAME=%%~nxF"
set "MAVEN_DIR_NAME=%ZIP_NAME:-bin.zip=%"
if "%MAVEN_USER_HOME%"=="" set "MAVEN_USER_HOME=%USERPROFILE%\.m2"
set "CACHE_DIR=%MAVEN_USER_HOME%\wrapper\dists\%MAVEN_DIR_NAME%"
set "MAVEN_HOME=%CACHE_DIR%\%MAVEN_DIR_NAME%"
set "MVN_BIN=%MAVEN_HOME%\bin\mvn.cmd"

if not exist "%MVN_BIN%" (
  if not exist "%CACHE_DIR%" mkdir "%CACHE_DIR%"
  set "ARCHIVE_PATH=%CACHE_DIR%\%ZIP_NAME%"
  if not exist "%ARCHIVE_PATH%" (
    echo [INFO] Downloading Maven from %DISTRIBUTION_URL%
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$uri = '%DISTRIBUTION_URL%'; $outFile = '%ARCHIVE_PATH%'; if ('%MVNW_USERNAME%' -ne '' -and '%MVNW_PASSWORD%' -ne '') { $sec = ConvertTo-SecureString '%MVNW_PASSWORD%' -AsPlainText -Force; $cred = New-Object System.Management.Automation.PSCredential('%MVNW_USERNAME%', $sec); Invoke-WebRequest -Uri $uri -OutFile $outFile -Credential $cred } else { Invoke-WebRequest -Uri $uri -OutFile $outFile }"
    if errorlevel 1 exit /b 1
  )

  if not "%DISTRIBUTION_SHA256%"=="" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$expected = '%DISTRIBUTION_SHA256%'.ToLowerInvariant(); $actual = (Get-FileHash -LiteralPath '%ARCHIVE_PATH%' -Algorithm SHA256).Hash.ToLowerInvariant(); if ($expected -ne $actual) { Write-Error ('distribution checksum verification failed. Expected SHA256 ' + $expected + ', actual ' + $actual) } else { Write-Output '[INFO] Verified distribution checksum using SHA256' }"
    if errorlevel 1 (
      del "%ARCHIVE_PATH%" >nul 2>&1
      exit /b 1
    )
  )

  if not "%DISTRIBUTION_SHA512%"=="" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$expected = '%DISTRIBUTION_SHA512%'.ToLowerInvariant(); $actual = (Get-FileHash -LiteralPath '%ARCHIVE_PATH%' -Algorithm SHA512).Hash.ToLowerInvariant(); if ($expected -ne $actual) { Write-Error ('distribution checksum verification failed. Expected SHA512 ' + $expected + ', actual ' + $actual) } else { Write-Output '[INFO] Verified distribution checksum using SHA512' }"
    if errorlevel 1 (
      del "%ARCHIVE_PATH%" >nul 2>&1
      exit /b 1
    )
  )

  echo [INFO] Extracting Maven into %CACHE_DIR%
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ARCHIVE_PATH%' -DestinationPath '%CACHE_DIR%' -Force"
  if errorlevel 1 exit /b 1
)

call "%MVN_BIN%" %*
endlocal
