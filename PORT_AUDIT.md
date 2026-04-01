## Java Class Audit

| Original path(s) | Status | Port / replacement |
| --- | --- | --- |
| `net/tigereye/chestcavity/ChestCavity.java` | Replaced | [Vivisection.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/Vivisection.java) |
| `net/tigereye/chestcavity/ChestCavityClient.java`, `ChestCavityServer.java` | Replaced | [ClientBootstrap.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/client/ClientBootstrap.java), [CommonBootstrap.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/CommonBootstrap.java), proxies |
| `net/tigereye/chestcavity/chestcavities/**` | Ported / replaced | `common/chestcavity`, `common/data`, `common/inventory` |
| `net/tigereye/chestcavity/config/CCConfig.java` | Ported | [CCConfig.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/config/CCConfig.java) |
| `net/tigereye/chestcavity/config/CCModMenuIntegration.java` | Retired | Modern-only optional UI integration |
| `net/tigereye/chestcavity/enchantments/**` | Ported | `common/enchantment/**`, [CCEnchantments.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/init/CCEnchantments.java) |
| `net/tigereye/chestcavity/interfaces/ChestCavityEntity.java` | Replaced | [IChestCavityEntity.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/chestcavity/IChestCavityEntity.java), [ChestCavityEntityAccess.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/chestcavity/ChestCavityEntityAccess.java) |
| `net/tigereye/chestcavity/interfaces/CCHungerManagerInterface.java` | Replaced | [IFoodStatsAccess.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/food/IFoodStatsAccess.java), [FoodStatsMixin.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/mixin/FoodStatsMixin.java) |
| `net/tigereye/chestcavity/interfaces/CCStatusEffect.java`, `CCStatusEffectInstance.java` | Replaced | `common/potion/**`, [CCPotionUtil.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/util/CCPotionUtil.java) |
| `net/tigereye/chestcavity/interfaces/CCOrganItem.java` | Retired | No dedicated shared organ-item interface is required in the 1.12 port |
| `net/tigereye/chestcavity/items/ChestOpener.java`, `CreeperAppendix.java`, `VenomGland.java` | Ported | `common/item/**` |
| `net/tigereye/chestcavity/listeners/EffectiveFoodScores.java` | Ported | [EffectiveFoodScores.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/event/EffectiveFoodScores.java) |
| `net/tigereye/chestcavity/listeners/KeybindingClientListeners.java` | Replaced | [CCKeyInputHandler.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/client/input/CCKeyInputHandler.java) |
| `net/tigereye/chestcavity/listeners/OrganActivationListeners.java` | Ported | [CCOrganActivationListeners.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/event/CCOrganActivationListeners.java) |
| `net/tigereye/chestcavity/listeners/OrganAddStatusEffect*`, `OrganFood*`, `OrganOnHit*`, `OrganTick*`, `OrganUpdate*` | Ported | `common/event/**` callback and listener sets |
| `net/tigereye/chestcavity/listeners/LootRegister.java` | Ported / replaced | [CCLootEvents.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/event/CCLootEvents.java) |
| `net/tigereye/chestcavity/mob_effect/**` | Ported | `common/potion/**`, [CCStatusEffects.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/init/CCStatusEffects.java) |
| `net/tigereye/chestcavity/mixin/MixinLivingEntity.java`, `MixinHungerManager.java` | Replaced | [EntityLivingBaseMixin.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/mixin/EntityLivingBaseMixin.java), [FoodStatsMixin.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/mixin/FoodStatsMixin.java) |
| `net/tigereye/chestcavity/mixin/MixinEntity.java`, `MixinEnchantmentHelper.java`, `MixinItem.java`, `MixinPotionEntity.java`, `MixinSlot.java`, `MixinStatusEffect.java`, `MixinStatusEffectInstance.java` | Replaced / retired | `MixinEntity` is replaced by [EntityLivingBaseMixin.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/mixin/EntityLivingBaseMixin.java) plus [ChestCavityEntityAccess.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/chestcavity/ChestCavityEntityAccess.java) and legacy player backup/file migration in [ChestCavityPlayerFileStorage.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/chestcavity/ChestCavityPlayerFileStorage.java); the others are covered by Forge hooks, utility classes, or intentionally omitted where no stable in-scope need remains |
| `net/tigereye/chestcavity/recipes/**` | Ported / replaced | `common/recipe/**`, retained JSON under `src/main/resources/data/chestcavity/recipes/**` |
| `net/tigereye/chestcavity/registration/CCCommands.java` | Ported | [CCChestCavityCommand.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/command/CCChestCavityCommand.java) |
| `net/tigereye/chestcavity/registration/CCDamageSource.java` | Ported | [CCDamageSource.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/util/CCDamageSource.java) |
| `net/tigereye/chestcavity/registration/CCFoodComponents.java`, `CCItems.java`, `CCOrganScores.java`, `CCStatusEffects.java`, `CCEnchantments.java` | Ported | `common/init/**` |
| `net/tigereye/chestcavity/registration/CCKeybindings.java` | Replaced | [CCKeybindings.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/client/input/CCKeybindings.java) |
| `net/tigereye/chestcavity/registration/CCListeners.java` | Replaced | [CommonBootstrap.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/CommonBootstrap.java), event subscribers |
| `net/tigereye/chestcavity/registration/CCNetworkingPackets.java`, `util/NetworkUtil.java` | Replaced | [CCNetwork.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/network/CCNetwork.java), [ActivateAbilityMessage.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/network/ActivateAbilityMessage.java) |
| `net/tigereye/chestcavity/registration/CCTagOrgans.java`, `CCTags.java` | Replaced | Retained JSON tags via `common/data/**` and `CCItemTagManager` |
| `net/tigereye/chestcavity/ui/ChestCavityScreen.java`, `ChestCavityScreenHandler.java` | Replaced | [ChestCavityContainer.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/inventory/ChestCavityContainer.java), [ChestCavityInventory.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/inventory/ChestCavityInventory.java), and the vanilla 1.12 chest-window open path in [ChestOpenerItem.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/item/ChestOpenerItem.java) |
| `net/tigereye/chestcavity/util/ChestCavityUtil.java`, `OrganUtil.java` | Ported / replaced | [ChestCavityUtil.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/chestcavity/ChestCavityUtil.java), [CCOrganUtil.java](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/java/com/wurtzitane/vivisection/common/util/CCOrganUtil.java) |
| `net/tigereye/chestcavity/util/MathUtil.java` | Replaced | Inline 1.12 math equivalents in utilities and listeners |
| `net/tigereye/chestcavity/compat/**` | Retired | Optional or modern-only compat modules intentionally omitted |

## Resource Audit

| Original path(s) | Status | Port / replacement |
| --- | --- | --- |
| `src/main/resources/fabric.mod.json` | Replaced | [mcmod.info](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/mcmod.info), [pack.mcmeta](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/pack.mcmeta) |
| `src/main/resources/chestcavity.mixins.json` | Replaced | [mixins.vivisection.json](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/mixins.vivisection.json) |
| `assets/chestcavity/lang/en_us.json` | Replaced | [en_us.lang](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/assets/vivisection/lang/en_us.lang) |
| `assets/chestcavity/models/**` | Ported | `assets/vivisection/models/**` |
| `assets/chestcavity/textures/**` | Ported / converted | `assets/vivisection/textures/**`, [icon.png](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/assets/vivisection/icon.png), [pack.png](/C:/Users/azaza/OneDrive/Desktop/vivisection/src/main/resources/pack.png) |
| `data/chestcavity/organs/**`, `types/**`, `entity_assignment/**`, `tags/**` | Ported with pruning | `src/main/resources/data/chestcavity/**`, plus `PORT_CUT_REPORT.md` for removed modern-only entries |
| `data/chestcavity/recipes/**` | Ported with explicit cuts | `src/main/resources/data/chestcavity/recipes/**`, plus `recipe_manifest.json` for modern-only exclusions |
| `data/chestcavity/advancements/**` | Retired | Optional content outside the retained 1.12 gameplay core |

## Audit Outcome

- Core gameplay classes are either ported directly or replaced with explicit 1.12.2 equivalents.
- Modern-only compat and post-1.12 content are explicitly retired rather than left as dead stubs.
- The remaining differences are limited to the intentional modern-only and optional compat cuts documented in `PORT_CUT_REPORT.md`.
- Living entities now hydrate chest cavity state from persisted Forge entity data during real NBT reads, while the legacy player `.vivisection` backup and post-save `.dat` patch path remain available for migration and recovery.
- The post-port medical storage and doctor-economy extension layer is now present in the workspace and buildable, with dedicated-server runtime verification completed for config generation, Groovy hook execution, doctor profession registration, and fridge/freezer preservation persistence. Full GregTech runtime boot remains blocked locally by the missing `codechickenlib` dependency required by the available GT jar.

## Post-Port Extension Audit

| Extension path(s) | Status | Port / replacement |
| --- | --- | --- |
| `common/data/CCExternalDataPacks.java`, `OrganPowerDefinition.java`, `OrganPowerManager.java`, `ProjectilePayloadDefinition.java`, `ProjectilePayloadManager.java` | Added | Data-driven 1.12-native extension layer for extra organ powers, projectile payloads, and external compat overlays |
| `common/chestcavity/CCOrganPowerRuntime.java`, `ChestCavityDisplaySnapshot.java`, `ResolvedOrganPower.java`, `ChestCavityResolution*.java` | Added | Runtime evaluation, caching, diagnostics, and live stat display support for the new power layer |
| `client/CCClientChestCavityContext.java`, `client/CCClientChestCavityOverlayEvents.java`, `client/CCClientTooltipEvents.java` | Added / extended | Passive live-stat overlay beside the vanilla chest window plus power-aware organ tooltips |
| `common/item/AnesthesiaNeedleItem.java`, `MedicalDrinkItem.java`, `StatusDrinkItem.java`, `ImmunosuppressantItem.java`, `DetoxTeaItem.java`, `ChestOpenerMode.java`, `ChestCavityExtraction*` | Added | 1.12-native surgery QoL layer built on the existing authoritative container flow |
| `common/potion/AnesthetizedStatusEffect.java`, `ImmunosuppressedStatusEffect.java` | Added | New surgery/medicine effects wired into existing status-effect and rejection systems |
| `data/chestcavity/organ_powers/**`, `projectile_payloads/**`, `organs/pseudoorgans/{magnetite_nodule,water_generator,gas_turbine}.json`, `types/unsupported/pseudo_organs.json` | Added | Bundled sample content for the new framework |
| `examples/data_packs/vanilla_assignment_examples/**` | Added | Stock example compat pack that assigns real unassigned 1.12 entities without code changes |
| `assets/vivisection/textures/item/{anesthesia_draught,immunosuppressant,detox_tea,anesthesia_needle,magnetite_nodule,water_generator,gas_turbine}.png`, `assets/vivisection/textures/mob_effect/{anesthetized,immunosuppressed}.png` | Added | New 16x16 art for the extension items/effects |
| `common/config/VivisectionConfigData.java`, `VivisectionJsonConfigIO.java`, `CCConfig.java` | Added / replaced | Canonical JSON config tree, legacy `.cfg` migration, schema/default generation, and runtime config facade |
| `common/preservation/**`, `common/storage/**`, `common/block/{BlockMedicalStorage,BlockOrganFridge,BlockOrganFreezer}.java`, `common/item/{OrganBoxItem,ItemMedicalStorageBlock}.java` | Added | Preservation/freshness core plus vanilla medical storage inventories, blocks, and portable organ transport |
| `common/data/{PreservationProfileManager,DoctorTradeManager,DoctorTradeDefinition}.java`, `data/chestcavity/preservation_profiles/**`, `data/chestcavity/doctor_trades/**` | Added | JSON-driven preservation profiles and doctor-economy content |
| `common/init/{CCBlocks,CCVillagers}.java`, `assets/vivisection/textures/entity/villager/doctor.png`, `assets/vivisection/textures/entity/zombie_villager/zombie_doctor.png` | Added | Doctor villager profession/career registration plus mod-owned doctor textures |
| `compat/groovy/**`, `examples/groovy/vivisection_medical_storage/**` | Added | Broad GroovyScript bridge and documented example pack for scriptable storage, doctor, and config customization |
| `compat/gregtech/**` | Added | Optional GT freezer compat with super/quantum freezer families behind loader-gated bootstrap |
| `common/data/{ParasiteDefinition,ParasiteManager,OrganSynergyDefinition,OrganSynergyManager,EquipmentAugmentDefinition,EquipmentAugmentManager}.java` | Added | Data-driven parasite, synergy, and equipment-augment registries for the new integrated feature pack |
| `common/parasite/ParasiteUtil.java` | Added | Server-authoritative parasite state, movement, score/power penalties, and item-NBT persistence helpers |
| `data/chestcavity/parasites/**`, `organ_synergies/**`, `equipment_augments/**` | Added | JSON content layer for parasites, squid-heart synergy, and chest-slot augment behavior |
| `data/chestcavity/organs/aquatic/**`, `organs/golem/{compressor_lung,filter_cartridge}.json`, `types/animals/{squid,guardian,elder_guardian}.json`, `entity_assignment/animals/{squids,guardians,elder_guardians}.json` | Added | Aquatic biomancy organs/types plus first-pass artificial support organs and dedicated aquatic entity assignment split |
| `common/item/{ChestAugmentItem,AntiparasiticNeedleItem}.java`, `assets/vivisection/models/item/{organ_satchel,thoracic_frame,antiparasitic_needle,guardian_pressure_core,guardian_plating,squid_heart,siphon_funnel,elder_lens_gland,compressor_lung,filter_cartridge}.json` | Added | Chest-slot augment items, parasite medicine, and client model registrations for the new content |
