"""python3 -m unittest discover tools"""

import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import review_loop

BUG = {"severity": "major", "file": "a.txt", "line": 1, "problem": "wrong", "fix": "right"}
TYPO = {**BUG, "severity": "minor"}


def found(*findings):
    return {"findings": list(findings), "checked": "everything"}


class LoopTest(unittest.TestCase):
    """A real git repository, with scripted answers in place of the agents and the checks."""

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.git("init", "-q", "-b", "main")
        self.git("config", "user.name", "test")
        self.git("config", "user.email", "test@example.com")
        self.git("config", "commit.gpgsign", "false")
        self.commit("a.txt", "one")
        self.git("checkout", "-q", "-b", "task")
        self.commit("a.txt", "two")
        self.said = []

    def git(self, *args):
        done = subprocess.run(["git", *args], cwd=self.root, check=True, capture_output=True, text=True)
        return done.stdout.strip()

    def commit(self, name, text):
        (self.root / name).write_text(text)
        self.git("add", "-A")
        self.git("commit", "-q", "-m", text)

    def loop(self, reviews, checks=(None,), may_fix=True):
        def agent(root, prompt, tools, schema, agent=None):
            if agent == "reviewer":
                return reviews.pop(0)
            (root / "a.txt").write_text("fixed")
            return {"fixed": ["a.txt"], "not_fixed": []}

        with patch.object(review_loop, "run_agent", side_effect=agent) as self.agent, \
                patch.object(review_loop, "run_checks", side_effect=list(checks)):
            return review_loop.run_loop(self.root, "main", may_fix, say=self.said.append)

    def test_no_findings_changes_nothing(self):
        self.assertEqual(0, self.loop([found()]))
        self.assertEqual("two", self.git("log", "-1", "--format=%s"))

    def test_a_fixed_finding_is_committed_and_reviewed_again(self):
        self.assertEqual(0, self.loop([found(BUG), found()]))
        self.assertEqual("Fix review findings", self.git("log", "-1", "--format=%s"))
        self.assertIn('"problem": "wrong"', self.agent.call_args.args[1])

    def test_findings_of_the_second_review_go_to_the_person(self):
        self.assertEqual(1, self.loop([found(BUG), found(TYPO, BUG)]))
        report = self.said[-1]
        self.assertIn("please look at these yourself", report)
        self.assertLess(report.index("[major]"), report.index("[minor]"))

    def test_red_checks_get_one_more_try(self):
        self.assertEqual(0, self.loop([found(BUG), found()], checks=["red", None]))

    def test_checks_that_stay_red_are_not_committed(self):
        self.assertEqual(1, self.loop([found(BUG)], checks=["red", "red"]))
        self.assertEqual("two", self.git("log", "-1", "--format=%s"))
        self.assertIn("a.txt", self.git("status", "--porcelain"))

    def test_no_fix_only_reports(self):
        self.assertEqual(1, self.loop([found(BUG)], may_fix=False))
        self.assertEqual("", self.git("status", "--porcelain"))

    def test_it_refuses_main_and_uncommitted_work(self):
        (self.root / "a.txt").write_text("three")
        with self.assertRaises(review_loop.LoopError):
            self.loop([])
        self.git("checkout", "-q", "--", ".")
        self.git("checkout", "-q", "main")
        with self.assertRaises(review_loop.LoopError):
            self.loop([])


class AnswerTest(unittest.TestCase):
    def test_the_structured_output_is_the_answer(self):
        self.assertEqual(found(), review_loop.parse_answer(json.dumps({"structured_output": found()})))

    def test_a_failed_agent_is_never_a_clean_review(self):
        for output in ("", "not json", '{"is_error": true, "result": "limit"}', '{"result": "fine"}'):
            with self.assertRaises(review_loop.LoopError):
                review_loop.parse_answer(output)


if __name__ == "__main__":
    unittest.main()
