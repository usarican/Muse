# Workflow

Agents write most of the code. I decide, write or approve the specs, and check the result. The goal is to ship, and to understand every part of what ships.

## One task

1. Pick a task whose dependencies are done: [tasks/README.md](tasks/README.md).
2. Predict: which files will appear, and what is the hard part?
3. The agent reads `CLAUDE.md`, the task, and the docs the task names. For anything bigger than a few files, `planner` first.
4. One branch and one PR per task. Branch: `t-6-core-network`, the task number and a short name.
5. `reviewer` looks at the diff with a clean context.
6. I read every line. A line I cannot explain does not get merged.

## In parallel

- One agent per task, each in its own git worktree: `git worktree add ../muse-t6 -b t-6-core-network`.
- Only tasks with no dependency between them: see the graph in [tasks/README.md](tasks/README.md).
- `settings.gradle.kts`, `libs.versions.toml` and `docs/tasks/` are touched by everyone. Keep those edits small and rebase often.
- After T13 the contracts in `presentation` are frozen. Changing one is its own PR.

## By hand

The first of each is mine, without an agent: CI job, detekt and ktlint setup, unit test, Compose UI test, XCUITest, skill. After that, break it on purpose and fix it for 15 minutes before asking.

I am finished learning this when I can build a lint and test CI in 30 minutes without AI, explain each line in the build and workflow files, and find the problem in a red iOS build log.

## What is in `.claude/`

| Part | Job |
| --- | --- |
| `agents/planner.md` | Turns a task into a short plan, writes no code |
| `agents/test-writer.md` | Writes tests from the spec, not from the implementation |
| `agents/reviewer.md` | Reviews a diff against the rules, changes nothing |
| `hooks/format.sh` | After an edit: formats that file with ktlint or SwiftFormat, if installed |
| `hooks/check.sh` | Before the agent stops: runs detekt (once set up) and the shared tests if Kotlin changed |

Skills come later. After the first finished feature we write them from real code: `kmp-feature`, `swiftui-observable-wrapper`, `write-adr`.
