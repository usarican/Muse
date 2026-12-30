# T30 · Make tasks faster
Tasks take long from start to merge. This is where the time goes and what to change.

Read: `workflow.md`

## Measured
One agent session on 30 Dec 2026, about 18 hours, mostly T5, T10, T11, T14, T15 and T16. From the timestamps of its log.

| Where | Time |
| --- | --- |
| Nobody works: a question or a PR waits for an answer, or the plan's usage limit is reached | about 16 h |
| The agent thinks and writes | 42 min |
| The app is driven by hand in an emulator or simulator, to look at every state | 40 min |
| Gradle | 27 min |
| Xcode builds | 11 min |
| Other commands | 9 min |

- T14, T15 and T16 took 25 to 30 minutes of work each. Looking at the app was half of T16.
- CI added more than an hour: a GitHub incident kept the first runs in the queue.
- `org.gradle.parallel=true` does not help: all checks from scratch took 11 s with it and 12 s without.
- The Mac has 16 GB, and 23 GB of swap were in use. Its effect on the builds was not measured.

## Do
- [ ] Less waiting: the agent collects its questions and asks them once, before it starts. It says which answer it takes if none comes, and goes on with the next task
- [ ] Less waiting: agree on what may be merged without asking, for example CI green and nothing left from the second review
- [ ] Less driving by hand: the states of each screen are UI tests ([T20](T20-ui-tests.md)), so an agent looks only at what it changed
- [ ] Until then, one script for each platform in `tools/` that opens the app, goes through the screens and saves pictures. Each task wrote its own so far
- [ ] A switch in debug builds for "offline" and "the Guide fails". Both need a temporary code change today
- [ ] Measure a build with and without the emulator, the simulator and the IDEs open
- [ ] Measure two tasks again and write the numbers here
