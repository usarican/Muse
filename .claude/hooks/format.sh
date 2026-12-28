#!/bin/bash
# After an edit: format that one file. Does nothing if the formatter is not installed.
command -v python3 >/dev/null || exit 0
file=$(python3 -c 'import json,sys; print(json.load(sys.stdin).get("tool_input",{}).get("file_path",""))' 2>/dev/null)
[ -f "$file" ] || exit 0

case "$file" in
  *.kt|*.kts) command -v ktlint >/dev/null || exit 0; out=$(ktlint --format "$file" 2>&1) ;;
  *.swift) command -v swiftformat >/dev/null || exit 0; out=$(swiftformat "$file" 2>&1) ;;
  *) exit 0 ;;
esac || { echo "$out" | tail -20 >&2; exit 2; }  # exit 2 shows the output to the agent
