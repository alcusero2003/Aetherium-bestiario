#!/usr/bin/env python3
"""Validate the Bestiario production registry against its two source catalogs."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def load(path):
    with (ROOT / path).open(encoding="utf-8") as handle:
        return json.load(handle)

def fail(message):
    raise SystemExit(f"ERROR: {message}")

species = load("data/species-v1.json")
life = load("data/life-collection-v1.json")
registry = load("data/production-registry-v1.json")

source = {}
for group in ("mounts", "hostiles"):
    for item in species.get(group, []):
        source[item["id"]] = (item["name"], group)
for group in life.get("groups", []):
    for item in group.get("species", []):
        if item["id"] in source:
            fail(f"duplicate source species ID: {item['id']}")
        source[item["id"]] = (item["name"], group["id"])

entries = registry.get("entities", [])
registered = {}
for item in entries:
    sid = item.get("id")
    if not sid or sid in registered:
        fail(f"missing or duplicate registry ID: {sid!r}")
    registered[sid] = item
    if item.get("name") != source.get(sid, (None,))[0]:
        fail(f"name mismatch or unknown species: {sid}")
    if item.get("group") != source[sid][1]:
        fail(f"group mismatch for {sid}")
    if not item.get("paper_runtime") or not item.get("visual_state"):
        fail(f"missing implementation state for {sid}")

missing = sorted(set(source) - set(registered))
extra = sorted(set(registered) - set(source))
if missing or extra:
    fail(f"registry/source mismatch; missing={missing}, extra={extra}")
if registry.get("total_unique_species") != len(source):
    fail(f"total_unique_species must be {len(source)}")
if registry.get("namespace") != "aetherium":
    fail("unexpected namespace")

print(f"OK: {len(source)} unique species synchronized across source catalogs and production registry.")
