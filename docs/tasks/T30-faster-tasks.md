# T30 · Make tasks faster
Tasks take long from start to merge. This is where the time goes and what to change.

Read: `workflow.md`

## Measured
One agent session on 30 Dec 2026, about 18 hours, mostly T5, T10, T11, T14, T15 and T16. From the timestamps of its log.

| Where | Time |
| --- | --- |
| Nobody works: a question or a PR waits for an answer, the plan's usage limit is reached, or the Mac sleeps | about 16 h |
| The agent thinks and writes | 42 min |
| The app is driven by hand in an emulator or simulator, to look at every state | 40 min |
| Gradle | 27 min |
| Xcode builds | 11 min |
| Other commands | 9 min |

- **The Mac was asleep for 12 of these hours**, by its own log (`pmset -g log`), also on the charger with the lid open. It is set to sleep after one minute without use, and then wakes only every 15 minutes or so. Work that runs then stops with it: one test of 30 seconds took 16 minutes. How much of the 12 hours was work standing still, and how much was waiting anyway, is not known.
- T14, T15 and T16 took 25 to 30 minutes of work each. Looking at the app was half of T16.
- CI added more than an hour: a GitHub incident kept the first runs in the queue.
- `org.gradle.parallel=true` does not help: all checks from scratch took 11 s with it and 12 s without.
- The Mac has 16 GB, and 23 GB of swap were in use. Its effect on the builds was not measured.

## Do
- [ ] Keep the Mac awake while an agent works: `caffeinate -s` around long commands and in `tools/review_loop.py`, or for the whole session. `-i` alone was not enough. `-s` works only on the charger
- [ ] Less waiting: the agent collects its questions and asks them once, before it starts. It says which answer it takes if none comes, and goes on with the next task
- [x] Less waiting: a pull request is merged without asking when CI is green on both platforms and the second review has nothing left. Otherwise the agent asks
- [ ] Less driving by hand: the states of each screen are UI tests ([T20](T20-ui-tests.md)), so an agent looks only at what it changed
- [ ] One Maestro flow that goes through the screens and saves pictures, on both platforms ([ADR 0011](../adr/0011-ui-test-tools.md)). Each task wrote its own script so far
- [ ] A switch in debug builds for "offline" and "the Guide fails". Both need a temporary code change today
- [ ] Measure a build with and without the emulator, the simulator and the IDEs open
- [ ] Measure two tasks again and write the numbers here
