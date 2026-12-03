# AETHERIUM Bestiario — Fabric client 1.21.4

Java 21 / Fabric Loader 0.16.10 / Fabric API 0.119.2+1.21.4 / GeckoLib 4.8.4.

## Current implementation
- Client mod entrypoint and the `aetherium:codex_evidence` receiver.
- Reads the Paper plugin's two DataOutputStream UTF fields and opens a small EÓNARIS evidence notification.
- Server remains authoritative; the client only presents evidence it receives.
- Gradle Loom build and GitHub Actions workflow are included.

## Not implemented yet
- Custom GeckoLib renderer for the Jade Whisperfox.
- Entity visual-state synchronization (species UUID/network entity association).
- Full EÓNARIS book UI, snapshots, paginated species pages, search, and research stages.
- Original OGG audio assets and sound event registry.
- Dedicated custom entity type. The current Paper pilot still uses a vanilla Fox as a temporary server-side carrier.

This module is a networking/UI foundation, not a finished client mod release. Do not distribute it as the final AETHERIUM client pack until the renderer and in-game test matrix are complete.
