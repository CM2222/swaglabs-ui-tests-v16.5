# Ownership and support model

## Ownership areas

### Framework core
Owns:
- driver/config/utils/context foundations
- page/workflow architecture rules
- wrapper, scripts, and documentation quality gates

### Feature automation contributors
Owns:
- new feature files
- scenario coverage
- step definitions within architectural rules
- page/workflow additions consistent with the contract

### CI/platform owners
Owns:
- Jenkins agent readiness
- Docker/Grid platform support
- artifact retention and access policy
- environment-specific secrets or remote execution plumbing

## Suggested support expectations

- smoke failures on main branch should be triaged first
- flaky test patterns should be tracked, not silently retried away
- script or doc changes should be reviewed like code because they shape team operability
- wrapper and Java version policy should be reviewed intentionally, not ad hoc

## Change governance suggestions

Before merging:
- do not bypass wrapper usage casually
- do not place Selenium locator logic directly into step definitions
- do not add environment-specific secrets to the repo
- update docs when changing developer entry points or report locations
- keep the validation scripts low-risk and deterministic

## Dependency maintenance cadence

- review dependency updates on a monthly cadence
- let `.github/dependabot.yml` raise Maven update PRs when the repository is hosted on GitHub
- review Selenium Docker image tags, Maven Wrapper distribution settings, and cloud-provider capability changes during the same monthly pass
- keep dependency-upgrade PRs separate from feature-test changes so regressions are easier to isolate
