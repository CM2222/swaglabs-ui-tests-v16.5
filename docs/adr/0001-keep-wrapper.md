# ADR 0001: Keep Maven Wrapper as the primary entry point

## Status
Accepted

## Decision
Use `mvnw` / `mvnw.cmd` as the default launch path.

## Reasoning
- reduces Maven version drift across developers and CI
- lowers onboarding friction compared with requiring global Maven first
- keeps the repo self-describing about its Maven distribution

## Consequence
Wrapper scripts and wrapper validation remain part of the supported repo surface.
