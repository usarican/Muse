# Workflow

Agents write most of the code. I decide, write or approve the specs, and check the result. The goal is to ship, and to understand every part of what ships.

## One task

1. Pick a task whose dependencies are done: [tasks/README.md](tasks/README.md).
2. Predict: which files will appear, and what is the hard part?
3. The agent reads `CLAUDE.md`, the task, and the docs the task names. For anything bigger than a few files, `planner` first.
4. One branch and one PR per task. Branch: `t-6-core-network`, the task number and a short name.
5. `python3 tools/review_loop.py`: `reviewer` looks at the diff with a clean context, a second agent fixes what it found, and the reviewer looks again. What is still open then comes to me.
6. CI is green on both platforms and nothing is open: the agent merges and tells me. Otherwise it asks.
7. I read every line. A line I cannot explain becomes a question, or a new task.

## In parallel

- One agent per task, each in its own git worktree: `git worktree add ../muse-t6 -b t-6-core-network`.
- Only tasks with no dependency between them: see the graph in [tasks/README.md](tasks/README.md).
- `settings.gradle.kts`, `libs.versions.toml` and `docs/tasks/` are touched by everyone. Keep those edits small and rebase often.
- After T13 the contracts in `presentation` are frozen. Changing one is its own PR.

## The review loop

`tools/review_loop.py` runs on my machine, on the branch of a task with everything committed. It needs the `claude` command, and uses my own plan.

1. The reviewer can only read. No findings: done.
2. Another agent gets the findings and edits files. It cannot run commands.
3. The script runs lint and the tests. Red: one more try. Still red: nothing is committed, and I look.
4. The fixes become one local commit. The script never pushes or merges.
5. The second review. Findings that are left are printed for me, and the exit code is 1.

It is not part of CI: the repo is public, and a job there would need a key. The tests of the script: `python3 -m unittest discover tools`.

## By hand

The first unit test is mine, without an agent. Skills and rules are written by the agent, and I review each one before it is merged. The first Compose UI test and the first XCUITest went to the agent in [T20](tasks/T20-ui-tests.md). After that, break it on purpose and fix it for 15 minutes before asking.

I am finished learning this when I can build a lint and test CI in 30 minutes without AI, explain each line in the build and workflow files, and find the problem in a red iOS build log.

## What is in `.claude/`

| Part | Job |
| --- | --- |
| `agents/planner.md` | Turns a task into a short plan, writes no code |
| `agents/test-writer.md` | Writes tests from the spec, not from the implementation |
| `agents/reviewer.md` | Reviews a diff against the rules, changes nothing |
| `hooks/format.sh` | After an edit: formats that file with ktlint or SwiftFormat, if installed |
| `hooks/check.sh` | Before the agent stops: runs detekt, ktlint and the shared tests if Kotlin changed |

Rules and skills come next: [T33](tasks/T33-measure-agent-work.md) to [T36](tasks/T36-compare-skills.md).
