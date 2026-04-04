#!/usr/bin/env sh
set -eu
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROJECT_ROOT=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)
cd "$PROJECT_ROOT"

BROWSER_VALUE=${GRID_BROWSER:-${BROWSER:-firefox}}
GRID_URL_VALUE=${GRID_URL:-http://localhost:4444}
THREADS_VALUE=${GRID_THREADS:-2}
WAIT_FOR_GRID_VALUE=${WAIT_FOR_GRID:-1}
GRID_WAIT_SECONDS_VALUE=${GRID_WAIT_SECONDS:-30}

wait_for_grid() {
  if [ "$WAIT_FOR_GRID_VALUE" = "0" ]; then
    printf "%s
" "[INFO] Skipping Grid readiness wait because WAIT_FOR_GRID=0"
    return 0
  fi

  STATUS_URL="$GRID_URL_VALUE/status"
  if command -v curl >/dev/null 2>&1; then
    printf "%s
" "[INFO] Waiting for Selenium Grid readiness at $STATUS_URL (timeout ${GRID_WAIT_SECONDS_VALUE}s)"
    end_time=$(( $(date +%s) + GRID_WAIT_SECONDS_VALUE ))
    while [ "$(date +%s)" -lt "$end_time" ]; do
      response=$(curl -fsS "$STATUS_URL" 2>/dev/null || true)
      case "$response" in
        *'"ready":true'*|*'"ready": true'*)
          printf "%s
" "[INFO] Selenium Grid reported ready."
          return 0
          ;;
      esac
      sleep 1
    done
    printf "%s
" "[WARN] Grid readiness check timed out after ${GRID_WAIT_SECONDS_VALUE}s. Continuing with the Maven launch."
    return 0
  fi

  printf "%s
" "[WARN] curl was not found; skipping Grid readiness check."
  return 0
}

wait_for_grid

./mvnw clean verify -Pgrid \
  "-Dbrowser=$BROWSER_VALUE" \
  "-Dgrid.url=$GRID_URL_VALUE" \
  "-Dthreads=$THREADS_VALUE" \
  "$@"
