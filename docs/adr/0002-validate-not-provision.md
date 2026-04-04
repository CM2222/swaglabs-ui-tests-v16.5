# ADR 0002: Repo scripts validate more than they provision

## Status
Accepted

## Decision
Keep `check-prereqs` as a validation-oriented script rather than turning it into a cross-platform machine installer.

## Reasoning
- installation workflows differ across macOS, Windows, Linux, and managed enterprise laptops
- provisioning often requires admin rights, certificates, package managers, or IT support
- validation scripts are safer, easier to maintain, and less likely to damage machines

## Consequence
The repo documents supported setup paths and surfaces blockers clearly, but does not pretend to replace enterprise provisioning.
