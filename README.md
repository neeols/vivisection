# Vivisection

`Vivisection` is a Forge 1.12.2 / Cleanroom-targeted port of Chest Cavity.

## Runtime Notes

- Target runtime: Minecraft `1.12.2` with Cleanroom-compatible Forge.
- Mixins are expected to load through `MixinBooter`.
- Vivisection now ships a real early `IFMLLoadingPlugin` / `IEarlyMixinLoader` bootstrap for `mixins.vivisection.json` so vanilla/Forge targets like `EntityLivingBase` are queued before heavy client coremod stacks touch them.
- `CensoredASM` is not required. If present in a pack it may be treated as an optional runtime optimization only, not a dependency of this mod.
- This port keeps the project/bootstrap identity as `com.wurtzitane.vivisection` / `vivisection`, while retained Chest Cavity content IDs stay under `chestcavity` where that preserves data and mechanics.
- Living-entity chest cavities persist through Forge entity data and NBT hydration. The retained player `.vivisection` backup file and post-save player `.dat` patch path are still kept as fallback/migration support.

## Port Scope

- Ported: chest cavity inventory editing, retained organ/item data, score calculation, passive organ systems, active abilities, custom potions, commands, and retained client assets.
- Replaced for 1.12.2: Fabric data reloads, networking, screen handlers, and status-effect APIs with Forge 1.12.2 equivalents. The chest cavity editor now rides Minecraft 1.12.2's vanilla chest-window lifecycle for stability while keeping the retained chest cavity container rules on the server.
- Retired: post-1.12 vanilla content, modern-only compat modules, and optional integrations that depend on Mod Menu, Cloth Config, REI, Requiem, Backrooms, or other unavailable modern APIs.

## Post-Port Extensions

- Data-driven organ powers now load from `data/chestcavity/organ_powers/*.json`, with reusable projectile payloads in `data/chestcavity/projectile_payloads/*.json`.
- Organ JSON can declare `powers` and `projectile_payloads` alongside retained organ scores.
- Unsupported entities now have explicit fallback modes:
  - `UNOPENABLE` by default
  - `PSEUDO_ORGAN` for deliberate strange-anatomy fallback
  - `DIRT` for permissive legacy fallback behavior
- The chest cavity screen now renders a passive live-stat overlay beside the vanilla chest window, while organ tooltips expose power lines and hints.
- Surgery QoL additions include `anesthetized`, `immunosuppressed`, `anesthesia_draught`, `anesthesia_needle`, `detox_tea`, and chest-opener `Extraction` mode for single-organ theft.

## Aquatic Biomancy, Prosthetics, and Parasites

- Aquatic biomancy now has dedicated stock anatomy for:
  - `minecraft:squid`
  - `minecraft:guardian`
  - `minecraft:elder_guardian`
- New aquatic organs in this pack:
  - `vivisection:guardian_pressure_core`
  - `vivisection:guardian_plating`
  - `vivisection:squid_heart`
  - `vivisection:siphon_funnel`
  - `vivisection:elder_lens_gland`
- New aquatic power behavior:
  - `funnel_propulsion`: underwater forward thrust from `siphon_funnel`
  - `abyssal_gaze`: passive elder-guardian signature debuff power from `elder_lens_gland`
  - squid-heart cooperative health is implemented through the new `organ_synergies` data layer, not hardcoded squid-only logic
- First-pass prosthetic/artificial support now includes:
  - artificial baseline organs formalized through data (`golem_core`, `golem_plating`, `piston_muscle`, `golem_cable`, `inner_furnace`)
  - new artificial support organs `vivisection:compressor_lung` and `vivisection:filter_cartridge`
  - `vivisection:organ_satchel`, a chest-slot augment that unlocks 9 extra active cavity slots with no armor value
  - `vivisection:thoracic_frame`, a chest-slot prosthetic support frame with floor-style support rather than additive power creep
- Artificial organs in this pass are intentionally recipe-less by default. They are fully functional, but acquisition is expected to be supplied by modpacks, commands, loot, or scripts.
- Parasites are now data-driven and stored directly on organ item NBT. Shipped defaults:
  - `chestcavity:gill_fluke`
  - `chestcavity:blood_leech`
  - `chestcavity:gut_worm`
- Default parasite infection sources are tagged rotten food plus tagged raw fish/raw meat. Parasites remain item-bound, persist through storage and save/load, and do not host on artificial organs unless data explicitly opts that in later.
- `vivisection:antiparasitic_needle` is the first parasite-clearing medicine item in this pass.

## Canonical Config

- Vivisection now treats [config/vivisection/vivisection.json](/C:/Users/azaza/OneDrive/Desktop/vivisection/config/vivisection/vivisection.json) as the canonical config.
- On first load, legacy `vivisection.cfg` is imported into JSON, normalized, and then treated as migration-only.
- The config writer also emits:
  - [config/vivisection/vivisection.schema.json](/C:/Users/azaza/OneDrive/Desktop/vivisection/config/vivisection/vivisection.schema.json)
  - [config/vivisection/vivisection.defaults.json](/C:/Users/azaza/OneDrive/Desktop/vivisection/config/vivisection/vivisection.defaults.json)
- Major categories include `opening`, `scores`, `passives`, `actives`, `food`, `status_effects`, `loot`, `recipes`, `storage`, `preservation`, `doctor`, `unsupported_entities`, `scripting`, `gregtech`, and `debug`.

## Medical Storage

- `vivisection:organ_box`
  - 9 slots
  - organ and pseudo-organ transport only
  - slows decomposition relative to ambient storage
- `vivisection:organ_fridge`
  - 18 slots
  - accepts organs plus tagged medical/transplant items
  - strongly slows decomposition
- `vivisection:organ_freezer`
  - 27 slots
  - same acceptance policy as the fridge
  - halts decomposition while stored

Preservation is deterministic and timestamp-based. Organ freshness is reconciled when stacks are authoritatively touched, including storage load/save, player inventory sweeps, item-entity pickup/update, and storage insert/extract. Owner data, compatibility metadata, and organ-specific NBT are preserved exactly through storage moves and decay conversions.

## Doctor Economy

- A custom 1.12 doctor villager profession and career are registered under `vivisection:doctor`.
- Doctor trades are loaded from `data/chestcavity/doctor_trades/*.json`.
- Default progression covers:
  - rotten/common organ buyback
  - anesthesia and detox supplies
  - immunosuppressants and surgery tools
  - `organ_box`, `organ_fridge`, and `organ_freezer`
- The doctor is intended as a specialist logistics/vendor sink, not a free organ printer.

## GroovyScript

- GroovyScript is supported through `mods.vivisection`.
- The bridge is restart-oriented and intentionally exposes both static registries and live callback hooks.
- Major script entry points:
  - `mods.vivisection.config`
  - `mods.vivisection.registries`
  - `mods.vivisection.storage`
  - `mods.vivisection.doctor`
  - `mods.vivisection.callbacks`
- Example scripts live at [examples/groovy/vivisection_medical_storage/README.md](/C:/Users/azaza/OneDrive/Desktop/vivisection/examples/groovy/vivisection_medical_storage/README.md).
- For dev runtime testing, copy that example pack into `run/groovy/`.

## GregTech Compat

- GregTech compat is optional and loader-gated. Vivisection does not hard-require GregTech and must not classload GT code when GT is absent.
- The build now targets the real `C:\Users\azaza\Gregorius-Drugworks\gregorius-drugworks-workspace\gtpersistence` workspace first. If that workspace has a built `gregtech-1.12.2-<version>-dev.jar` or main jar, Vivisection compiles against that exact jar; otherwise it falls back to workspace-derived Maven coordinates from that workspace's `gradle.properties`.
- When GregTech is present, Vivisection registers:
  - `Super Freezer I-V`
  - `Quantum Freezer I-V`
- Super Freezers use square crate-style GUIs with tiered grid sizes and large per-slot caps:
  - I: `1x1`, `2048` per slot
  - II: `2x2`, `4096` per slot
  - III: `3x3`, `8192` per slot
  - IV: `4x4`, `16384` per slot
  - V: `5x5`, `32768` per slot
- Quantum Freezers use single-signature exact-NBT storage at very large scales, while still halting decomposition and preserving organ metadata.
- Vanilla fridges/freezers remain available even when GT is installed.
- For combined testing against your GT workspace and the same Prism instance, use [deployToGTPersistencePrismAndRun.ps1](/C:/Users/azaza/OneDrive/Desktop/vivisection/deployToGTPersistencePrismAndRun.ps1).
- That script now mirrors the existing GT workflow: it invokes the real `gregorius-drugworks-gtpersistence/deployToPrismAndRun.ps1`, then builds and deploys Vivisection into the same Prism instance with jar-hash verification.

## Compat Data Packs

- External overlays load from `config/vivisection/data_packs/<pack>/data/chestcavity/**`.
- Pack folders apply in lexicographic order. Later folders override earlier ones by resource path.
- Safe pack practice:
  - assign new mobs to an existing retained cavity type whenever possible
  - only introduce fallback pseudo-organs when a pack intentionally wants bizarre anatomy
  - leave unsupported mobs on `UNOPENABLE` unless the pack has a real design for them
- A stock example overlay lives at [examples/data_packs/vanilla_assignment_examples/README.md](/C:/Users/azaza/OneDrive/Desktop/vivisection/examples/data_packs/vanilla_assignment_examples/README.md). It assigns `minecraft:mooshroom` and `minecraft:magma_cube` without code changes.

## Validation Honesty

- `./gradlew build` must stay green after any content or script-layer changes.
- Runtime verification status is tracked in [PORT_STATUS.md](/C:/Users/azaza/OneDrive/Desktop/vivisection/PORT_STATUS.md).
- The storage-suite pass has real dedicated-server validation for JSON config generation, Groovy bridge execution, doctor villager profession attachment, and fridge versus freezer preservation behavior across restart.
- The aquatic/prosthetic pass has real dedicated-server validation for squid/guardian/elder-guardian assignment resolution and live `organ_satchel` capacity changes on an equipped mob.
- Parasite runtime logic, tooltip surfacing, and satchel overflow-item dormancy are implemented in code and build-verified, but they still need a real client-driven surgery session for final signoff in this environment.
- GregTech runtime verification was attempted against the real local `gtpersistence` workspace output, but full GT boot is currently blocked in this environment by the missing runtime dependency `codechickenlib@[3.2.3,)`.
- If GT or GroovyScript are not present in the live runtime, Vivisection should still boot and behave correctly without them.

See `PORT_SCOPE.md`, `PORT_STATUS.md`, `PORT_PARITY.md`, and `PORT_AUDIT.md` for current port details.
