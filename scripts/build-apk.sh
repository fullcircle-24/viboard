#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
ROOT_DIR="$PWD"
variant=debug
check=false
for option in "$@"; do
  case "$option" in
    --check) check=true ;;
    --release) variant=release; check=true ;;
    *) echo "Usage: bash scripts/build-apk.sh [--check] [--release]" >&2; exit 2 ;;
  esac
done

fail() {
  echo "Build error: $*" >&2
  exit 1
}

VERSION_CODE="${VIBOARD_VERSION_CODE:-2}"
VERSION_NAME="${VIBOARD_VERSION_NAME:-0.1.0}"
[[ "$VERSION_CODE" =~ ^[1-9][0-9]{0,9}$ ]] && (( VERSION_CODE <= 2100000000 )) \
  || fail "Set VIBOARD_VERSION_CODE to a positive Android version code."
[[ "$VERSION_NAME" =~ ^[0-9]+\.[0-9]+\.[0-9]+([+-][0-9a-zA-Z.-]+)?$ ]] \
  || fail "Use a version name such as 0.1.0 or 0.1.0-beta.1."
if [[ "$variant" == release ]]; then
  [[ "${VIBOARD_KEYSTORE:-}" == /* && -f "${VIBOARD_KEYSTORE:-}" ]] \
    || fail "Set VIBOARD_KEYSTORE to an absolute path outside the checkout."
  key_dir="$(cd "$(dirname "$VIBOARD_KEYSTORE")" && pwd -P)"
  [[ "$key_dir/" != "$(pwd -P)/"* && ! -L "$VIBOARD_KEYSTORE" &&
     ! "$VIBOARD_KEYSTORE" -ef .debug/debug.keystore ]] || fail "Use a separate external release keystore."
  [[ -n "${VIBOARD_KEY_ALIAS:-}" && -n "${VIBOARD_STORE_PASSWORD:-}" ]] \
    || fail "Set VIBOARD_KEY_ALIAS and VIBOARD_STORE_PASSWORD."
else
  VERSION_NAME="$VERSION_NAME-debug"
fi

require_jdk() {
  local version
  version=$(javac -version 2>&1) || return 1
  [[ "$version" =~ javac[[:space:]]+([0-9]+) ]] && (( BASH_REMATCH[1] >= 17 ))
}

select_jdk() {
  if [[ -n "${JAVA_HOME:-}" ]]; then
    [[ -x "$JAVA_HOME/bin/javac" ]] || fail "No javac under JAVA_HOME=$JAVA_HOME"
    export PATH="$JAVA_HOME/bin:$PATH"
    require_jdk || fail "Set JAVA_HOME to JDK 17 or newer."
    return
  fi
  if require_jdk; then return; fi
  local home
  for home in /opt/homebrew/opt/openjdk{@21,@17,}/libexec/openjdk.jdk/Contents/Home \
              "/Applications/Android Studio.app/Contents/jbr/Contents/Home"; do
    if [[ -x "$home/bin/javac" ]] && PATH="$home/bin:$PATH" require_jdk; then
      export JAVA_HOME="$home" PATH="$home/bin:$PATH"
      return
    fi
  done
  fail "Install JDK 17 or newer and set JAVA_HOME."
}

select_jdk
command -v zip >/dev/null || fail "Install the zip command."
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK_DIR" ]]; then
  SDK_DIR="$HOME/Library/Android/sdk"
  [[ -d "$SDK_DIR" ]] || SDK_DIR="$HOME/Android/Sdk"
fi
[[ -d "$SDK_DIR" ]] || fail "Set ANDROID_HOME to your Android SDK directory."

# Prefer the CI versions. Skip previews and incomplete SDK installations.
TARGET_SDK=36
COMPILE_SDK="${ANDROID_COMPILE_SDK:-$TARGET_SDK}"
if [[ -z "${ANDROID_COMPILE_SDK:-}" && ! -f "$SDK_DIR/platforms/android-$TARGET_SDK/android.jar" ]]; then
  for platform in "$SDK_DIR"/platforms/android-*/android.jar; do
    if [[ "$platform" =~ /android-([1-9][0-9]*)/android.jar$ ]] && (( BASH_REMATCH[1] > COMPILE_SDK )); then
      COMPILE_SDK="${BASH_REMATCH[1]}"
    fi
  done
fi
[[ "$COMPILE_SDK" =~ ^[1-9][0-9]*$ ]] && (( COMPILE_SDK >= TARGET_SDK )) \
  || fail "ANDROID_COMPILE_SDK must be a stable API level >= $TARGET_SDK."
ANDROID_JAR="$SDK_DIR/platforms/android-$COMPILE_SDK/android.jar"
[[ -f "$ANDROID_JAR" ]] || fail "Install the SDK platform with sdkmanager 'platforms;android-$COMPILE_SDK'."

tools_installed() {
  local tool
  for tool in aapt2 d8 zipalign apksigner; do
    [[ -x "$1/$tool" ]] || return 1
  done
}

TOOLS_VERSION="${ANDROID_BUILD_TOOLS_VERSION:-36.1.0}"
if [[ -z "${ANDROID_BUILD_TOOLS_VERSION:-}" ]] && ! tools_installed "$SDK_DIR/build-tools/$TOOLS_VERSION"; then
  while IFS= read -r version; do
    if tools_installed "$SDK_DIR/build-tools/$version"; then
      TOOLS_VERSION="$version"
      break
    fi
  done < <(
    for dir in "$SDK_DIR"/build-tools/*; do
      version="${dir##*/}"
      if [[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then echo "$version"; fi
    done | sort -t. -k1,1nr -k2,2nr -k3,3nr
  )
fi
BUILD_TOOLS="$SDK_DIR/build-tools/$TOOLS_VERSION"
tools_installed "$BUILD_TOOLS" || fail "Install SDK tools with sdkmanager 'build-tools;$TOOLS_VERSION'."
echo "Using $(javac -version 2>&1), Android $COMPILE_SDK and Build Tools $TOOLS_VERSION"

rm -rf build
mkdir -p build/compiled build/gen build/classes build/dex .debug

"$BUILD_TOOLS/aapt2" compile --dir res -o build/compiled/res.zip

"$BUILD_TOOLS/aapt2" link \
  -o build/unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java build/gen \
  --min-sdk-version 28 \
  --target-sdk-version "$TARGET_SDK" \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  build/compiled/res.zip

find src build/gen -name '*.java' | LC_ALL=C sort > build/sources.list
javac --release 17 \
  -classpath "$ANDROID_JAR" \
  -d build/classes \
  @build/sources.list

find build/classes -name '*.class' | LC_ALL=C sort > build/classes.list
"$BUILD_TOOLS/d8" \
  --min-api 28 \
  --lib "$ANDROID_JAR" \
  --output build/dex \
  @build/classes.list

(cd build/dex && zip -q ../unsigned.apk classes.dex)
zip -q -MM build/unsigned.apk LICENSE THIRD_PARTY_NOTICES.md licenses/Apache-2.0.txt

if [[ "$check" == true ]]; then
  mkdir -p build/probes
  find probes -name '*Probe.java' | LC_ALL=C sort > build/probes.list
  [[ -s build/probes.list ]] || fail "No host probes found."
  javac --release 17 -classpath "build/classes:$ANDROID_JAR" -d build/probes @build/probes.list
  count=0
  while read -r file; do
    class="${file#probes/}"
    class="${class%.java}"
    java -ea -cp "build/probes:build/classes:$ANDROID_JAR" "${class//\//.}" </dev/null
    count=$((count + 1))
  done < build/probes.list
  echo "Passed $count host probes."
fi

if [[ "$variant" == debug && ! -f .debug/debug.keystore ]]; then
  keytool -genkeypair \
    -keystore .debug/debug.keystore \
    -storepass android \
    -keypass android \
    -alias androiddebugkey \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" \
    >/dev/null
fi

"$BUILD_TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk

apk="build/viboard-$variant.apk"
if [[ "$variant" == release ]]; then
  signing=(--ks "$VIBOARD_KEYSTORE" --ks-key-alias "$VIBOARD_KEY_ALIAS"
    --ks-pass env:VIBOARD_STORE_PASSWORD)
  if [[ -n "${VIBOARD_KEY_PASSWORD:-}" ]]; then
    signing+=(--key-pass env:VIBOARD_KEY_PASSWORD)
  fi
else
  signing=(--ks .debug/debug.keystore --ks-pass pass:android --key-pass pass:android)
fi
"$BUILD_TOOLS/apksigner" sign "${signing[@]}" --out "$apk" build/aligned.apk
"$BUILD_TOOLS/zipalign" -c 4 "$apk"
"$BUILD_TOOLS/apksigner" verify "$apk"
echo "APK: $ROOT_DIR/$apk ($VERSION_NAME, $VERSION_CODE)"
