# AETHERIUM Bestiary — Paper runtime pilot

Target: Paper 1.21.4, Java 21.

## Current pilot scope

This first executable slice creates a persistent, server-authoritative Zorrito Susurrante de Jade using a temporary vanilla Fox entity carrier. It adds:
- stable PDC species identity (aetherium:jade_whisperfox);
- configured level/health/movement values;
- non-predatory target cancellation;
- short-range flee response to nearby players and incoming player damage;
- ambient fox sound at a throttled interval;
- an EÓNARIS first-observation record persisted per player UUID;
- a server-to-client plugin message on aetherium:codex_evidence.

## Build

Run from this directory with Gradle 8.10+ and JDK 21: gradle test build.
The plugin JAR is written to build/libs/AetheriumBestiary-0.1.0.jar.

## In-game test

1. Install the JAR on a Paper 1.21.4 test server.
2. Run /eonarisfox info.
3. Run /eonarisfox spawn as an operator.
4. Approach and interact with the fox to record the nonlethal EÓNARIS observation.
5. Restart the server and interact again; the same player should not receive a duplicate first-discovery entry.
6. Check plugins/AetheriumBestiary/discoveries.yml.

Natural spawning is deliberately disabled by default. The temporary carrier still uses vanilla fox geometry and vanilla movement; the custom jade silhouette, bespoke animation rig, dedicated sound assets, full ecology/migration behavior, Fabric renderer and EÓNARIS screen are not included in this slice. Do not treat this as the completed end-to-end species.

## Next implementation gates

- Replace the vanilla carrier with a custom-rendered species using the official Fabric client.
- Add original 32x32 textures and the jade double-tail/leaf-ear model.
- Replace the generic ambient cue with original AETHERIUM sound assets.
- Add forage points, bamboo habitat validation, weather shelter behavior and regional population caps.
- Extend evidence from first observation to behavior, habitat and family ecology.
- Add a Paper/Fabric integration test and perform an in-game test on Paper 1.21.4.
