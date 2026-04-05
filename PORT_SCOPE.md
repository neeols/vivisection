# PORT_SCOPE.md

## Preserved systems

- Chest cavity inventory and cavity type mechanics, adapted to 1.12.2 containers and persistence.
- Organ items, organ score calculations, and organ-driven gameplay listeners where Forge 1.12 hooks exist.
- JSON-backed organ definitions, cavity types, and entity assignment data, reworked onto 1.12.2 resource loading.
- Retained enchantments, potion effects, commands, networking, loot hooks, and client GUI flows where 1.12.2 equivalents exist.
- Asset-backed Minecraft 1.12.2 advancements, with startup-time overlay generation and server-authoritative trigger hooks instead of the removed legacy achievement API.
- Optional corpse/dissection expansion layered onto the existing chest-cavity backend, including corpse snapshots, corpse-drop replacement, manual dissection, and loader-gated GregTech corpse processors.
- Extended parasite and preservation systems, including staged organ decay, richer parasite progression/migration/treatment behavior, and shared GT assembler/machine recipe coverage for retained crafting content.
- Registry naming and core gameplay behavior from Chest Cavity where technically possible.

## Dropped systems

- Post-1.12 vanilla content and IDs with no 1.12.2 target, including modern mobs/items/recipe types such as bees, goats, dolphins, turtles, netherite, campfire cooking, smoker recipes, and blast furnace recipes.
- Modern-only Fabric integrations and compat modules, including REI, Mod Menu, and Fabric-specific networking/resource loader shims.
- External compat modules that depend on unavailable modern APIs or unsupported downstream mods.
- Modern datapack-first live-reload patterns that have no reasonable 1.12.2 runtime analogue without bespoke Forge-side replacements. Vivisection's new advancement overlays stay restart-oriented and compile into 1.12 asset/world paths instead of modern reload listeners.

## API mapping notes

| Fabric / modern API | Forge 1.12.2 target | Port note |
| --- | --- | --- |
| `Identifier` | `ResourceLocation` | Preserve namespace/path where IDs survive |
| `StatusEffect` | `Potion` | Custom effects register as `Potion` |
| `StatusEffectInstance` | `PotionEffect` | Duration/amplifier map directly |
| `ScreenHandler` | `Container` | Server-side inventory logic |
| `HandledScreen` | `GuiContainer` | Client GUI counterpart |
| `HungerManager` | `FoodStats` | Organ food hooks route through player food stats |
| `ItemGroup` | `CreativeTabs` | Single-tab replacement in 1.12 |
| `PacketByteBuf` | `PacketBuffer` | Used inside Forge packets |
| `ClientPlayNetworking` / `ServerPlayNetworking` | `SimpleNetworkWrapper` | Replace Fabric packet channels |
| Resource reload listener | `IResourceManagerReloadListener` | Register against `IReloadableResourceManager` |
| `TagKey<Item>` | OreDictionary or explicit item sets | Choose the lightest 1.12-compatible option per mechanic |
| `RecipeSerializer` / recipe types | Forge `IRecipe` and registries | Rebuild custom recipe loading in 1.12 style |
| `ScreenRegistry` | Forge GUI handler / `NetworkRegistry` | Use 1.12 container opening flow |
| Entity component/data attachment | Capabilities plus entity NBT | Prefer capabilities over mixins |
| AutoConfig / Mod Menu | Forge config system | Only if config work is required later |
