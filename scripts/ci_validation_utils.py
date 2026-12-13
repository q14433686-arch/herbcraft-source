"""Shared helpers for repository validation scripts."""
from __future__ import annotations

import json
from pathlib import Path


ARCHIVE_NAMES = {
    "core": "herbcraft",
    "alchemy": "herbcraft-alchemy",
    "cuisine": "herbcraft-cuisine",
}


def built_mod_jar(root: Path, module: str) -> Path:
    """Return a module's built jar path using its Fabric metadata version."""
    if module not in ARCHIVE_NAMES:
        raise ValueError(f"unknown Herbcraft module: {module}")
    metadata_path = root / module / "src/main/resources/fabric.mod.json"
    metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
    version = metadata["version"]
    return root / module / "build/libs" / f"{ARCHIVE_NAMES[module]}-{version}.jar"
