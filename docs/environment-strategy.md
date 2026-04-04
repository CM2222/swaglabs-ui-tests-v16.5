# Environment strategy

## Supported execution surfaces

| Surface | Supported | Notes |
|---|---|---|
| macOS local | Yes | Primary happy path for wrapper + shell scripts |
| Windows local | Yes | PowerShell scripts and `mvnw.cmd` supported |
| Linux local | Yes | Browser installation paths may vary |
| Docker Grid | Yes | Requires Docker engine and exposed Grid URL |
| Cloud remote | Partial | Framework supports remote properties; provider governance remains environment-specific |

## Environment categories

### Local developer execution
- fastest feedback loop
- typically uses local browser binaries
- ideal for smoke coverage and debugging

### CI execution
- should prefer deterministic inputs
- should publish `target/` artifacts
- should validate repo shell/docs surface before test launch

### Grid execution
- best for browser isolation or parallel scaling
- depends on Docker or a managed Selenium Grid endpoint

### Remote/cloud execution
- depends on provider credentials, URL, capabilities, and company policy

## Configuration flow

The framework resolves runtime configuration in this order:
1. JVM system properties
2. environment variables
3. `src/test/resources/config/<env>.properties`

Environment file selection uses `-Denv=<name>` first, then `ENV=<name>`, then the default fallback.

Execution-mode knobs such as `execution.mode`, `headless`, `threads`, and `cucumber.filter.tags` are intentionally controlled from Maven profiles or CLI overrides. Environment property files own browser/provider defaults such as browser choice, URLs, timeouts, remote capabilities, and screenshot/debug settings.

`qa.properties` and `staging.properties` are intentionally mirrored right now. Keep them aligned until an environment has a real behavioral difference; do not create drift just to make the files look different.

## Provisioning boundary

This repository validates prerequisites, but it does not fully provision developer machines. Provisioning should be handled through one or more of the following:
- IT-managed laptop images
- package managers
- devcontainers or VMs
- internal platform bootstrap tooling
- company proxy/certificate onboarding guides

## Recommended default path

- local wrapper-driven execution for developer laptops
- CI agents with Java and network access preconfigured
- Grid only when the team needs environment isolation or scale
