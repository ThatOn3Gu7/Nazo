#!/usr/bin/env python3
"""Build one GitHub release body from the living release ledger and Git history.

A tagged release must have a matching handwritten block in RELEASE_NOTES.md.
Those curated notes are also what Nazo extracts for its in-app update screen.
GitHub readers additionally receive an opt-in, collapsed list of every raw
commit after the previous official release. The workflow passes that exact
range and deliberately excludes rolling snapshot and pre-release tags.

Outside a tagged build, the older commit-derived highlights remain available
for local inspection and historical compatibility.
"""

from __future__ import annotations

import os
from pathlib import Path
import re
import subprocess
import sys

REPO = "ThatOn3Gu7/Nazo"
RANGE_ARG = sys.argv[1] if len(sys.argv) > 1 else ""
DISCLOSURE_LABEL = sys.argv[2] if len(sys.argv) > 2 else ""

# The app looks for these exact markers in GitHub release bodies.
HIGHLIGHTS_START = "<!--NAZO_NOTES_START-->"
HIGHLIGHTS_END = "<!--NAZO_NOTES_END-->"
LEDGER_PATH = Path("RELEASE_NOTES.md")

# Conventional-commit subject: type(optional scope)!: description
COMMIT_RE = re.compile(
    r"^(?P<type>[a-zA-Z]+)(?:\((?P<scope>[^)]*)\))?(?P<bang>!)?:\s*(?P<desc>.+)$"
)
USER_TYPES = {"feat": "New", "fix": "Fixed"}

# Subjects matching these are developer-facing even though they are tagged
# feat/fix—typically refinements to work added in the same unreleased cycle.
INTERNAL_PATTERNS = [
    re.compile(pattern, re.IGNORECASE)
    for pattern in (
        r"\bcompile\b",
        r"\bcompilation\b",
        r"\bbuild break\b",
        r"\bbuild error\b",
        r"\bunresolved\b",
        r"\bimports?\b",
        r"\btypo\b",
        r"\blint\b",
        r"\b@composable\b",
        r"\breattach\b",
        r"\brename\b",
        r"\bsignature\b",
        r"\bparameter\b",
        r"\bcall site\b",
        r"\bdead code\b",
        r"\bunused\b",
        r"\bworkflow\b",
        r"\bci\b",
        r"\bhandoff\b",
        r"\bagents?\.md\b",
    )
]
IDENTIFIER_RE = re.compile(r"\b(?:[a-z]+[A-Z]|[A-Z][a-z]+[A-Z])[A-Za-z]*\b")


def tagged_version() -> str | None:
    """Return the version being released, without its leading ``v``."""
    ref_name = os.environ.get("GITHUB_REF_NAME", "").strip()
    if ref_name.startswith("v"):
        return ref_name.removeprefix("v")

    exact_tag = subprocess.run(
        ["git", "describe", "--tags", "--exact-match", "HEAD"],
        capture_output=True,
        text=True,
    )
    if exact_tag.returncode == 0:
        tag = exact_tag.stdout.strip()
        if tag.startswith("v"):
            return tag.removeprefix("v")
    return None


def ledger_notes(version: str | None) -> str | None:
    """Extract one version's exact handwritten body from the living ledger."""
    if version is None or not LEDGER_PATH.is_file():
        return None

    text = LEDGER_PATH.read_text(encoding="utf-8")
    start_marker = f"<!--NAZO_RELEASE_{version}_START-->"
    end_marker = f"<!--NAZO_RELEASE_{version}_END-->"
    start = text.find(start_marker)
    end = text.find(end_marker)

    if start < 0 or end < 0:
        raise ValueError(
            f"{LEDGER_PATH} has no complete marked block for {version}; "
            "promote the Next release notes before tagging"
        )
    if end <= start:
        raise ValueError(f"Malformed {version} marker order in {LEDGER_PATH}")

    body_start = start + len(start_marker)
    return text[body_start:end].strip()


def git_commits(range_arg: str) -> list[tuple[str, str, str, str]]:
    """Return full hash, short hash, raw subject and raw body for the range."""
    separator = "===COMMIT_SEP==="
    command = [
        "git",
        "log",
        f"--format={separator}%n%H%n%h%n%s%n%b",
    ]
    if range_arg:
        command.append(range_arg)
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(result.stderr.strip() or "git log failed")

    commits: list[tuple[str, str, str, str]] = []
    raw_output = result.stdout.strip()
    if not raw_output:
        return commits
    for raw_commit in raw_output.split(f"{separator}\n")[1:]:
        parts = raw_commit.split("\n", 3)
        if len(parts) >= 3:
            commits.append(
                (
                    parts[0].strip(),
                    parts[1].strip(),
                    parts[2].strip(),
                    parts[3].strip() if len(parts) > 3 else "",
                )
            )
    return commits


def release_note_trailer(body: str) -> str | None:
    """Return the ``Release-Note:`` value from a commit body, if present."""
    for line in body.splitlines():
        stripped = line.strip()
        if stripped.lower().startswith("release-note:"):
            return stripped.split(":", 1)[1].strip()
    return None


def polish(text: str) -> str:
    """Make a commit description read like a sentence for players."""
    text = text.strip().rstrip(".")
    if not text:
        return text
    return text[0].upper() + text[1:]


def collect_highlights(
    commit_list: list[tuple[str, str, str, str]],
) -> dict[str, list[str]]:
    """Build conservative player-facing fallback highlights from commits."""
    groups = {"New": [], "Fixed": []}
    seen = {"New": set(), "Fixed": set()}

    for _full_hash, _short_hash, subject, body in commit_list:
        match = COMMIT_RE.match(subject)
        if not match:
            continue
        commit_type = match.group("type").lower()
        if commit_type not in USER_TYPES:
            continue

        override = release_note_trailer(body)
        if override is not None and override.lower() == "skip":
            continue

        description = match.group("desc")
        if override is None and (
            any(pattern.search(description) for pattern in INTERNAL_PATTERNS)
            or IDENTIFIER_RE.search(description)
        ):
            continue

        label = USER_TYPES[commit_type]
        text = polish(override if override else description)
        key = text.lower()
        if text and key not in seen[label]:
            seen[label].add(key)
            groups[label].append(text)
    return groups


def print_fallback_highlights(
    commit_list: list[tuple[str, str, str, str]],
) -> None:
    """Print a small marked section when no tagged ledger block is selected."""
    highlights = collect_highlights(commit_list)
    print(HIGHLIGHTS_START)
    print("## What's New")
    print()
    if not any(highlights.values()):
        print("Small improvements and under-the-hood fixes.")
    else:
        for label in ("New", "Fixed"):
            items = highlights[label]
            if not items:
                continue
            print(f"### {label}")
            for item in items:
                print(f"- {item}")
            print()
    print(HIGHLIGHTS_END)


def markdown_text(text: str) -> str:
    """Keep a raw subject readable without allowing it to end a Markdown link."""
    return text.replace("\\", "\\\\").replace("[", "\\[").replace("]", "\\]")


def disclosure_base(range_arg: str, label: str = "") -> str:
    if label.strip():
        return label.strip()
    if ".." not in range_arg:
        return "the previous official release"
    base = range_arg.split("..", 1)[0].strip()
    return base or "the previous official release"


def print_commit_disclosure(
    commit_list: list[tuple[str, str, str, str]],
    range_arg: str,
    label: str = "",
) -> None:
    """Append an opt-in GitHub-only list with every commit in the exact range."""
    base = disclosure_base(range_arg, label)
    count = len(commit_list)
    noun = "commit" if count == 1 else "commits"
    print()
    print("<details>")
    print(f"<summary>All commits since {base} ({count} {noun})</summary>")
    print()
    if not commit_list:
        print("No commits in this release.")
    else:
        for full_hash, short_hash, subject, _body in commit_list:
            url = f"https://github.com/{REPO}/commit/{full_hash}"
            print(f"- [`{short_hash}`]({url}) {markdown_text(subject)}")
    print()
    print("</details>")


def main() -> int:
    try:
        commits = git_commits(RANGE_ARG)
        hand_written = ledger_notes(tagged_version())
    except (RuntimeError, ValueError) as error:
        print(f"release notes error: {error}", file=sys.stderr)
        return 1

    if hand_written:
        print(hand_written)
    else:
        print_fallback_highlights(commits)
    print_commit_disclosure(commits, RANGE_ARG, DISCLOSURE_LABEL)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
