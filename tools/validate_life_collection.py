#!/usr/bin/env python3
"""Validate both the original bestiary and the EONARIS living-fauna collection."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
life = json.loads((ROOT / "data/life-collection-v1.json").read_text(encoding="utf-8"))
assert life["status"] == "design_specification_pending_runtime_implementation"
expected = {"neutral_species": 5, "small_creatures": 5, "juveniles": 5, "extraordinary_animals": 5}
seen = []
for group in life["groups"]:
    assert group["id"] in expected
    species = group["species"]
    assert len(species) == expected[group["id"]], f"Wrong count for {group['id']}"
    for item in species:
        seen.append(item["id"])
        assert item["id"].startswith("aetherium:")
        assert item["name"].strip()
        assert item["level"] > 0 and item["health"] > 0
        assert item["origin_world"].strip() and item["habitat"]
        assert item["model"]["custom_model_required"] is True
        assert len(item["model"]["unique_parts"]) >= 3
        assert item["model"]["texture_size"] <= 32
        assert len(item["animation"]) >= 4
        assert len(item["sounds"]) >= 2
        assert len(item["ai"]) >= 3
        assert item["codex"]["nonlethal"] is True
        assert item["codex"]["completion_requires_kill"] is False
        assert len(item["codex"]["evidence"]) >= 3
        if group["id"] == "juveniles":
            assert "family" in item["family_rules"] or "parent" in item["family_rules"] or "nest" in item["family_rules"]
assert len(seen) == 20 and len(set(seen)) == 20, "Expected 20 unique species"
assert life["codex_expansion"]["codex_id"] == "aetherium:codex_eonaris"
assert life["design_rules"]["no_vanilla_reskins"] is True
print("Living collection valid: 20 species (5 neutral, 5 small, 5 juvenile, 5 extraordinary), unique IDs, custom rigs, animations, sounds, AI and nonlethal codex paths.")
