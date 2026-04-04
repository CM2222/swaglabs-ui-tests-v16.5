# Architecture contract

This project is a single-module Maven UI automation framework. The current architecture intentionally separates **business intent**, **UI interaction**, and **technical plumbing**.

## System boundaries

The framework is responsible for:
- browser-driven UI execution
- scenario orchestration
- environment-aware configuration
- failure evidence and report generation
- local, CI, and Grid execution entry points

The framework is not responsible for:
- provisioning blank laptops end to end
- installing Java, browsers, Docker, VPN, or company certificates
- replacing enterprise proxy or identity controls

## Runtime execution sequence

1. User or CI launches the build via `./mvnw ...` or `mvnw.cmd ...`
2. Maven Wrapper starts Maven using the project-defined distribution
3. Maven reads `pom.xml`
4. Failsafe reaches the configured integration-test and verify phases for browser automation
5. Runner class starts Cucumber + TestNG
6. Cucumber hooks create driver state and environment metadata
7. Step definitions delegate business flows to workflows and page objects
8. Page objects and components use shared waits and driver helpers
9. After each scenario, hooks attach failure evidence and tear down the driver
10. Reports are written under `target/`

## Layer rules

### Runners
Allowed:
- entry-point annotations
- glue configuration
- report plugin declarations

Not allowed:
- business logic
- driver creation
- assertions beyond runner-specific sanity checks

### Hooks
Allowed:
- scenario lifecycle setup/teardown
- driver bootstrap/cleanup
- environment/report metadata
- defensive failure artifact capture

Not allowed:
- feature-specific business navigation
- cross-feature assertions

### Step definitions
Allowed:
- translation from Gherkin to Java calls
- parameter conversion
- delegating to workflows/pages
- assertions tied to scenario expectations

Not allowed:
- repeated locator-level Selenium code
- complex multi-page orchestration when a workflow abstraction is more appropriate

### Workflows
Allowed:
- multi-page business flows
- page-to-page orchestration
- reusable functional journeys

Not allowed:
- low-level waiting mechanics that already exist in utilities/base page
- environment bootstrap concerns

### Page objects and components
Allowed:
- locators and actions for one page or shared widget
- page-level readiness checks
- stable interaction methods

Not allowed:
- cross-feature business rules
- direct coupling to Cucumber

### Utils, driver, config, context
Allowed:
- technical support for all layers
- reusable waiting, driver, screenshot, and configuration behavior

Not allowed:
- business assertions
- scenario-specific logic

## Extension points

Add a new browser:
- extend enum support if needed
- update `DriverOptionsFactory`
- document support matrix and local prerequisites

Add a new environment:
- create `src/test/resources/config/<env>.properties`
- document any environment-specific assumptions
- use `-Denv=<name>` to select it

Add a new business feature area:
- add or update feature files
- create or extend step definitions
- prefer workflows for multi-page journeys
- keep locators in pages/components

Add a new report artifact:
- update hooks or reporting helpers
- document output location under `README` and `docs/running-tests.md`

## Non-functional expectations

- Java 17+
- Maven Wrapper as the primary launch path
- deterministic local commands for smoke/regression/Grid flows
- failure artifacts must not hide the original test failure
- scripts should validate and standardize commands, not become full machine installers
- cross-platform developer entry points should exist for macOS/Linux and Windows
- browser-specific workaround flags should be opt-in, not silently enabled across the whole framework

## Architecture decisions

- Wrapper is kept because Maven version consistency matters across laptops and CI.
- Single-module structure is retained because the current repo size does not justify multi-module complexity.
- Validation scripts are intentionally thin; enterprise provisioning belongs outside the core framework.
- Business journeys belong in workflows, not in page objects or hooks.

## Anti-patterns to avoid

- page objects asserting business flows across multiple pages
- hooks performing feature-specific navigation
- step definitions containing locator-heavy Selenium code
- adding provisioning complexity directly into `check-prereqs` beyond safe validation
- replacing wrapper usage with machine-level Maven without a team-wide support plan
