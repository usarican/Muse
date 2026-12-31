"""python3 -m unittest discover tools"""

import tempfile
import unittest
from pathlib import Path

import coverage


def report(**packages):
    body = "".join(
        f'<package name="{coverage.ROOT}{name.replace("_", "/")}">'
        f'<counter type="BRANCH" missed="99" covered="0"/><counter type="LINE" missed="{missed}" covered="{covered}"/>'
        "</package>"
        for name, (covered, missed) in packages.items()
    )
    return f'<report name="all">{body}<counter type="LINE" missed="1" covered="1"/></report>'


class CoverageTest(unittest.TestCase):
    def read(self, xml):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "report.xml"
            path.write_text(xml)
            return coverage.read(path)

    def test_packages_are_added_up_by_module(self):
        lines = self.read(report(core_network=(4, 1), core_network_dto=(6, 0), presentation_search=(3, 1)))
        self.assertEqual({"core:network": (10, 11), "presentation": (3, 4)}, lines)

    def test_the_root_package_is_shared_logic(self):
        self.assertEqual("sharedLogic", coverage.module(coverage.ROOT.rstrip("/")))

    def test_almost_everything_is_not_100_percent(self):
        self.assertEqual("99%", coverage.percent(999, 1000))

    def test_the_table_has_the_total_and_every_module(self):
        text = coverage.table({"core:data": (1, 2), "core:ai": (2, 2)})
        self.assertIn("shared code: 75%", text)
        self.assertIn("| core:data | 50% | 1 of 2 |", text)

    def test_the_badge_turns_red_with_low_coverage(self):
        self.assertEqual("red", coverage.badge({"a": (1, 2)})["color"])
        self.assertEqual("brightgreen", coverage.badge({"a": (4, 5)})["color"])

    def test_an_empty_report_is_an_error(self):
        with self.assertRaises(ValueError):
            self.read("<report/>")


if __name__ == "__main__":
    unittest.main()
