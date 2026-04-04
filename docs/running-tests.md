# Running tests

## Primary commands

These browser-driven tests now run through Maven Failsafe, so the standard lifecycle command is `verify` rather than `test`.

Use `./mvnw` or `mvnw.cmd` as the default local entry point, or use the shared VS Code tasks in `.vscode/tasks.json`. For day-to-day local runs, do **not** launch the Cucumber/TestNG runner classes directly from the IDE, because the supported execution path is the Maven `verify` lifecycle.


macOS/Linux:

```bash
./mvnw clean verify
```

Windows:

```powershell
.\mvnw.cmd clean verify
```

## Support matrix

| Flow | macOS/Linux | Windows | Notes |
|---|---|---|---|
| Smoke | Yes | Yes | recommended first verification |
| Full suite | Yes | Yes | slower; better after smoke passes |
| Grid | Yes | Yes | Docker or external Grid required |
| Failed-only rerun | Yes | Yes | depends on existing `target/failed-scenarios.txt` |
| Safari | macOS only | No | requires `safaridriver --enable` |

## Report outputs

Primary outputs are written under `target/`:
- `target/cucumber-reports/Cucumber.html`
- `target/cucumber-reports/Cucumber.json`
- `target/cucumber-reports/Cucumber.xml`
- `target/cucumber-reports/timeline/`
- `target/allure-results/`
- `target/screenshots/`
- `target/failed-scenarios.txt`

When `capture.browser.console.logs.on.failure=true`, supported browser/driver combinations also attach browser-console output on failure, plus a smaller `failure-likely-javascript-errors` attachment when severe or clearly JavaScript-related messages are present.

## Artifact retention and cleanup

- local developers can remove the entire execution footprint with `./mvnw clean` or `mvnw.cmd clean`
- failed-only rerun intentionally depends on `target/failed-scenarios.txt`, so do **not** run `clean` immediately before `./scripts/rerun-failed.sh`
- CI should archive `target/cucumber-reports/`, `target/allure-results/`, `target/screenshots/`, and `target/failed-scenarios.txt` when they exist
- treat `target/screenshots/` and `target/allure-results/` as build artifacts, not as files to commit back into the repo

## Example commands

Smoke:

```bash
./mvnw clean verify -Psmoke -Dheadless=true
```

Regression:

```bash
./mvnw clean verify -Pregression -Dheadless=true
```

Parallel local run:

```bash
./mvnw clean verify -Dthreads=3 -Dheadless=true
```

Interactive debug slowdown:

```bash
./mvnw clean verify -Psmoke -Dheadless=false -Ddebug.delay.millis=800
```

Grid with default helper-script values:

```bash
./scripts/run-grid.sh
```

Safari smoke (macOS only):

```bash
safaridriver --enable
./mvnw clean verify -Psmoke -Dbrowser=safari -Dheadless=false
```

Grid with overrides:

```bash
GRID_BROWSER=chrome GRID_URL=http://localhost:4444 GRID_THREADS=3 ./scripts/run-grid.sh
```

The Grid helper scripts now wait briefly for `${GRID_URL}/status` to report `ready=true` before launching Maven. Override that behavior with `WAIT_FOR_GRID=0`, or change the timeout with `GRID_WAIT_SECONDS=<seconds>`.

BrowserStack cloud smoke:

```bash
BROWSERSTACK_USERNAME=your_user BROWSERSTACK_ACCESS_KEY=your_key \
./mvnw clean verify -Pcloud -Psmoke -Dremote.provider=browserstack -Dbrowser=chrome -Dbrowser.version=latest -Dplatform.name='Windows 11' -Dremote.os=Windows -Dremote.os.version=11 -Dremote.build.name=local-smoke -Dremote.session.name=browserstack-smoke
```

Sauce Labs cloud smoke:

```bash
SAUCE_USERNAME=your_user SAUCE_ACCESS_KEY=your_key \
./mvnw clean verify -Pcloud -Psmoke -Dremote.provider=saucelabs -Dbrowser=chrome -Dbrowser.version=latest -Dplatform.name='Windows 11' -Dremote.build.name=local-smoke -Dremote.session.name=sauce-smoke
```

VS Code users can run the matching shared tasks named `Run Grid smoke (defaults)`, `Run BrowserStack smoke (requires env vars)`, and `Run Sauce Labs smoke (requires env vars)` after exporting the required provider credentials in the terminal or shell used to launch VS Code.

When `execution.mode=cloud` and `remote.provider` is `browserstack` or `saucelabs`, the framework now annotates the remote session with the scenario name and final pass/fail status during the run. If `remote.build.name` or `remote.session.name` is blank, the framework also falls back to common CI environment variables where possible so remote dashboards are less anonymous by default.

For `execution.mode=grid` and `execution.mode=cloud`, the framework uses a deterministic browser window size by default instead of relying on remote-window maximize behavior. Override the defaults with `-Dbrowser.window.width=<width>` and `-Dbrowser.window.height=<height>` when a suite needs a different desktop viewport.

When `failure.screenshot.strategy=fullpage` or `both`, the framework now attaches a full-page PNG to the scenario artifacts in addition to writing the image under `target/screenshots/fullpage/`. The default remains `both` in v16.3 because the current suite size still favors richer failure evidence; if CI artifact volume grows later, change CI defaults first rather than weakening local debug output immediately.

`browser.binary.path` is available when the browser executable is not on the standard machine path. Example macOS values:
- Chrome: `/Applications/Google Chrome.app/Contents/MacOS/Google Chrome`
- Edge: `/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge`
- Firefox: `/Applications/Firefox.app/Contents/MacOS/firefox`
- Chromium-family custom binary: pass the matching executable path only when your team has validated driver compatibility for that browser channel/build

Two Chromium-specific escape hatches are now intentionally opt-in rather than always on:
- `-Dchromium.remote.allow.origins=*` only when a real environment still needs that workaround
- `-Dchromium.exclude.enable.automation.switch=true` only when the team has a deliberate reason to suppress the automation switch

## Why failed-only rerun uses `verify`

The failed-only rerun intentionally uses `verify`, not `clean verify`, because the rerun input file lives under `target/`, and `clean` would delete it before rerun starts.


Serial failed-only rerun:

```bash
./scripts/rerun-failed.sh --serial
```

Or set `RERUN_MODE=serial` before calling the helper script. The default rerun path stays parallel for speed; the serial mode exists for deterministic flake triage.

The current explicit-wait strategy is intentionally unchanged in v16.3. The framework already runs with zero implicit wait plus shared explicit waits, and there is no concrete flake evidence yet that justifies broader wait-system changes.

VS Code users can add `.vscode/launch.json` to the Run and Debug view without introducing direct Java runner launches, but the supported execution path remains the shared tasks and Maven Wrapper commands.
