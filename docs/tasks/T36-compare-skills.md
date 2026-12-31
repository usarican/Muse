# T36 · Do the rules and the skill help?
Read: the results of [T33](T33-measure-agent-work.md), [T34](T34-rules.md) and [T35](T35-feature-skill.md).

## Proposal, to discuss
- Take two or three finished tasks, small and different: for example a bug (T31), a screen, a test task.
- Start each from the commit before it, once with the rules and the skill, once without. Same model, same prompt, a clean context. Nothing is pushed.
- The tests that the real task added are the judge. The agent does not see them. Then the reviewer looks at both, without knowing which is which.
- Compare the numbers of T33.

Limits: the runs use my plan. Two or three tasks show a large difference, not a small one. The agent can find the real solution in the git history, so the copy must not contain it.

Tools to look at: the evals of `skill-creator` compare pass rate, time and tokens with and without a skill. `claude plugin eval` is made for plugins; whether it takes a single skill folder is not confirmed.

## Do
- [ ] Agree on the tasks and on what counts as better, before the first run
- [ ] Run and write down the numbers
- [ ] Delete every rule and skill that made no difference
- [ ] An ADR with the decision
