# Onboarding on Windows

## Supported happy path

This is the primary Windows local path:
1. install JDK 17+
2. unzip the repository
3. run PowerShell validation
4. run wrapper through `mvnw.cmd` using the Maven verify lifecycle, or use the shared VS Code tasks that call the same wrapper commands

## First-time commands

```powershell
.\scripts\check-prereqs.ps1
.\mvnw.cmd clean verify -Psmoke -Dheadless=true
```

For normal local execution, prefer these wrapper commands or the shared VS Code tasks instead of running the Cucumber/TestNG runner classes directly from the IDE.

## What happens on the first wrapper run

- wrapper validates its own files
- wrapper may download the project-defined Maven distribution
- wrapper verifies the cached/downloaded Maven distribution when a checksum is configured in `.mvn/wrapper/maven-wrapper.properties`
- Maven may download plugins and dependencies into the local repository

## Wrapper hardening notes

- if your company routes Maven Central through an internal artifact proxy, set `MVNW_REPOURL` before the first wrapper run
- if your company requires basic authentication to fetch the Maven distribution, set `MVNW_USERNAME` and `MVNW_PASSWORD`
- wrapper bootstrap uses `MAVEN_USER_HOME` when set; otherwise it caches the Maven distribution under `%USERPROFILE%\.m2\wrapper\dists`

Example with an internal proxy:

```powershell
$env:MVNW_REPOURL = 'https://repo.example.com/central-proxy'
.\mvnw.cmd -version
```

## Selenium Manager first-run behavior

This project relies on Selenium Manager for local driver resolution when you do not provide a driver path manually.

On the first local browser session, Selenium Manager can:
- detect the local browser version
- call vendor metadata endpoints to resolve a compatible driver version
- download and cache the driver under `~/.cache/selenium` by default

That means a machine can pass Java and wrapper setup but still fail during the first browser session if outbound access to browser-vendor endpoints is blocked by proxy, VPN, TLS inspection, or firewall policy.

Useful environment variables when debugging enterprise machines:
- `SE_CACHE_PATH` to move the Selenium Manager cache
- `SE_OFFLINE=true` to force offline mode when the required driver is already cached
- `SE_CLEAR_CACHE=true` or `SE_CLEAR_METADATA=true` when you need to reset Selenium Manager state

## Notes

- local PowerShell execution policy may affect script execution
- browsers may live in machine-specific install paths
- company-managed laptops may already supply Java, Git, browsers, or Docker

## Common local variants

Firefox:

```powershell
.\mvnw.cmd clean verify -Psmoke -Dbrowser=firefox -Dheadless=true
```

Grid:

```powershell
.\scripts\run-grid.ps1
```

Rerun failed scenarios:

```powershell
.\scripts\rerun-failed.ps1
```
