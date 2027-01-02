# T35 · A skill that builds a feature
One command that takes a task from its file to the merge, the way we do it by hand now.

Read: `workflow.md`, [T34](T34-rules.md).

## Proposal, to discuss
`.claude/skills/feature/SKILL.md`, started only by me: `/feature T19`.

1. Read the task, its spec and the docs it names. Are the tasks it waits for done?
2. Ask everything at once, with the answer it takes if none comes.
3. Plan. `planner` for more than a few files.
4. Own worktree and branch.
5. Tests from the spec first, then shared code, then both UIs.
6. All checks, and a look at what changed: UI tests, Maestro pictures.
7. PR that says what was not checked. Review loop. CI.
8. Merge when CI is green on both platforms and the second review has nothing left. Otherwise ask.
9. Write the row of [T33](T33-measure-agent-work.md).

Smaller skills only if the same steps come back often: `write-adr`, `add-screen`. `swiftui-observable-wrapper` is probably a rule, not a skill.

## Do
- [x] Decide who writes the first version: the agent. I read and review every skill before it is merged
- [ ] Decide where it stops and waits for me
- [ ] Write it, and move the steps out of `workflow.md` so that they are in one place
- [ ] Use it for one real task
