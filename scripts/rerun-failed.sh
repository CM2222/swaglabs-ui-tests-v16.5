#!/usr/bin/env sh
set -eu
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROJECT_ROOT=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)
FAILED_SCENARIOS_FILE="$PROJECT_ROOT/target/failed-scenarios.txt"
RERUN_PROFILE="rerun-failed"

while [ "$#" -gt 0 ]; do
  case "$1" in
    --serial)
      RERUN_PROFILE="rerun-failed-serial"
      shift
      ;;
    *)
      break
      ;;
  esac
done

if [ "${RERUN_MODE:-}" = "serial" ]; then
  RERUN_PROFILE="rerun-failed-serial"
fi

if [ ! -f "$FAILED_SCENARIOS_FILE" ]; then
  echo "[ERROR] $FAILED_SCENARIOS_FILE was not found. Run the suite once before rerunning failures."
  exit 1
fi

if [ ! -s "$FAILED_SCENARIOS_FILE" ]; then
  echo "[INFO] $FAILED_SCENARIOS_FILE is empty. There are no failed scenarios to rerun."
  exit 0
fi

cd "$PROJECT_ROOT"
./mvnw verify -P"$RERUN_PROFILE" "$@"
