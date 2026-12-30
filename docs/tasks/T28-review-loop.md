# T28 · Review loop
Read: `workflow.md`

One agent reviews a branch, another fixes the findings, the first reviews again. What is left after the second review goes to a person.

Done when:
- [x] `tools/review_loop.py` does two reviews with one fix between them, and never pushes
- [x] A failed agent or a red check is never reported as a clean review
- [x] Its logic has tests, with scripted agents
- [x] It ran once on a real branch: on T5 it found two wrong statements, fixed them, and the second review was clean
