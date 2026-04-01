# PORT_PARITY.md

## Matched Core Behavior

- Chest opener access to a secondary 27-slot chest cavity inventory for self, mobs, and other players when config allows.
- Retained organ item set, chest cavity types, entity assignment data, compatibility ownership, and score aggregation.
- Passive organ-driven health, breath, defense, movement, digestion, metabolism, toxin, and custom-potion behavior.
- Active organ abilities with 1.12.2 keybindings, server-authoritative activation, projectile spawning, cooldowns, and venom delivery support.
- Debug commands, retained static data loading from bundled JSON resources, and living-entity chest cavity persistence through Forge entity data / NBT hydration with legacy player backup migration.
- Retained client asset conversion for language, models, textures, icons, and potion art.
- Loot, drop, salvage, and retained recipe parity within the 1.12.2 scope.

## Intentional 1.12 Replacements

- Fabric resource reload and datapack listeners -> classpath JSON loading during Forge startup.
- Fabric networking and hotkey packets -> `SimpleNetworkWrapper`.
- Fabric `ScreenHandler` / `HandledScreen` -> `ChestCavityContainer` plus Minecraft 1.12's native chest-window lifecycle.
- Fabric status effects and instances -> Forge `Potion` / `PotionEffect`.
- Fabric entity-attached interfaces -> minimal MixinBooter-backed field attachment on `EntityLivingBase`, with Forge entity data and living-entity NBT hydration handling persistence plus legacy player backup/file migration.
- Client organ/compat UI text -> 1.12 tooltip event rendering with retained compatibility semantics.
- Fabric entity NBT mixin persistence -> Forge entity data plus living-entity NBT hydration in 1.12.2, with the retained player `.vivisection` backup and post-save `.dat` patch path kept as migration/fallback support.

## Retired or Cut

- Post-1.12 vanilla entities, items, tags, and recipe types listed in `PORT_CUT_REPORT.md`.
- Modern-only compat and optional integrations: Mod Menu, Cloth Config, REI, Requiem possession hooks, Backrooms loot hooks, and other non-1.12 downstream compat.
- Fabric login organ-data sync packet. Static data is loaded locally on both sides instead.

## Deliberate 1.12-Native Extensions

- Data-driven organ powers and projectile payloads loaded from retained-style JSON.
- External compat overlays from `config/vivisection/data_packs/<pack>/data/chestcavity/**`.
- Unsupported-entity fallback modes for packs: `UNOPENABLE`, `PSEUDO_ORGAN`, and `DIRT`.
- Surgery QoL additions: anesthesia, immunosuppression, detox tea, configurable opener damage scaling, and single-organ extraction mode.
- Passive live-stat surfacing beside the vanilla chest window plus richer organ power tooltips.
- Canonical JSON config with one-time legacy `.cfg` migration, schema/default file output, and broad feature toggles.
- Organ preservation and medical storage suite: `organ_box`, `organ_fridge`, `organ_freezer`, timestamp-based freshness tracking, and owner-safe NBT-preserving storage rules.
- Doctor villager profession/career with JSON-driven medical trade pools.
- Optional GroovyScript bridge exposing Vivisection registries, config mutation, storage policy hooks, doctor trade hooks, and live callback registration.
- Optional GregTech freezer family with crate-style super freezers and exact-signature quantum freezers.
- Aquatic biomancy, prosthetic/augment, and parasite extension layer: dedicated squid/guardian/elder-guardian anatomy, aquatic powers/synergies, artificial-support organs, chest-slot cavity augments, and parasite-aware tooltip/diagnostic surfacing.

## Current Parity Gaps

- Dedicated-server runtime now verifies that fresh mobs no longer spawn into immediate poison/death loops, that summoned mobs survive normally, and that mob chest cavity state survives a server restart.
- Dedicated-server runtime now also verifies unsupported fallback behavior (`UNOPENABLE`, `PSEUDO_ORGAN`, `DIRT`) and external compat-pack overlay assignment for stock unassigned entities.
- Dedicated-server runtime now also verifies canonical JSON config generation, Groovy bridge execution, doctor villager profession attachment, and preserved-organ restart behavior in the fridge versus freezer tiers.
- Dedicated-server runtime now also verifies the new aquatic assignment split (`squid`, `guardian`, `elder_guardian`) and live chest-slot augment capacity changes from `organ_satchel`.
- Integrated-client/manual parity is still pending fresh runtime confirmation for player relog persistence, survival-mode chest-opener damage, live-stat overlay rendering, extraction-mode feel, representative organ-removal gameplay consequences, and representative in-game loot/recipe UX after the latest hardening fixes.
- Integrated-client/manual parity is still pending fresh runtime confirmation for parasite infection/migration/medicine through real chest-cavity edits, satchel overflow-item dormancy through a real chest-cavity GUI session, and tooltip/overlay surfacing for the new aquatic/prosthetic/parasite content while connected with a client.
- Full GregTech runtime parity is still pending because the locally available `gregtech:gregtech:2.8.10-beta` jar cannot complete boot in this environment without `codechickenlib@[3.2.3,)`.
- The port intentionally replaces the Fabric screen stack with Minecraft 1.12.2's vanilla chest-window lifecycle while keeping chest cavity rules authoritative on the server.
