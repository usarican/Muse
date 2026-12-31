# T34 · Rules for parts of the code
`.claude/rules/*.md` with `paths` load only when the agent works with a matching file. So a rule about Compose costs nothing while it writes Swift.

Read: `workflow.md`, the result of [T33](T33-measure-agent-work.md).

## Proposal, to discuss
Where something belongs:

| Place | For |
| --- | --- |
| `CLAUDE.md` | What every task needs. Stays short |
| Rule | What holds for some files |
| Skill | Work in steps ([T35](T35-feature-skill.md)) |
| Hook, lint, test | What must never be skipped. Better than a rule whenever it is possible |
| `docs/` | The reasons. A rule links there and repeats nothing |

Candidates, each with something that went wrong before:

| Rule | Paths | Seen in |
| --- | --- | --- |
| Compose | `androidApp/**/ui/**` | One `NavDisplay`: two crashed when a setting changed (T22) |
| SwiftUI | `iosApp/iosApp/**` | An `if/else` around a screen lost its state (T22) |
| Tests | `**/*Test.kt`, `iosApp/iosApp*Tests/**` | A check that could not fail (T32). Break the code once to see the test fail |
| Data | `core/data/**`, `core/database/**` | Undo after the cache was cleared (T31) |

## Do
- [ ] Agree on the list. A rule without a mistake behind it is not written
- [ ] Write them, each at most one page
- [ ] See each one load for a matching file, and not for another
