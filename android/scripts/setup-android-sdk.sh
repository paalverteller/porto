#!/usr/bin/env bash
set -euo pipefail
SDK="${ANDROID_HOME:-$HOME/android-sdk}"
mkdir -p "$SDK/cmdline-tools"
if [ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]; then
  tmp="$(mktemp -d)"
  wget -q -O "$tmp/cmd.zip" https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q "$tmp/cmd.zip" -d "$tmp"
  rm -rf "$SDK/cmdline-tools/latest"
  mkdir -p "$SDK/cmdline-tools/latest"
  mv "$tmp/cmdline-tools/"* "$SDK/cmdline-tools/latest/"
  rm -rf "$tmp"
fi
yes | "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" --licenses >/dev/null || true
"$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" "platforms;android-37.1" "build-tools;36.0.0" "platform-tools"
echo "export ANDROID_HOME=$SDK" >> "$HOME/.bashrc"
echo "SDK ready at $SDK"
