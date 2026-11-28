#!/usr/bin/env python3
"""
Resolves semantic version (vX.Y.Z) and strictly increasing Android versionCode
from existing Git semver tags (v1.3.0 floor) for GitHub Releases history.
"""
from __future__ import annotations

import argparse
import os
import re
import subprocess
import sys
from typing import Iterable, Optional, Tuple

SEMVER_TAG_RE = re.compile(r"^v?(\d+)\.(\d+)\.(\d+)$")
MIN_SERIES: Tuple[int, int, int] = (1, 3, 0)
BASE_VERSION_CODE = 4


def parse_semver(tag: str) -> Optional[Tuple[int, int, int]]:
    m = SEMVER_TAG_RE.match(tag.strip())
    if not m:
        return None
    return (int(m.group(1)), int(m.group(2)), int(m.group(3)))


def resolve_next_version(
    existing_tags: Iterable[str],
    event_name: str = "push",
    ref_type: str = "branch",
    ref_name: str = "main",
    bump_type: str = "patch",
    custom_version: str = "",
    highest_known_code: int = 0,
) -> Tuple[str, int, str]:
    """
    Returns (version_name, version_code, release_tag).
    - Starts series at 1.3.0 (versionCode = 4) if no v1.3.0+ tag exists yet.
    - On branch push or bump_type='patch': increments Z (1.3.0 -> 1.3.1 -> 1.3.2).
    - On bump_type='minor': increments Y and resets Z to 0 (1.3.x -> 1.4.0).
    - On manual tag push (v1.4.0) or bump_type='exact': uses exact semver requested.
    """
    parsed_tags = []
    for raw in existing_tags:
        parsed = parse_semver(raw)
        if parsed is not None and parsed >= MIN_SERIES:
            parsed_tags.append(parsed)

    parsed_tags = sorted(set(parsed_tags))

    if event_name == "push" and ref_type == "tag":
        manual = parse_semver(ref_name)
        if manual is not None:
            prior_count = len([t for t in parsed_tags if t < manual])
            code = max(BASE_VERSION_CODE + prior_count, highest_known_code + 1 if highest_known_code > 0 else 0, BASE_VERSION_CODE)
            v_name = f"{manual[0]}.{manual[1]}.{manual[2]}"
            return v_name, code, f"v{v_name}"

    if bump_type == "exact" and custom_version.strip():
        exact = parse_semver(custom_version)
        if exact is None:
            raise ValueError(f"Invalid custom_version '{custom_version}'. Expected format like 1.4.0")
        prior_count = len([t for t in parsed_tags if t != exact])
        code = max(BASE_VERSION_CODE + prior_count, highest_known_code + 1 if highest_known_code > 0 else 0, BASE_VERSION_CODE)
        v_name = f"{exact[0]}.{exact[1]}.{exact[2]}"
        return v_name, code, f"v{v_name}"

    if not parsed_tags:
        target = MIN_SERIES
        code = max(BASE_VERSION_CODE, highest_known_code + 1 if highest_known_code > 0 else 0)
    else:
        latest = parsed_tags[-1]
        if bump_type == "minor":
            target = (latest[0], latest[1] + 1, 0)
        else:
            target = (latest[0], latest[1], latest[2] + 1)
        code = max(BASE_VERSION_CODE + len(parsed_tags), highest_known_code + 1 if highest_known_code > 0 else 0)

    v_name = f"{target[0]}.{target[1]}.{target[2]}"
    return v_name, code, f"v{v_name}"


def list_git_tags() -> list[str]:
    result = subprocess.run(
        ["git", "tag", "-l"],
        check=False,
        capture_output=True,
        text=True,
    )
    if result.returncode != 0:
        return []
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--event-name", default=os.getenv("GITHUB_EVENT_NAME", "push"))
    parser.add_argument("--ref-type", default=os.getenv("GITHUB_REF_TYPE", "branch"))
    parser.add_argument("--ref-name", default=os.getenv("GITHUB_REF_NAME", "main"))
    parser.add_argument("--bump-type", default="patch")
    parser.add_argument("--custom-version", default="")
    parser.add_argument("--highest-known-code", type=int, default=0)
    args = parser.parse_args()

    tags = list_git_tags()
    v_name, v_code, r_tag = resolve_next_version(
        existing_tags=tags,
        event_name=args.event_name,
        ref_type=args.ref_type,
        ref_name=args.ref_name,
        bump_type=args.bump_type,
        custom_version=args.custom_version,
        highest_known_code=args.highest_known_code,
    )

    github_env = os.getenv("GITHUB_ENV")
    if github_env:
        with open(github_env, "a", encoding="utf-8") as fh:
            fh.write(f"APP_VERSION_NAME={v_name}\n")
            fh.write(f"APP_VERSION_CODE={v_code}\n")
            fh.write(f"APP_RELEASE_TAG={r_tag}\n")

    print(f"Resolved version: {r_tag} (versionName={v_name}, versionCode={v_code})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
