#!/usr/bin/env python3
"""Turns Kover's XML report into a table for the pull request and the data of the README badge.

    ./gradlew :koverXmlReport
    python3 tools/coverage.py [--out FOLDER]

Prints the table. With --out it also writes coverage.md and coverage.json (shields.io endpoint) there.
"""

import argparse
import json
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

REPORT = Path(__file__).resolve().parent.parent / "build/reports/kover/report.xml"
ROOT = "com/ibrahimutkusarican/muse/"


def module(package):
    """The package …/muse/core/data/x is core:data, …/muse/presentation/search is presentation. The rest is sharedLogic."""
    parts = (package + "/").removeprefix(ROOT).strip("/").split("/")
    if parts[0] == "core" and len(parts) > 1:
        return f"core:{parts[1]}"
    return "presentation" if parts[0] == "presentation" else "sharedLogic"


def read(report):
    """Covered and all lines of each module."""
    lines = {}
    for package in ElementTree.parse(report).getroot().findall("package"):
        for counter in package.findall("counter"):
            if counter.get("type") == "LINE":
                covered, missed = int(counter.get("covered")), int(counter.get("missed"))
                before = lines.get(module(package.get("name")), (0, 0))
                lines[module(package.get("name"))] = (before[0] + covered, before[1] + covered + missed)
    if not sum(total for _, total in lines.values()):
        raise ValueError(f"No lines in {report}")
    return lines


def percent(covered, total):
    # Rounded down, so that 100% means every line.
    return f"{covered * 100 // total}%" if total else "–"


def total(lines):
    return tuple(sum(column) for column in zip(*lines.values()))


def table(lines):
    rows = [f"| {name} | {percent(*lines[name])} | {lines[name][0]} of {lines[name][1]} |" for name in sorted(lines)]
    return "\n".join([
        f"### Coverage of the shared code: {percent(*total(lines))}",
        "",
        "| Module | Lines | |",
        "| --- | --- | --- |",
        *rows,
        "",
        "From the shared tests on the JVM. Code written by Room, iOS code and the Android app are not counted.",
        "",
    ])


def badge(lines):
    covered, every = total(lines)
    share = covered * 100 / every
    color = "brightgreen" if share >= 80 else "yellow" if share >= 60 else "red"
    return {"schemaVersion": 1, "label": "shared code coverage", "message": percent(covered, every), "color": color}


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--report", type=Path, default=REPORT)
    parser.add_argument("--out", type=Path)
    options = parser.parse_args()
    if not options.report.is_file():
        sys.exit(f"{options.report} is missing. Run ./gradlew :koverXmlReport first.")
    lines = read(options.report)
    print(table(lines))
    if options.out:
        options.out.mkdir(parents=True, exist_ok=True)
        (options.out / "coverage.md").write_text(table(lines), encoding="utf-8")
        (options.out / "coverage.json").write_text(json.dumps(badge(lines)), encoding="utf-8")


if __name__ == "__main__":
    main()
