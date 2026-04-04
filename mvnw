#!/usr/bin/env sh
set -eu

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROPS_FILE="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"
MAVEN_CENTRAL_REPO="https://repo.maven.apache.org/maven2"

if [ ! -f "$PROPS_FILE" ]; then
  echo "[ERROR] Missing $PROPS_FILE" >&2
  exit 1
fi

read_property() {
  property_name=$1
  value=$(grep "^${property_name}=" "$PROPS_FILE" | sed "s/^${property_name}=//" | tail -n 1 || true)
  printf '%s' "$value"
}

trim_trailing_slash() {
  printf '%s' "$1" | sed 's#/*$##'
}

rewrite_for_repo_override() {
  original_url=$1
  if [ -z "${MVNW_REPOURL:-}" ]; then
    printf '%s' "$original_url"
    return
  fi

  repo_root=$(trim_trailing_slash "$MVNW_REPOURL")
  case "$original_url" in
    "$MAVEN_CENTRAL_REPO"/*)
      suffix=${original_url#"$MAVEN_CENTRAL_REPO"}
      printf '%s%s' "$repo_root" "$suffix"
      ;;
    *"/maven2/"*)
      suffix=${original_url#*"/maven2"}
      printf '%s%s' "$repo_root" "$suffix"
      ;;
    *)
      printf '%s' "$original_url"
      ;;
  esac
}

hash_file() {
  algorithm=$1
  target_file=$2

  if command -v "${algorithm}sum" >/dev/null 2>&1; then
    "${algorithm}sum" "$target_file" | awk '{print $1}'
    return
  fi

  if command -v shasum >/dev/null 2>&1; then
    case "$algorithm" in
      sha256)
        shasum -a 256 "$target_file" | awk '{print $1}'
        return
        ;;
      sha512)
        shasum -a 512 "$target_file" | awk '{print $1}'
        return
        ;;
    esac
  fi

  if command -v openssl >/dev/null 2>&1; then
    case "$algorithm" in
      sha256)
        openssl dgst -sha256 "$target_file" | awk '{print $NF}'
        return
        ;;
      sha512)
        openssl dgst -sha512 "$target_file" | awk '{print $NF}'
        return
        ;;
    esac
  fi

  echo "[ERROR] No checksum tool found for $algorithm verification. Install sha256sum/shasum/openssl or sha512sum/shasum/openssl." >&2
  exit 1
}

verify_checksum() {
  label=$1
  algorithm=$2
  expected=$3
  target_file=$4

  if [ -z "$expected" ]; then
    return
  fi

  expected_normalized=$(printf '%s' "$expected" | tr 'A-Z' 'a-z')
  actual_normalized=$(hash_file "$algorithm" "$target_file" | tr 'A-Z' 'a-z')

  if [ "$expected_normalized" != "$actual_normalized" ]; then
    echo "[ERROR] $label checksum verification failed for $target_file" >&2
    echo "[ERROR] Expected ($algorithm): $expected_normalized" >&2
    echo "[ERROR] Actual   ($algorithm): $actual_normalized" >&2
    rm -f "$target_file"
    exit 1
  fi

  echo "[INFO] Verified $label checksum using $algorithm"
}

DISTRIBUTION_URL=$(read_property distributionUrl)
if [ -z "$DISTRIBUTION_URL" ]; then
  echo "[ERROR] distributionUrl not found in $PROPS_FILE" >&2
  exit 1
fi

DISTRIBUTION_URL=$(rewrite_for_repo_override "$DISTRIBUTION_URL")
DISTRIBUTION_SHA256=$(read_property distributionSha256Sum)
DISTRIBUTION_SHA512=$(read_property distributionSha512Sum)
ZIP_NAME=$(basename "$DISTRIBUTION_URL")
MAVEN_DIR_NAME=$(printf '%s' "$ZIP_NAME" | sed 's/-bin\.zip$//')
MAVEN_USER_HOME=${MAVEN_USER_HOME:-"$HOME/.m2"}
CACHE_DIR="$MAVEN_USER_HOME/wrapper/dists/$MAVEN_DIR_NAME"
MAVEN_HOME="$CACHE_DIR/$MAVEN_DIR_NAME"
MVN_BIN="$MAVEN_HOME/bin/mvn"

if [ ! -x "$MVN_BIN" ]; then
  mkdir -p "$CACHE_DIR"
  ARCHIVE_PATH="$CACHE_DIR/$ZIP_NAME"

  if [ ! -f "$ARCHIVE_PATH" ]; then
    echo "[INFO] Downloading Maven from $DISTRIBUTION_URL"
    if command -v curl >/dev/null 2>&1; then
      if [ -n "${MVNW_USERNAME:-}" ] && [ -n "${MVNW_PASSWORD:-}" ]; then
        curl -fsSL -u "$MVNW_USERNAME:$MVNW_PASSWORD" "$DISTRIBUTION_URL" -o "$ARCHIVE_PATH"
      else
        curl -fsSL "$DISTRIBUTION_URL" -o "$ARCHIVE_PATH"
      fi
    elif command -v wget >/dev/null 2>&1; then
      if [ -n "${MVNW_USERNAME:-}" ] && [ -n "${MVNW_PASSWORD:-}" ]; then
        wget -q --user="$MVNW_USERNAME" --password="$MVNW_PASSWORD" "$DISTRIBUTION_URL" -O "$ARCHIVE_PATH"
      else
        wget -q "$DISTRIBUTION_URL" -O "$ARCHIVE_PATH"
      fi
    else
      echo "[ERROR] Neither curl nor wget is available to download Maven." >&2
      exit 1
    fi
  fi

  verify_checksum "distribution" sha256 "$DISTRIBUTION_SHA256" "$ARCHIVE_PATH"
  verify_checksum "distribution" sha512 "$DISTRIBUTION_SHA512" "$ARCHIVE_PATH"

  if [ -d "$MAVEN_HOME" ]; then
    rm -rf "$MAVEN_HOME"
  fi

  echo "[INFO] Extracting Maven into $CACHE_DIR"
  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$ARCHIVE_PATH" -d "$CACHE_DIR"
  else
    echo "[ERROR] unzip is required to extract the Maven distribution." >&2
    exit 1
  fi
fi

exec "$MVN_BIN" "$@"
