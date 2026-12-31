#!/bin/bash
# Checks the Swift code with SwiftFormat and SwiftLint. With --fix, SwiftFormat changes the files first.
# Both tools are downloaded once, at a fixed version and with a known checksum, to build/swift-tools.
set -euo pipefail
cd "$(dirname "$0")/.."

SWIFTFORMAT=0.64.8
SWIFTFORMAT_SHA=0e72c4bbd35c795723fcb1d9baf672eecac1a9569fed1bd8afc2f79f0c0ce67b
SWIFTLINT=0.65.1
SWIFTLINT_SHA=c1e429b0599cf1b516f369a2d9ec04eaf0e436f3c12b637df8851fa52ff694d0

tools="$PWD/build/swift-tools"

install() { # name, version, checksum, url
  local dir="$tools/$1-$2"
  [ -x "$dir/$1" ] && return
  local new
  mkdir -p "$tools"
  new=$(mktemp -d "$tools/new.XXXXXX")
  curl -fsSL --retry 3 -o "$new/$1.zip" "$4"
  echo "$3  $new/$1.zip" | shasum -a 256 -c - >/dev/null
  unzip -q "$new/$1.zip" "$1" -d "$new"
  rm "$new/$1.zip"
  rm -rf "$dir"
  mv "$new" "$dir"
}

install swiftformat "$SWIFTFORMAT" "$SWIFTFORMAT_SHA" \
  "https://github.com/nicklockwood/SwiftFormat/releases/download/$SWIFTFORMAT/swiftformat.zip"
install swiftlint "$SWIFTLINT" "$SWIFTLINT_SHA" \
  "https://github.com/realm/SwiftLint/releases/download/$SWIFTLINT/portable_swiftlint.zip"

swiftformat="$tools/swiftformat-$SWIFTFORMAT/swiftformat"
swiftlint="$tools/swiftlint-$SWIFTLINT/swiftlint"

cd iosApp
if [ "${1:-}" = "--fix" ]; then "$swiftformat" .; fi

# Both run, so that one call shows everything.
red=0
"$swiftformat" --lint . || red=1
"$swiftlint" lint --strict --quiet || red=1
exit $red
