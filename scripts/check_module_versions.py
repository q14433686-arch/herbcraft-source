#!/usr/bin/env python3
"""Keep Gradle, Fabric metadata, README, and the built-JAR audit in sync."""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULES = {
    "core": "herbcraft",
    "alchemy": "herbcraft_alchemy",
    "cuisine": "herbcraft_cuisine",
}
BUILD_VERSION_PATTERN = re.compile(
    r"version\s*=\s*\[\s*'core'\s*:\s*'([^']+)'\s*,\s*'alchemy'\s*:\s*'([^']+)'\s*,\s*'cuisine'\s*:\s*'([^']+)'\s*,?\s*\]\s*\[\s*project\.name\s*\]",
    re.DOTALL,
)


def version_tuple(value: str) -> tuple[int, ...]:
    try:
        return tuple(int(part) for part in value.split("."))
    except ValueError as error:
        raise ValueError(f"unsupported non-numeric module version: {value}") from error


def require(condition: bool, message: str, errors: list[str]) -> None:
    if not condition:
        errors.append(message)


def main() -> int:
    errors: list[str] = []
    build_script = (ROOT / "build.gradle").read_text(encoding="utf-8")
    version_match = BUILD_VERSION_PATTERN.search(build_script)
    if version_match is None:
        print("FAIL - could not find the module version expression in build.gradle")
        return 1

    core_version, alchemy_version, cuisine_version = version_match.groups()
    expected_versions = {
        "core": core_version,
        "alchemy": alchemy_version,
        "cuisine": cuisine_version,
    }
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    jar_audit = (ROOT / "scripts/verify_built_jars.py").read_text(encoding="utf-8")

    for module, mod_id in MODULES.items():
        metadata_path = ROOT / module / "src/main/resources/fabric.mod.json"
        metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
        expected_version = expected_versions[module]
        require(metadata.get("id") == mod_id, f"{metadata_path}: mod id should be {mod_id}", errors)
        require(
            metadata.get("version") == expected_version,
            f"{metadata_path}: version {metadata.get('version')} does not match Gradle {expected_version}",
            errors,
        )

        row_pattern = re.compile(
            rf"^\|\s*`{re.escape(module)}`\s*\|\s*`{re.escape(mod_id)}`\s*\|\s*`([^`]+)`\s*\|",
            re.MULTILINE,
        )
        row_match = row_pattern.search(readme)
        require(row_match is not None, f"README.md: missing module row for {module}", errors)
        if row_match is not None:
            require(
                row_match.group(1) == expected_version,
                f"README.md: {module} version {row_match.group(1)} does not match Gradle {expected_version}",
                errors,
            )

        audit_constant = "CORE_VERSION" if module == "core" else "ALCHEMY_VERSION" if module == "alchemy" else "CUISINE_VERSION"
        constant_match = re.search(rf"^{audit_constant}\s*=\s*'([^']+)'", jar_audit, re.MULTILINE)
        require(constant_match is not None, f"verify_built_jars.py: missing {audit_constant}", errors)
        if constant_match is not None:
            require(
                constant_match.group(1) == expected_version,
                f"verify_built_jars.py: {audit_constant} {constant_match.group(1)} does not match Gradle {expected_version}",
                errors,
            )

    alchemy_metadata = json.loads(
        (ROOT / "alchemy/src/main/resources/fabric.mod.json").read_text(encoding="utf-8")
    )
    alchemy_minimum = alchemy_metadata.get("depends", {}).get("herbcraft", "")
    require(alchemy_minimum.startswith(">="), "Alchemy must declare a minimum Core dependency", errors)
    if alchemy_minimum.startswith(">="):
        try:
            require(
                version_tuple(alchemy_minimum[2:]) <= version_tuple(expected_versions["core"]),
                "Alchemy's Core minimum cannot be newer than the current Core version",
                errors,
            )
        except ValueError as error:
            errors.append(str(error))

    cuisine_metadata = json.loads(
        (ROOT / "cuisine/src/main/resources/fabric.mod.json").read_text(encoding="utf-8")
    )
    cuisine_minimum = cuisine_metadata.get("depends", {}).get("herbcraft", "")
    require(cuisine_minimum.startswith(">="), "Cuisine must declare a minimum Core dependency", errors)
    if cuisine_minimum.startswith(">="):
        try:
            require(
                version_tuple(cuisine_minimum[2:]) <= version_tuple(expected_versions["core"]),
                "Cuisine's Core minimum cannot be newer than the current Core version",
                errors,
            )
        except ValueError as error:
            errors.append(str(error))

    if errors:
        print("FAIL - module version consistency")
        for error in errors:
            print(f" - {error}")
        return 1

    print("PASS - Gradle module versions, Fabric metadata, README, dependencies, and JAR audit expectations agree.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
