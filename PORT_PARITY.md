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
- Persistent chest-cavity labeling/authorship/inspection plus a registry-stable Chest Key system on top of the existing 1.12 anvil/container flow, including a luminous reveal variant, exact-key keyed locks versus admin locks, soul ties, and a dedicated middle-mouse status-query keybind.
- Optional corpse/dissection expansion layered onto the same chest-cavity backend: serialized corpse items, corpse-drop replacement for covered entities, a manual Dissecting Table, config-driven clavicle rarity, bundled corpse definitions plus auto-generation for eligible entities, and loader-gated GT corpse processors generated from the same authoritative registry.
- Asset-backed Minecraft 1.12 advancements with a custom named-action trigger, startup-time external/scripted overlay support, and a single mostly visible Vivisection progression tab instead of the removed legacy achievement API.
- Canonical JSON config with one-time legacy `.cfg` migration, schema/default file output, and broad feature toggles.
- Organ preservation and medical storage suite: `organ_box`, `organ_fridge`, `organ_freezer`, timestamp-based freshness tracking extended into a staged decay lifecycle, contamination/suspension metadata, and owner-safe NBT-preserving storage rules.
- Doctor villager profession/career with JSON-driven medical trade pools.
- Optional GroovyScript bridge exposing Vivisection registries, config mutation, storage policy hooks, doctor trade hooks, and live callback registration.
- Optional GregTech freezer family with crate-style super freezers, exact-signature quantum freezers, tiered corpse processors, and assembler mirrors for retained crafting-table recipes.
- Aquatic biomancy, prosthetic/augment, and parasite extension layer: dedicated squid/guardian/elder-guardian anatomy, aquatic powers/synergies, artificial-support organs, chest-slot cavity augments, a shipped eight-parasite base pack plus legacy parasite compatibility, and parasite-aware tooltip/diagnostic surfacing.

## Current Parity Gaps

- Dedicated-server runtime now verifies that fresh mobs no longer spawn into immediate poison/death loops, that summoned mobs survive normally, and that mob chest cavity state survives a server restart.
- Dedicated-server runtime now also verifies unsupported fallback behavior (`UNOPENABLE`, `PSEUDO_ORGAN`, `DIRT`) and external compat-pack overlay assignment for stock unassigned entities.
- Dedicated-server runtime now also verifies canonical JSON config generation, Groovy bridge execution, doctor villager profession attachment, and preserved-organ restart behavior in the fridge versus freezer tiers.
- Dedicated-server runtime now also verifies the new aquatic assignment split (`squid`, `guardian`, `elder_guardian`) and live chest-slot augment capacity changes from `organ_satchel`.
- Dedicated-server runtime now also verifies that the shipped asset-backed advancement tree loads cleanly with GregTech absent, and that a temporary Groovy preInit probe can register a startup-time scripted advancement which is then installed into the live server advancement manager.
- Integrated-client/manual parity is still pending fresh runtime confirmation for player relog persistence, survival-mode chest-opener damage, live-stat overlay rendering, extraction-mode feel, representative organ-removal gameplay consequences, and representative in-game loot/recipe UX after the latest hardening fixes.
- Integrated-client/manual parity is still pending fresh runtime confirmation for parasite infection/migration/medicine through real chest-cavity edits, satchel overflow-item dormancy through a real chest-cavity GUI session, stage-based organ tint readability, and tooltip/overlay surfacing for the new aquatic/prosthetic/parasite content while connected with a client.
- Integrated-client/manual parity is also still pending fresh runtime confirmation for the finished identifier / Chest Key subsystem: self/target rename commits through the anvil GUI, luminous sneak-reveal consumption behavior, soul-tie retargeting feel, keyed unlock mismatch feedback, middle-mouse status-query behavior while holding the key, possible creative pick-block interaction on that bind, live `/chestcavity lock|unlock|clearlock` mutation against an in-world entity, locked-cavity interaction blocking in the live GUI, and already-open overlay refresh after a remote label/lock metadata change.
- Integrated-client/manual parity is now also pending for the corpse expansion layer itself: corpse world rendering quality across common mobs, exact player-skin corpse rendering after relog/save-load, drop-replacement feel for covered mobs and players, manual Dissecting Table extraction/claim behavior, partial-dissection persistence after block break or reinsertion, and multiplayer viewer consistency for corpse snapshots and rendered corpse drops.
- Integrated-client/manual parity is also still pending for the advancement pass itself: tab/background rendering, representative unlocks across the shipped surgery/security/medicine/storage/biomancy branches, hidden-node reveal timing, and real multiplayer award presentation.
- Full GregTech runtime parity is still pending because the locally available `gregtech:gregtech:2.8.10-beta` jar cannot complete boot in this environment without `codechickenlib@[3.2.3,)`, which also blocks real runtime verification of the new Vivisection corpse freezer/dissection machines beyond compile/linkage and loader-gated startup safety.
- The port intentionally replaces the Fabric screen stack with Minecraft 1.12.2's vanilla chest-window lifecycle while keeping chest cavity rules authoritative on the server.
