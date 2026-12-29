"""Summarize Surefire scenarios and identify the exact CI run in Allure."""
import os
from pathlib import Path
from xml.etree import ElementTree

reports = list(Path("target/surefire-reports").glob("TEST-*.xml"))
if not reports:
    raise SystemExit("No Surefire XML reports found")

suites = [ElementTree.parse(path).getroot() for path in reports]
total, failures, errors, skipped = [
    sum(int(suite.attrib[key]) for suite in suites)
    for key in ("tests", "failures", "errors", "skipped")
]
passed = total - failures - errors - skipped
target = os.environ["API_TARGET"]
scope = os.environ["API_SUITE"]
with Path(os.environ["GITHUB_STEP_SUMMARY"]).open("a", encoding="utf-8") as summary:
    print(f"## API checks · {target} · {scope}\n", file=summary)
    print("| Scenarios | Passed | Failures | Errors | Skipped |", file=summary)
    print("|---:|---:|---:|---:|---:|", file=summary)
    print(f"| {total} | {passed} | {failures} | {errors} | {skipped} |", file=summary)

results = Path("target/allure-results")
if total == 0 or len(list(results.glob("*-result.json"))) != total:
    raise SystemExit("Expected one Allure result per Surefire scenario and at least one scenario")

results.joinpath("environment.properties").write_text(
    f"Target={target}\nSuite={scope}\nCommit={os.environ['GITHUB_SHA']}\n"
    f"Run={os.environ['GITHUB_SERVER_URL']}/{os.environ['GITHUB_REPOSITORY']}"
    f"/actions/runs/{os.environ['GITHUB_RUN_ID']}\n",
    encoding="utf-8",
)
