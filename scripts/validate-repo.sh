#!/usr/bin/env sh
set -eu
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROJECT_ROOT=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)
. "$SCRIPT_DIR/lib/common.sh"

parse_common_args "$@"

note "Swag Labs UI Tests - Static repository validation"
note "Project root: $PROJECT_ROOT"
note ""

check_required_files() {
  REQUIRED_FILES="README.md docs/architecture.md docs/environment-strategy.md docs/ownership-and-support.md docs/onboarding-macos.md docs/onboarding-windows.md docs/running-tests.md docs/troubleshooting.md scripts/check-prereqs.sh scripts/check-prereqs.ps1 scripts/run-grid.sh scripts/run-grid.ps1 scripts/rerun-failed.sh scripts/rerun-failed.ps1 .vscode/tasks.json .vscode/launch.json"
  for file in $REQUIRED_FILES; do
    if [ -f "$PROJECT_ROOT/$file" ]; then
      info "Found $file"
    else
      fail "Missing required file: $file"
    fi
  done
}

check_shell_syntax() {
  for script_file in "$PROJECT_ROOT"/scripts/*.sh "$PROJECT_ROOT"/scripts/lib/*.sh; do
    if [ -f "$script_file" ]; then
      if sh -n "$script_file"; then
        info "Shell syntax OK: $(basename "$script_file")"
      else
        fail "Shell syntax failed: $script_file"
      fi
    fi
  done
}

check_docker_compose_files() {
  if have_cmd docker; then
    if docker compose version >/dev/null 2>&1; then
      for compose_file in "$PROJECT_ROOT"/docker/docker-compose-grid.yml "$PROJECT_ROOT"/docker/docker-compose-standalone-browsers.yml; do
        if docker compose -f "$compose_file" config -q >/dev/null 2>&1; then
          info "Docker Compose validation passed: $(basename "$compose_file")"
        else
          warn "Docker Compose validation failed or could not fully resolve: $(basename "$compose_file")"
        fi
      done
    else
      info "docker was found, but 'docker compose' is not available; skipping Compose validation."
    fi
  else
    info "docker was not found; skipping Compose validation."
  fi
}

check_json_files() {
  if have_cmd python3; then
    if python3 - <<'PY'
import json, pathlib
for rel in ['.vscode/tasks.json', '.vscode/launch.json', '.devcontainer/devcontainer.json']:
    p = pathlib.Path(rel)
    if p.exists():
        json.load(p.open())
PY
    then
      info "JSON validation passed for VS Code and devcontainer files."
    else
      fail "JSON validation failed."
    fi
  else
    warn "python3 was not found; skipping JSON validation."
  fi
}

check_markdown_presence() {
  if grep -q 'docs/architecture.md' "$PROJECT_ROOT/README.md"; then
    info "README references docs content."
  else
    warn "README does not appear to reference docs/architecture.md."
  fi
}

check_required_files
check_shell_syntax
check_json_files
check_docker_compose_files
check_markdown_presence
finalize_summary
