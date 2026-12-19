#!/usr/bin/env python3
"""Block secrets from reaching this public repository.

Rules live in scripts/secret-patterns.json (shared with Shroud's engine:git).

Usage:
  secret-scan.py --staged         added lines and paths in the git index (pre-commit hook)
  secret-scan.py --range A..B     added lines and paths in every commit of A..B (pull requests)
  secret-scan.py --all            every tracked file (pushes to main)
  secret-scan.py FILE...          the given files

Exit codes: 0 clean, 1 secrets found, 2 usage or git error.
Matched values are never printed in full.
"""

import fnmatch
import json
import os
import re
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RULES_FILE = os.path.join(HERE, "secret-patterns.json")
MAX_FILE_BYTES = 2 * 1024 * 1024


def load_rules():
    with open(RULES_FILE, encoding="utf-8") as f:
        data = json.load(f)
    rules = [(r["id"], r["description"], re.compile(r["regex"])) for r in data["rules"]]
    return rules, data["forbiddenPaths"], set(data.get("allowedPaths", []))


def git(*args):
    result = subprocess.run(
        ["git", "-c", "core.quotePath=false", *args],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    if result.returncode != 0:
        sys.stderr.write(result.stderr.decode("utf-8", "replace"))
        sys.exit(2)
    return result.stdout.decode("utf-8", "replace")


def redact(value):
    return value[:4] + "*" * min(len(value) - 4, 12) if len(value) > 8 else "*" * len(value)


def path_finding(path, forbidden, allowed):
    name = path.rsplit("/", 1)[-1]
    if name in allowed or path in allowed:
        return None
    for entry in forbidden:
        glob = entry["glob"]
        target = path if "/" in glob else name
        if fnmatch.fnmatchcase(target, glob):
            return entry["id"]
    return None


def scan_line(line, rules):
    for rule_id, description, pattern in rules:
        match = pattern.search(line)
        if match:
            yield rule_id, description, match.group(0)


def scan_diff(diff_text, rules, forbidden, allowed, findings):
    """Parse `git diff/log -p --unified=0` output and scan added lines."""
    commit = ""
    path = None
    line_no = 0
    for raw in diff_text.splitlines():
        if raw.startswith("commit:"):
            commit = raw[len("commit:"):][:8]
            continue
        if raw.startswith("+++ "):
            target = raw[4:]
            path = target[2:] if target.startswith("b/") else None
            if path:
                rule_id = path_finding(path, forbidden, allowed)
                if rule_id:
                    findings.append((path, 0, commit, rule_id, "File must not be committed", ""))
            continue
        if raw.startswith("@@"):
            m = re.search(r"\+(\d+)", raw)
            line_no = int(m.group(1)) if m else 0
            continue
        if path is None:
            continue
        if raw.startswith("+"):
            for rule_id, description, value in scan_line(raw[1:], rules):
                findings.append((path, line_no, commit, rule_id, description, value))
            line_no += 1


def scan_paths_only(paths, forbidden, allowed, findings, commit=""):
    for path in paths:
        rule_id = path_finding(path, forbidden, allowed)
        if rule_id:
            findings.append((path, 0, commit, rule_id, "File must not be committed", ""))


def scan_files(paths, rules, forbidden, allowed, findings):
    scan_paths_only(paths, forbidden, allowed, findings)
    for path in paths:
        if not os.path.isfile(path) or os.path.getsize(path) > MAX_FILE_BYTES:
            continue
        with open(path, "rb") as f:
            data = f.read()
        if b"\0" in data[:8192]:
            continue
        for line_no, line in enumerate(data.decode("utf-8", "replace").splitlines(), start=1):
            for rule_id, description, value in scan_line(line, rules):
                findings.append((path, line_no, "", rule_id, description, value))


DIFF_FLAGS = ["--no-color", "--no-ext-diff", "--unified=0", "--no-renames"]


def main(argv):
    if not argv or argv[0] in ("-h", "--help"):
        print(__doc__.strip())
        return 0 if argv else 2

    rules, forbidden, allowed = load_rules()
    findings = []

    if argv[0] == "--staged":
        # Binary files show up as "Binary files ... differ" with no +++ line,
        # so check the staged paths separately as well.
        names = git("diff", "--cached", "--name-only", "--diff-filter=ACMR", "-z").split("\0")
        scan_paths_only([n for n in names if n], forbidden, allowed, findings)
        scan_diff(git("diff", "--cached", *DIFF_FLAGS), rules, [], allowed, findings)
    elif argv[0] == "--range" and len(argv) == 2:
        log = git("log", "-p", "--format=commit:%H", *DIFF_FLAGS, argv[1])
        scan_diff(log, rules, [], allowed, findings)
        names = git("log", "--format=", "--name-only", "--diff-filter=ACMR", "--no-renames", argv[1])
        scan_paths_only(sorted({n for n in names.splitlines() if n}), forbidden, allowed, findings)
    elif argv[0] == "--all":
        tracked = [p for p in git("ls-files", "-z").split("\0") if p]
        scan_files(tracked, rules, forbidden, allowed, findings)
    elif argv[0].startswith("-"):
        print(__doc__.strip(), file=sys.stderr)
        return 2
    else:
        scan_files(argv, rules, forbidden, allowed, findings)

    seen = set()
    for path, line_no, commit, rule_id, description, value in findings:
        key = (path, line_no, commit, rule_id)
        if key in seen:
            continue
        seen.add(key)
        where = f"{path}:{line_no}" if line_no else path
        if commit:
            where += f" (commit {commit})"
        shown = f" [{redact(value)}]" if value else ""
        print(f"SECRET {where}: {rule_id}: {description}{shown}")

    if seen:
        print(
            f"\n{len(seen)} possible secret(s) found. Remove them before committing."
            "\nIf a real secret was already pushed, revoke or rotate it first: this repository is public."
            "\nSee docs/SECURITY.md.",
            file=sys.stderr,
        )
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
