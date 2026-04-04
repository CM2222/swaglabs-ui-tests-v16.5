# Onboarding on macOS

## Supported happy path

This is the primary local path:
1. install JDK 17+
2. unzip the repository
3. run wrapper and validation from Terminal
4. run smoke locally through Maven verify (Failsafe-managed browser execution) or the shared VS Code tasks that call the same wrapper commands

## First-time commands

```bash
chmod +x mvnw scripts/*.sh
./scripts/check-prereqs.sh
./mvnw clean verify -Psmoke -Dheadless=true
```

For normal local execution, prefer these wrapper commands or the shared VS Code tasks instead of running the Cucumber/TestNG runner classes directly from the IDE.

## What happens on the first wrapper run

- wrapper validates its own files
- wrapper may download the project-defined Maven distribution
- wrapper verifies the cached/downloaded Maven distribution when a checksum is configured in `.mvn/wrapper/maven-wrapper.properties`
- Maven may download plugins and dependencies into the local repository

That means the first successful run is usually slower than later runs.

## Wrapper hardening notes

- this repo uses the Maven Wrapper `only-script` distribution type
- if your company routes Maven Central through an internal artifact proxy, set `MVNW_REPOURL` before the first wrapper run
- if your company requires basic authentication to fetch the Maven distribution, set `MVNW_USERNAME` and `MVNW_PASSWORD`
- wrapper bootstrap uses `MAVEN_USER_HOME` when set; otherwise it caches the Maven distribution under `~/.m2/wrapper/dists`

Example with an internal proxy:

```bash
export MVNW_REPOURL="https://repo.example.com/central-proxy"
./mvnw -version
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

If you are offline or on a restricted company network, run `./scripts/check-prereqs.sh` before the first test run and review the Selenium Manager hints carefully.

## Common local variants

Headed Chrome:

```bash
./mvnw clean verify -Psmoke -Dbrowser=chrome -Dheadless=false
```

Safari:

```bash
safaridriver --enable
./mvnw clean verify -Dbrowser=safari -Dheadless=false
```

Grid:

```bash
./scripts/run-grid.sh
```

Custom browser binary examples on macOS:

```bash
./mvnw clean verify -Psmoke -Dbrowser=chrome -Dbrowser.binary.path="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
./mvnw clean verify -Psmoke -Dbrowser=edge -Dbrowser.binary.path="/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"
./mvnw clean verify -Psmoke -Dbrowser=firefox -Dbrowser.binary.path="/Applications/Firefox.app/Contents/MacOS/firefox"
```

For alternate Chromium-family binaries, point `browser.binary.path` at the executable only after validating that your chosen driver/browser combination is supported in your environment.

## What this repo intentionally does not install for you

- Java
- browsers
- Docker
- VPN/proxy/certificate tooling
- IDE extensions
- local browser drivers outside Selenium Manager's normal resolution flow

Those belong to machine provisioning or company onboarding, not to test-framework business logic.

## Apple Silicon and Docker notes

The shared Docker compose files intentionally avoid forcing `linux/amd64` for the Selenium browser images in either the Grid or standalone-browser setups. On Apple Silicon Macs, Selenium publishes multi-arch images, so Docker Desktop can stay on the smoother arm64-compatible path when the image supports it.

If your team has a true x86-only dependency, prefer a temporary local compose override instead of hard-pinning the shared project files. For example, keep the repository files as-is and add a local override that sets `platform: linux/amd64` only on the service you need to emulate.

## Devcontainer note

The included devcontainer is aimed at editing, wrapper commands, repository validation, and Docker/Grid-based execution. For direct headed browser sessions on macOS, use the host machine setup in this document rather than expecting the devcontainer to behave like a full desktop browser environment.


## Safari notes

Safari is a supported local browser path on macOS only. Selenium documents that `safaridriver` ships with the operating system and must be enabled before automation. After running `safaridriver --enable`, use either the wrapper command shown above or the shared VS Code task `Run Safari smoke (macOS only)`.
