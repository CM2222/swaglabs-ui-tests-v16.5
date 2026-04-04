# Troubleshooting

## `mvnw` fails immediately

Check:
- `java -version`
- wrapper files exist and are executable on macOS/Linux
- network access can reach the Maven distribution URL
- wrapper checksum verification is not failing on a corrupted cached ZIP
- company proxy/certificate settings are in place when required

If your company uses an internal artifact mirror for Maven Central, export `MVNW_REPOURL` before the first wrapper run.

## Wrapper checksum verification fails

That usually means one of these happened:
- the cached Maven ZIP under `~/.m2/wrapper/dists` is corrupted or incomplete
- a proxy/cache returned unexpected content
- the configured checksum no longer matches the declared distribution URL

Typical recovery path:
1. delete the cached ZIP or the affected directory under `~/.m2/wrapper/dists`
2. re-run `./mvnw -version`
3. if your network requires an internal proxy, set `MVNW_REPOURL`
4. if your network requires credentials for the wrapper distribution, set `MVNW_USERNAME` and `MVNW_PASSWORD`

## Wrapper works but dependency download fails

That usually means Maven started successfully, but dependency/plugin downloads are blocked or unavailable. Typical causes:
- offline or restricted network
- internal repository policy
- proxy issues
- TLS/certificate trust issues

## Browser not detected or browser launch fails

Install one of the supported browsers and, if needed, pass an explicit binary path via `-Dbrowser.binary.path=...`.

Common macOS examples:
- `-Dbrowser.binary.path="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"`
- `-Dbrowser.binary.path="/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"`
- `-Dbrowser.binary.path="/Applications/Firefox.app/Contents/MacOS/firefox"`

For alternate Chromium-family channels or custom builds, use `browser.binary.path` only after confirming driver compatibility for that executable.

Also remember that Selenium Manager may still need a first-run driver download even when the browser is already installed locally.

## First browser session fails even though `mvnw -version` works

Wrapper bootstrap and browser-driver resolution are separate phases.

A common enterprise failure mode is:
1. Maven Wrapper succeeds
2. Maven dependency resolution succeeds
3. Selenium Manager cannot reach browser-vendor metadata/download endpoints during the first browser session

Symptoms can look like missing-driver, session-not-created, or generic driver startup failures.

Check:
- whether `~/.cache/selenium` exists and contains the required driver
- whether `SE_OFFLINE=true` is set accidentally
- whether proxy/VPN/TLS inspection blocks browser-vendor endpoints
- whether clearing Selenium Manager cache/metadata fixes a stale resolution problem

## Grid fails

Check:
- Docker CLI exists
- Docker daemon/Desktop is running
- port `4444` is available
- the Grid URL matches the target environment
- the helper script readiness wait did not time out before the Grid became available

If your Grid is intentionally slow to warm up, increase `GRID_WAIT_SECONDS` instead of immediately assuming the framework launch is broken.

## Browser-console diagnostics are missing on failure

The framework only attaches console diagnostics when the driver exposes browser logs.

Check:
- `capture.browser.console.logs.on.failure` is still `true`
- the browser/driver pair supports the `browser` log type
- the failure happened after a real page/browser session was created

If a legacy Chromium workaround is truly required in your environment, enable it explicitly instead of assuming it is always on:
- `-Dchromium.remote.allow.origins=*`
- `-Dchromium.exclude.enable.automation.switch=true`

## Scripts behave differently on Windows and macOS

Use the platform-native entry points:
- `.sh` + `./mvnw` on macOS/Linux
- `.ps1` + `mvnw.cmd` on Windows

## Validation script exits non-zero in strict mode

`--strict` intentionally upgrades warnings into a non-zero outcome for CI or hardened local checks.

## Results differ when a runner class is launched directly from the IDE

Use the supported entry points instead:
- `./mvnw ...` on macOS/Linux
- `mvnw.cmd ...` on Windows
- the shared VS Code tasks in `.vscode/tasks.json`

This project is designed around the Maven `verify` lifecycle and Failsafe-managed execution, so direct runner-class launches are not the recommended default local path.
