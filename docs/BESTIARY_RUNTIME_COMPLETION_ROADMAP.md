# Bestiary runtime completion roadmap

This roadmap separates authored species data from working in-game entities. A species is not implemented merely because it has lore, a JSON entry, concept art, or an animation file.

## Current pilot: Jade Whisperfox
The Paper pilot in PR #1 is the first vertical slice. Keep it draft until its runtime and client presentation are validated in Minecraft.

### P0 — make the pilot genuinely playable
- [ ] Build Paper and Fabric modules in CI from the PR head commit.
- [ ] Install the Paper plugin on a clean Paper 1.21.4 / Java 21 test server.
- [ ] Join with Fabric 1.21.4 client and verify the typed EÓNARIS payload end-to-end.
- [ ] Implement the GeckoLib renderer and bind the custom model to the correct entity identity/UUID; the vanilla Fox carrier must not remain visibly vanilla.
- [ ] Verify idle, walk, alert, sleep and sniff transitions, including chunk unload/reload.
- [ ] Replace the bamboo-hit placeholder with original OGG assets, with per-action cooldowns and distance-aware playback.
- [ ] Make the jade bamboo seed a defined, non-duplicating item with a documented use/collection path; until then label it as a research token.
- [ ] Persist discoveries safely and test reconnect, duplicate interaction, death/removal and world restart.
- [ ] Verify the foraging sampler remains bounded and does not scan whole chunks.
- [ ] Test with 20–30 concurrent players and record entity/tick cost.
- [ ] Complete the EÓNARIS entry flow: first sighting, evidence, field notes, species page and persistent discovery state.

## P1 — reusable creature runtime foundations
- [ ] Create a species definition contract: stable namespaced ID, display name, world/biome rules, dimensions, attributes, temperament, diet, activity windows, sounds, animation states, drops, taming/breeding rules and persistence version.
- [ ] Add schema validation for species and life-collection JSON. Fail CI on duplicate IDs, missing assets, invalid state references or malformed loot tables.
- [ ] Add a Paper-to-Fabric entity presentation contract: server-authoritative identity/state; client-only renderer, animation and cosmetic effects.
- [ ] Add safe state replication for animation/temperament and explicit handling for clients without the optional Fabric mod.
- [ ] Add spawn budgets by world/region, per-species cooldowns, player-distance activation and despawn/persistence policies.
- [ ] Add deterministic loot/research evidence handling and anti-duplication tests.
- [ ] Add a test harness for spawn, unload/reload, persistence, breeding, taming, damage, death and packet compatibility.

## P2 — production species batches
Do not activate all 20 major species at once. Complete one representative creature per behavior family, then reuse validated foundations.
1. Small neutral/foraging: Jade Whisperfox (pilot), then other small neutral species.
2. Rideable/large neutral: Solaryn or Kirin de Jade; validate mount controls, stamina, dismount safety and persistence.
3. Territorial hostile: Acechante del Velo or Fauces de la Grieta; validate target selection, territory and encounter budgets.
4. Large boss: Coloso de Ceniza or Titán de la Cicatriz; validate telegraphs, hitboxes, phase transitions and server tick budget.
5. Aquatic: Hipocampo Abisal; validate water navigation and world-specific spawning.
6. Flying: Grifo de Bronce Astral or Dracónido Ónice; validate navigation, collision and rider safety.
After each family passes its test gate, expand to the remaining authored species. Do not use vanilla mob recolors as final presentation.

## P3 — EÓNARIS and living ecology
- [ ] Complete the client reader and species pages with discovery/evidence states.
- [ ] Add field journal entries for tracks, calls, nests, diet and habitat, each tied to actual server evidence.
- [ ] Add migration/ecology simulation using bounded regional sampling and scheduled updates, not global per-tick scans.
- [ ] Add lineage/family records only after breeding and persistence are stable.
- [ ] Add memory fragments and reconstruction only when evidence provenance and uniqueness can be enforced server-side.

## Definition of done for each species
- Server spawn/identity/AI and persistence.
- Distinct model silhouette, textures and renderer (not a recolor).
- All documented animation states are reachable and visually checked.
- Original sound set integrated and mixed.
- Interaction, ecology, loot/research and EÓNARIS evidence work.
- Performance limits and multiplayer behavior measured.
- Automated CI passes and a manual Minecraft test report is recorded.

## Current status discipline
- Data/lore/specification: authored in repository, not equivalent to runtime.
- Model/animation JSON: asset prototype, not equivalent to in-game rendering.
- CI green: compile/validation evidence only, not proof of in-game correctness.
- Manual Minecraft validation: required before marking a creature complete or merging the pilot.