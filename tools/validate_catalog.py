#!/usr/bin/env python3
"""Validate the AETHERIUM bestiary design catalog using only Python stdlib."""
import json
from pathlib import Path

path = Path(__file__).resolve().parents[1] / "data" / "species-v1.json"
data = json.loads(path.read_text(encoding="utf-8"))
assert data["status"] == "design_only_not_implemented"
assert len(data["mounts"]) == 10, "Expected exactly 10 mounts"
assert len(data["hostiles"]) == 10, "Expected exactly 10 hostile creatures"
worlds_path = path.parent / "collided-worlds-v1.json"
worlds = json.loads(worlds_path.read_text(encoding="utf-8"))
world_names = {world["name"] for world in worlds["worlds"]}
assert len(world_names) == 15, "Expected 15 collision worlds in the lore atlas"
ids = []
for category in ("mounts", "hostiles"):
    for species in data[category]:
        ids.append(species["id"])
        assert species["id"].startswith("aetherium:")
        assert species["name"].strip()
        assert isinstance(species["level"], int) and species["level"] > 0
        assert isinstance(species["health"], int) and species["health"] > 0
        assert species["origin_world"].strip()
        assert species["origin_world"] in world_names, "Unknown origin world: " + species["origin_world"]
        assert len(species["lore"]) >= 100
        assert species["category"] in ("mount", "hostile")
        if category == "mounts":
            assert species["category"] == "mount"
            assert species["movement"]["type"] in ("ground", "flying", "aquatic")
            assert species["bonding"].strip()
        else:
            assert species["category"] == "hostile"
            assert len(species["abilities"]) >= 2
            assert species["combat_role"].strip()
assert len(ids) == len(set(ids)), "Duplicate species IDs found"
assert data["shared_ui"]["show_name"]
assert data["shared_ui"]["show_level"]
assert data["shared_ui"]["show_health_bar"]
assert data["shared_ui"]["health_source"] == "server_authoritative"
assert data["codex"]["per_player_progress"]
assert data["codex"]["persist_on_server"]
assert data["codex"]["item_id"] == "aetherium:codex_eonaris"
for species in data["mounts"] + data["hostiles"]:
    profile = species["ecology_profile"]
    for field in ("role", "activity", "ecology", "signature", "variant"):
        assert profile.get(field), f"Missing {field} for {species['id']}"
    if species["category"] == "mount":
        assert profile.get("field_test"), f"Missing field_test for {species['id']}"
    else:
        for field in ("encounter", "counterplay", "phases"):
            assert profile.get(field), f"Missing {field} for {species['id']}"
    assert species["codex_research"]["nonlethal_path"] is True
    assert species["ai_design"]["tick_policy"].startswith("No per-tick")
    if species["category"] == "mount":
        assert species["mount_comfort"]["owner_binding"] == "server_uuid"
    else:
        assert species["combat_design"]["telegraph"]
assert len({s["id"] for s in data["mounts"] + data["hostiles"]}) == 20
print("Bestiary catalog valid: 10 mounts, 10 hostile species, unique IDs, lore, levels, health, HUD and codex rules.")
