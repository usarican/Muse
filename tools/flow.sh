#!/bin/sh
# Runs a Maestro flow against the debug build of Muse that is installed on a device.
#
#     tools/flow.sh DEVICE [FLOW]
#
# DEVICE is a name from `adb devices`, or the id of a booted simulator from `xcrun simctl list devices booted`.
# The flow deletes the data of Muse on that device first. Pictures and logs go to build/flows.
set -eu

root=$(cd "$(dirname "$0")/.." && pwd)
device=${1:?"Which device? See the top of this script."}
flow=${2:-favorite}
maestro=$(command -v maestro || echo "$HOME/.maestro/bin/maestro")

case $device in
    ????????-????-????-????-????????????) app=com.ibrahimutkusarican.muse.Muse ;; # a simulator
    *) app=com.ibrahimutkusarican.muse ;;
esac

export MAESTRO_CLI_NO_ANALYTICS=1
mkdir -p "$root/build/flows"
exec "$maestro" --device "$device" test --test-output-dir="$root/build/flows" -e APP_ID="$app" \
    "$root/.maestro/$flow.yaml"
