# Swag Labs UI Tests

End-to-end UI automation suite for Swag Labs using Selenium 4, Cucumber-JVM, TestNG, Maven Wrapper, and a layered Page Object + Workflow structure. Browser-suite execution is bound to the Maven verify lifecycle via Failsafe so the UI tests behave like integration tests rather than unit tests.

## What this enhancement pass is trying to achieve

This version keeps the Java automation core intact and strengthens the outer engineering layer around it:

- clearer architecture contract
- stronger prerequisite validation
- Windows script parity
- support and environment guidance
- safer repo validation for docs/scripts/tooling surface

It is intentionally an **operations and architecture hardening pass**, not a rewrite of the Selenium/Cucumber framework core.

## Support matrix

| Area          | Supported  | Notes                                 |
| ------------- | ---------- | ------------------------------------- |
| macOS local   | Yes        | primary happy path                    |
| Windows local | Yes        | PowerShell companion scripts provided |
| Linux local   | Yes        | browser setup can vary by distro      |
| Docker Grid   | Yes        | Docker daemon/Desktop required        |
| Safari        | macOS only | requires `safaridriver --enable`      |

## Fastest happy path

Use the Maven Wrapper commands below, or the shared VS Code tasks in `.vscode/tasks.json`, as the supported local entry points. For normal local execution, do **not** run the Cucumber/TestNG runner classes directly from the IDE; this framework is wired around the Maven `verify` lifecycle and Failsafe-managed execution.

### macOS / Linux

```bash
chmod +x mvnw scripts/*.sh
./scripts/check-prereqs.sh
./mvnw clean verify -Psmoke -Dheadless=true
```

### Windows PowerShell

```powershell
.\scripts\check-prereqs.ps1
.\mvnw.cmd clean verify -Psmoke -Dheadless=true
```

## First-run expectations

On the first successful wrapper-driven run, the following may happen:

- Maven Wrapper downloads the project-defined Maven distribution
- Maven downloads plugins and dependencies into the local repository
- browser startup may still fail if no supported browser is installed locally

So “wrapper works” and “the whole machine is fully provisioned” are **not the same thing**.

## Report locations

Main outputs are written under `target/`:

- `target/cucumber-reports/Cucumber.html`
- `target/cucumber-reports/Cucumber.json`
- `target/cucumber-reports/Cucumber.xml`
- `target/cucumber-reports/timeline/`
- `target/allure-results/`
- `target/screenshots/`
- `target/failed-scenarios.txt`

## Known limitations

This repo validates prerequisites, but it does **not** fully provision a blank company laptop. It does not automatically install:

- Java
- browsers
- Docker
- VPN/proxy/certificate tooling
- company-specific repository access

That separation is intentional.

## Docs index

- `docs/architecture.md`
- `docs/environment-strategy.md`
- `docs/ownership-and-support.md`
- `docs/onboarding-macos.md`
- `docs/onboarding-windows.md`
- `docs/running-tests.md`
- `docs/troubleshooting.md`
- `docs/adr/0001-keep-wrapper.md`
- `docs/adr/0002-validate-not-provision.md`

## Common commands

Default browser suite:

```bash
./mvnw clean verify
```

Smoke:

```bash
./mvnw clean verify -Psmoke -Dheadless=true
```

Regression:

```bash
./mvnw clean verify -Pregression -Dheadless=true
```

Grid (defaults to Firefox, `http://localhost:4444`, and `threads=2`; override with `GRID_BROWSER`, `GRID_URL`, and `GRID_THREADS`):

```bash
./scripts/run-grid.sh
```

Grid smoke from the shared helper script:

```bash
./scripts/run-grid.sh -Psmoke
```

BrowserStack smoke (requires `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` in your environment):

```bash
./mvnw clean verify -Pcloud -Psmoke -Dremote.provider=browserstack -Dbrowser=chrome -Dbrowser.version=latest -Dplatform.name='Windows 11' -Dremote.os=Windows -Dremote.os.version=11 -Dremote.build.name=local-smoke
```

Sauce Labs smoke (requires `SAUCE_USERNAME` and `SAUCE_ACCESS_KEY` in your environment):

```bash
./mvnw clean verify -Pcloud -Psmoke -Dremote.provider=saucelabs -Dbrowser=chrome -Dbrowser.version=latest -Dplatform.name='Windows 11' -Dremote.build.name=local-smoke
```

Failed-only rerun (parallel default):

```bash
./scripts/rerun-failed.sh
```

Failed-only rerun (serial flake triage):

```bash
./scripts/rerun-failed.sh --serial
```

Safari smoke from VS Code task or wrapper (macOS only):

```bash
safaridriver --enable
./mvnw clean verify -Psmoke -Dbrowser=safari -Dheadless=false
```

Static repo validation:

```bash
./scripts/validate-repo.sh
```

## Devcontainer contract

The devcontainer is intended for editing, wrapper-driven Maven commands, repository validation, and Docker/Grid-oriented execution. It is not positioned as the default way to run direct host browser sessions; for headed local browser execution, use the host-machine setup described in the onboarding docs.

## Dependency update governance

- this repo now includes `.github/dependabot.yml` for monthly Maven version-update checks when the repository is hosted on GitHub
- continue to review Selenium Docker image tags, Maven Wrapper distribution settings, and browser-cloud capability changes intentionally during the same monthly maintenance window
- batch dependency updates into a small reviewed change set instead of mixing them with feature-test changes

## VS Code launch file note

`.vscode/launch.json` is intentionally kept as a placeholder rather than a direct Java-runner launcher. The supported workspace entry points remain the shared tasks and Maven Wrapper commands, so engineers do not accidentally bypass Failsafe by launching runner classes directly from the IDE.

## Deliberate non-changes

- `failure.screenshot.strategy=both` remains the default for now because this suite is still small enough that the extra failure evidence is worth the artifact size. If CI artifact volume grows later, prefer changing CI defaults to `viewport` first instead of weakening local debug output immediately.
- `WaitUtils` and the current explicit-wait strategy remain unchanged in v16.3 because there is still no concrete flake evidence that justifies a wait-system rewrite.
