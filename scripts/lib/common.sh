#!/usr/bin/env sh

EXIT_READY=0
EXIT_NOT_READY=10
EXIT_WARNINGS_STRICT=20
EXIT_VALIDATION_ERROR=30

WARNINGS=0
FAILURES=0
STRICT_MODE=0
JSON_MODE=0
CI_MODE=0
JSON_ITEMS=""

json_escape() {
  printf '%s' "$1" | sed 's/\\/\\\\/g; s/"/\\"/g'
}

append_json_item() {
  level=$1
  code=$2
  message=$3
  escaped=$(json_escape "$message")
  if [ -n "$JSON_ITEMS" ]; then
    JSON_ITEMS="$JSON_ITEMS,"
  fi
  JSON_ITEMS="$JSON_ITEMS{\"level\":\"$level\",\"code\":\"$code\",\"message\":\"$escaped\"}"
}

say() {
  if [ "$JSON_MODE" -eq 0 ]; then
    printf '%s\n' "$1"
  fi
}

info() {
  append_json_item info info "$1"
  say "[INFO] $1"
}

warn() {
  WARNINGS=$((WARNINGS + 1))
  append_json_item warn warn "$1"
  say "[WARN] $1"
}

fail() {
  FAILURES=$((FAILURES + 1))
  append_json_item error error "$1"
  say "[ERROR] $1"
}

note() {
  append_json_item note note "$1"
  say "$1"
}

have_cmd() {
  command -v "$1" >/dev/null 2>&1
}

parse_common_args() {
  while [ "$#" -gt 0 ]; do
    case "$1" in
      --json)
        JSON_MODE=1
        ;;
      --strict)
        STRICT_MODE=1
        ;;
      --ci)
        CI_MODE=1
        ;;
      *)
        fail "Unknown option: $1"
        ;;
    esac
    shift
  done
}

finalize_summary() {
  result="READY"
  exit_code=$EXIT_READY
  if [ "$FAILURES" -gt 0 ]; then
    result="NOT_READY"
    exit_code=$EXIT_NOT_READY
  elif [ "$WARNINGS" -gt 0 ] && [ "$STRICT_MODE" -eq 1 ]; then
    result="READY_WITH_WARNINGS"
    exit_code=$EXIT_WARNINGS_STRICT
  elif [ "$WARNINGS" -gt 0 ]; then
    result="READY_WITH_WARNINGS"
    exit_code=$EXIT_READY
  fi

  if [ "$JSON_MODE" -eq 1 ]; then
    printf '{"result":"%s","failures":%s,"warnings":%s,"strict":%s,"ci":%s,"items":[%s]}\n' \
      "$result" "$FAILURES" "$WARNINGS" "$STRICT_MODE" "$CI_MODE" "$JSON_ITEMS"
  else
    printf '\nValidation summary\n------------------\n'
    printf 'Errors  : %s\n' "$FAILURES"
    printf 'Warnings: %s\n\n' "$WARNINGS"
    if [ "$result" = "NOT_READY" ]; then
      printf 'Result: NOT READY\n'
      printf 'Next step: fix the errors above, then run this script again.\n'
    elif [ "$result" = "READY_WITH_WARNINGS" ]; then
      printf 'Result: READY WITH WARNINGS\n'
      if [ "$STRICT_MODE" -eq 1 ]; then
        printf 'Strict mode is enabled, so warnings produce a non-zero exit code.\n'
      fi
      printf 'Next step: you can usually continue, but address the warnings that apply to your environment.\n'
    else
      printf 'Result: READY\n'
      printf 'Next step: continue with the recommended project command.\n'
    fi
  fi

  exit "$exit_code"
}
