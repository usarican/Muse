#!/bin/bash
# Before the agent stops: if Kotlin changed, run detekt (once T5 has set it up) and the shared tests.
command -v python3 >/dev/null || exit 0
active=$(python3 -c 'import json,sys; print(json.load(sys.stdin).get("stop_hook_active", False))' 2>/dev/null)
[ "$active" = "True" ] && exit 0   # already sent back once: do not loop

cd "$CLAUDE_PROJECT_DIR" || exit 0
git status --porcelain --untracked-files=all | grep -qE '\.(kt|kts|toml)"?$' || exit 0

tasks=(testAndroidHostTest)
grep -q detekt gradle/libs.versions.toml && tasks=(detekt "${tasks[@]}")

if ! out=$(./gradlew "${tasks[@]}" --quiet 2>&1); then
  echo "Failed: ./gradlew ${tasks[*]}" >&2
  echo "$out" | tail -40 >&2
  exit 2
fi
