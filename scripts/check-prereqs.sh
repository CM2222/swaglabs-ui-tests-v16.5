#!/usr/bin/env sh
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROJECT_ROOT=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)
. "$SCRIPT_DIR/lib/common.sh"

WRAPPER_FILE="$PROJECT_ROOT/mvnw"
WRAPPER_PROPERTIES="$PROJECT_ROOT/.mvn/wrapper/maven-wrapper.properties"
MAVEN_DIST_URL=""
MAVEN_DIST_SHA256=""
MAVEN_DIST_SHA512=""
BROWSER_FOUND=0
SELENIUM_CACHE_DIR=${SE_CACHE_PATH:-"$HOME/.cache/selenium"}
SELENIUM_OFFLINE=${SE_OFFLINE:-false}
CHROME_FOR_TESTING_URL="https://googlechromelabs.github.io/chrome-for-testing/known-good-versions-with-downloads.json"

parse_common_args "$@"

show_header() {
  note "Swag Labs UI Tests - Local prerequisite validation"
  note "Project root: $PROJECT_ROOT"
  note "This script validates readiness. It does not install or modify tools."
  note ""
}

extract_wrapper_property() {
  property_name=$1
  if [ -f "$WRAPPER_PROPERTIES" ]; then
    grep "^${property_name}=" "$WRAPPER_PROPERTIES" | sed "s/^${property_name}=//" | tail -n 1 || true
  fi
}

extract_wrapper_properties() {
  MAVEN_DIST_URL=$(extract_wrapper_property distributionUrl)
  MAVEN_DIST_SHA256=$(extract_wrapper_property distributionSha256Sum)
  MAVEN_DIST_SHA512=$(extract_wrapper_property distributionSha512Sum)
}

check_java() {
  if ! have_cmd java; then
    fail "Java was not found on PATH. Install JDK 17+ and ensure 'java' is available in your terminal."
    return
  fi

  JAVA_VERSION_OUTPUT=$(java -version 2>&1 | head -n 1)
  info "Detected Java: $JAVA_VERSION_OUTPUT"

  JAVA_MAJOR=$(printf '%s\n' "$JAVA_VERSION_OUTPUT" | awk -F '"' 'NR==1 {print $2}' | awk -F. '{if ($1 == 1) print $2; else print $1}')
  if [ -z "$JAVA_MAJOR" ]; then
    warn "Could not confidently parse the Java major version. The project expects JDK 17+."
  elif [ "$JAVA_MAJOR" -lt 17 ]; then
    fail "Detected Java $JAVA_MAJOR. This project requires JDK 17 or above."
  fi

  if [ -n "${JAVA_HOME:-}" ]; then
    info "JAVA_HOME is set to: $JAVA_HOME"
  else
    warn "JAVA_HOME is not set. Maven Wrapper may still work if 'java' is on PATH, but setting JAVA_HOME is recommended."
  fi
}

check_git() {
  if have_cmd git; then
    info "$(git --version 2>/dev/null | head -n 1)"
  else
    warn "Git was not found on PATH. It is not required to run tests locally, but is recommended for normal team workflows."
  fi
}

check_wrapper_files() {
  if [ ! -f "$WRAPPER_FILE" ]; then
    fail "Maven Wrapper script 'mvnw' is missing from the project root."
  elif [ ! -x "$WRAPPER_FILE" ]; then
    fail "mvnw is not executable. Run: chmod +x mvnw scripts/*.sh"
  else
    info "Maven Wrapper script is present and executable."
  fi

  if [ ! -f "$WRAPPER_PROPERTIES" ]; then
    fail "Wrapper properties file '.mvn/wrapper/maven-wrapper.properties' is missing."
  else
    info "Wrapper properties file is present."
  fi

  extract_wrapper_properties
  if [ -n "$MAVEN_DIST_URL" ]; then
    info "Wrapper Maven distribution: $MAVEN_DIST_URL"
  else
    warn "Could not read the wrapper distributionUrl. Wrapper bootstrap may not behave as expected."
  fi

  if [ -n "$MAVEN_DIST_SHA256" ]; then
    info "Wrapper distribution SHA-256 checksum is configured."
  elif [ -n "$MAVEN_DIST_SHA512" ]; then
    info "Wrapper distribution SHA-512 checksum is configured."
  else
    warn "No wrapper distribution checksum is configured. First-time Maven bootstrap has less integrity protection than recommended."
  fi

  if [ -n "${MVNW_REPOURL:-}" ]; then
    info "MVNW_REPOURL is set. Wrapper downloads will be routed through: $MVNW_REPOURL"
  else
    info "MVNW_REPOURL is not set. Wrapper will use the distributionUrl declared in maven-wrapper.properties."
  fi
}

check_wrapper_bootstrap_tools() {
  if have_cmd unzip; then
    info "unzip detected. Wrapper ZIP extraction is available."
  elif have_cmd tar; then
    warn "unzip was not found, but tar is available. Wrapper extraction may still work depending on archive format."
  else
    fail "Neither unzip nor tar was found on PATH. Wrapper extraction is likely to fail on first use."
  fi

  if have_cmd curl; then
    info "curl detected. Wrapper downloads are supported."
  elif have_cmd wget; then
    info "wget detected. Wrapper downloads are supported."
  else
    fail "Neither curl nor wget is available. Wrapper cannot download Maven on a first-time bootstrap."
  fi

  if [ -n "$MAVEN_DIST_SHA256" ] || [ -n "$MAVEN_DIST_SHA512" ]; then
    if have_cmd sha256sum || have_cmd sha512sum || have_cmd shasum || have_cmd openssl; then
      info "Checksum tooling detected for wrapper integrity verification."
    else
      fail "Checksum verification is configured, but no checksum tool was found. Install sha256sum/shasum/openssl support."
    fi
  fi
}

check_cached_maven_distribution() {
  if [ -d "$HOME/.m2/wrapper/dists" ]; then
    info "Wrapper cache directory exists at $HOME/.m2/wrapper/dists"
  else
    warn "Wrapper cache directory does not exist yet. That is normal on a first-time run."
  fi
}

check_network_hint() {
  if [ -z "$MAVEN_DIST_URL" ]; then
    return
  fi

  if have_cmd curl; then
    if curl -I -s --connect-timeout 5 "$MAVEN_DIST_URL" >/dev/null 2>&1; then
      info "Network check succeeded for wrapper Maven download URL."
    else
      warn "Could not reach the wrapper Maven distribution URL right now. First-time wrapper bootstrap may fail on restricted or offline networks."
    fi
  elif have_cmd wget; then
    if wget -q --spider --timeout=5 "$MAVEN_DIST_URL" >/dev/null 2>&1; then
      info "Network check succeeded for wrapper Maven download URL."
    else
      warn "Could not reach the wrapper Maven distribution URL right now. First-time wrapper bootstrap may fail on restricted or offline networks."
    fi
  fi
}

check_browsers() {
  OS_NAME=$(uname -s 2>/dev/null || printf 'unknown')

  if [ "$OS_NAME" = "Darwin" ]; then
    if [ -d "/Applications/Google Chrome.app" ] || [ -d "$HOME/Applications/Google Chrome.app" ]; then
      info "Google Chrome application detected on macOS."
      BROWSER_FOUND=1
    fi
    if [ -d "/Applications/Firefox.app" ] || [ -d "$HOME/Applications/Firefox.app" ]; then
      info "Firefox application detected on macOS."
      BROWSER_FOUND=1
    fi
    if [ -d "/Applications/Microsoft Edge.app" ] || [ -d "$HOME/Applications/Microsoft Edge.app" ]; then
      info "Microsoft Edge application detected on macOS."
      BROWSER_FOUND=1
    fi
    if [ -d "/Applications/Safari.app" ]; then
      info "Safari is available on macOS."
      BROWSER_FOUND=1
      if have_cmd safaridriver; then
        info "safaridriver is available. Run 'safaridriver --enable' once before Safari local execution."
      else
        warn "Safari appears to exist, but safaridriver was not found on PATH. Safari local execution may need additional setup."
      fi
    fi
  fi

  if have_cmd google-chrome || have_cmd google-chrome-stable || have_cmd chromium || have_cmd chromium-browser; then
    info "A Chromium-family browser binary was detected on PATH."
    BROWSER_FOUND=1
  fi

  if have_cmd firefox; then
    info "Firefox browser binary detected on PATH."
    BROWSER_FOUND=1
  fi

  if have_cmd msedge || have_cmd microsoft-edge; then
    info "Microsoft Edge browser binary detected on PATH."
    BROWSER_FOUND=1
  fi

  if [ "$BROWSER_FOUND" -eq 0 ]; then
    warn "No supported browser was detected automatically. Local UI execution may fail until Chrome, Firefox, Edge, or Safari is installed."
  fi
}

check_selenium_manager() {
  info "Selenium Manager cache path: $SELENIUM_CACHE_DIR"

  if [ -d "$SELENIUM_CACHE_DIR" ]; then
    info "Selenium Manager cache directory exists. Cached drivers and browser metadata may already be available."
  else
    warn "Selenium Manager cache directory does not exist yet. On the first local browser run, Selenium may need outbound access to vendor endpoints to resolve and download drivers."
  fi

  if [ "$SELENIUM_OFFLINE" = "true" ]; then
    if [ -d "$SELENIUM_CACHE_DIR" ]; then
      warn "SE_OFFLINE=true is set. Selenium Manager will avoid network requests, so local runs depend on the required driver already being cached."
    else
      fail "SE_OFFLINE=true is set but no Selenium Manager cache directory exists yet. The first browser session is likely to fail offline."
    fi
  else
    info "SE_OFFLINE is not forcing offline mode. First-run driver resolution can use the network when needed."
  fi

  if have_cmd curl; then
    if curl -I -s --connect-timeout 5 "$CHROME_FOR_TESTING_URL" >/dev/null 2>&1; then
      info "Network check succeeded for the Chrome for Testing metadata endpoint used by Selenium Manager for Chrome-family resolution."
    else
      warn "Could not reach the Chrome for Testing metadata endpoint right now. Chrome/Edge first-run driver resolution may fail on restricted networks."
    fi
  elif have_cmd wget; then
    if wget -q --spider --timeout=5 "$CHROME_FOR_TESTING_URL" >/dev/null 2>&1; then
      info "Network check succeeded for the Chrome for Testing metadata endpoint used by Selenium Manager for Chrome-family resolution."
    else
      warn "Could not reach the Chrome for Testing metadata endpoint right now. Chrome/Edge first-run driver resolution may fail on restricted networks."
    fi
  fi
}

check_docker() {
  if have_cmd docker; then
    info "Docker CLI detected. Grid execution is possible if Docker Desktop/Engine is running."
    if docker info >/dev/null 2>&1; then
      info "Docker daemon is reachable."
    else
      warn "Docker CLI exists but the daemon is not reachable right now. Grid scripts will fail until Docker is running."
    fi
  else
    warn "Docker was not detected. That is fine for local browser runs, but Grid execution will not be available."
  fi
}

check_wrapper_version_command() {
  if [ ! -x "$WRAPPER_FILE" ]; then
    return
  fi

  info "Running './mvnw -version' to validate wrapper startup..."
  if [ "$JSON_MODE" -eq 1 ]; then
    set +e
    WRAPPER_OUTPUT=$(cd "$PROJECT_ROOT" && ./mvnw -version 2>&1)
    WRAPPER_STATUS=$?
    set -e
    if [ "$WRAPPER_STATUS" -eq 0 ]; then
      info "Maven Wrapper started successfully."
    else
      WRAPPER_OUTPUT_ONE_LINE=$(printf '%s' "$WRAPPER_OUTPUT" | tr '\n\r' '  ')
      fail "Maven Wrapper did not start successfully. Common causes: missing Java, blocked network, corporate proxy/certificate issues, checksum mismatch, or incompatible shell tooling. Wrapper output: $WRAPPER_OUTPUT_ONE_LINE"
    fi
  else
    if (cd "$PROJECT_ROOT" && ./mvnw -version); then
      info "Maven Wrapper started successfully."
    else
      fail "Maven Wrapper did not start successfully. Common causes: missing Java, blocked network, corporate proxy/certificate issues, checksum mismatch, or incompatible shell tooling."
    fi
  fi
}

show_header
check_java
check_git
check_wrapper_files
check_wrapper_bootstrap_tools
check_cached_maven_distribution
check_network_hint
check_browsers
check_selenium_manager
check_docker
check_wrapper_version_command
finalize_summary
