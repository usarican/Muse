# T33 · Measure how well the agents work
Before any rule or skill is written, so that we can tell whether it helps.

Read: `workflow.md`, [T30](T30-faster-tasks.md).

## Known so far
- 27 pull requests were merged from 28 to 31 Dec 2026. Half of them were open for more than 5 hours. Most of that was waiting, not work ([T30](T30-faster-tasks.md)).
- Findings of the review loop are printed and then lost. Only the fixes are in the commits.

## Proposal, to discuss
For each task, a script in `tools/` writes one row:

| Number | From |
| --- | --- |
| Findings of the first review, by severity | `tools/review_loop.py`, which has to save them |
| Findings left after the second review | the same |
| CI green at the first push, without counting "no runner" | `gh run list` |
| Hours from the first commit to the merge | `git`, `gh pr view` |
| Corrections by me: messages that change what was built | by hand, one number |
| Tokens and time | open: `claude -p --output-format json` gives the cost of one run. For normal sessions the docs name OpenTelemetry |

Not measured: lines of code, or the number of tasks. Both go up without the work being better.

## Do
- [x] Decide what matters most: quality and my time. Speed comes after them
- [ ] The review loop saves its findings
- [ ] The script, with tests, and the row of each task since T14 as the starting point
- [ ] Group the findings we already know. What came up twice becomes a candidate for [T34](T34-rules.md)
