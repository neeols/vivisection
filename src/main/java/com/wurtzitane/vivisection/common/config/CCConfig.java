package com.wurtzitane.vivisection.common.config;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class CCConfig {

    public static final CCConfig INSTANCE = new CCConfig();

    public float ORGAN_BUNDLE_LOOTING_BOOST = 0.04F;
    public float UNIVERSAL_DONOR_RATE = 0.1F;
    public int ORGAN_REJECTION_DAMAGE = 2;
    public int ORGAN_REJECTION_RATE = 600;
    public int HEARTBLEED_RATE = 20;
    public int KIDNEY_RATE = 60;
    public float FILTRATION_DURATION_FACTOR = 1.0F;
    public float APPENDIX_LUCK = 0.1F;
    public float HEART_HP = 4.0F;
    public float MUSCLE_STRENGTH = 1.0F;
    public float MUSCLE_SPEED = 0.5F;
    public float NERVES_HASTE = 0.1F;
    public float BONE_DEFENSE = 0.5F;
    public float RISK_OF_PRIONS = 0.01F;
    public int CHEST_OPENER_ABSOLUTE_HEALTH_THRESHOLD = 20;
    public float CHEST_OPENER_FRACTIONAL_HEALTH_THRESHOLD = 0.5F;
    public float CHEST_OPENER_DAMAGE = 4.0F;
    public float CHEST_OPENER_DAMAGE_MULTIPLIER = 1.0F;
    public float CHEST_OPENER_EXTRACTION_DAMAGE_FACTOR = 0.75F;
    public float CHEST_OPENER_ANESTHESIA_FACTOR = 0.35F;
    public float SURGICAL_DAMAGE_REDUCTION_PER_LEVEL = 0.25F;
    public boolean CAN_OPEN_OTHER_PLAYERS = false;
    public boolean KEEP_CHEST_CAVITY = false;
    public boolean DISABLE_ORGAN_REJECTION = false;
    public UnsupportedEntityMode UNSUPPORTED_ENTITY_MODE = UnsupportedEntityMode.UNOPENABLE;
    public float IMMUNOSUPPRESSANT_WITHER_CHANCE = 0.35F;
    public int IMMUNOSUPPRESSANT_WITHER_DURATION = 100;

    public int ARROW_DODGE_DISTANCE = 32;
    public float BUFF_PURGING_DURATION_FACTOR = 0.5F;
    public int CRYSTALSYNTHESIS_RANGE = 32;
    public int CRYSTALSYNTHESIS_FREQUENCY = 10;
    public float FIREPROOF_DEFENSE = 0.75F;
    public float IMPACT_DEFENSE = 0.75F;
    public float IRON_REPAIR_PERCENT = 0.25F;
    public float LAUNCHING_POWER = 0.1F;
    public int MAX_TELEPORT_ATTEMPTS = 5;
    public int PHOTOSYNTHESIS_FREQUENCY = 50;
    public int RUMINATION_TIME = 400;
    public int RUMINATION_GRASS_PER_SQUARE = 2;
    public int RUMINATION_SQUARES_PER_STOMACH = 3;
    public int SHULKER_BULLET_TARGETING_RANGE = 20;
    public float SWIMSPEED_FACTOR = 1.0F;
    public float WITHERED_DURATION_FACTOR = 0.5F;

    public int ARROW_DODGE_COOLDOWN = 200;
    public int DRAGON_BOMB_COOLDOWN = 200;
    public int DRAGON_BREATH_COOLDOWN = 200;
    public int EXPLOSION_COOLDOWN = 200;
    public int FORCEFUL_SPIT_COOLDOWN = 20;
    public int GHASTLY_COOLDOWN = 60;
    public int IRON_REPAIR_COOLDOWN = 1200;
    public int PYROMANCY_COOLDOWN = 78;
    public int SHULKER_BULLET_COOLDOWN = 100;
    public int SILK_COOLDOWN = 20;
    public int VENOM_COOLDOWN = 40;

    public boolean BACKROOMS_INTEGRATION = true;
    public int BACKROOMS_CHEST_ORGAN_LOOT_ATTEMPTS = 2;
    public float BACKROOMS_CHEST_ORGAN_LOOT_CHANCE = 0.2F;
    public boolean REQUIEM_INTEGRATION = true;

    public boolean ENABLE_SURGICAL_RECOVERY_EFFECTS = true;
    public boolean ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS = true;
    public boolean ENABLE_MALPRACTICE_DEGRADATION_EFFECTS = true;
    public boolean ENABLE_O_NEGATIVE_COMPATIBILITY_EFFECTS = true;
    public boolean ENABLE_O_NEGATIVE_STORAGE_EFFECTS = true;
    public float SURGICAL_CONTAMINATION_REDUCTION_PER_LEVEL = 0.10F;
    public float SURGICAL_DEGRADATION_REDUCTION_PER_LEVEL = 0.10F;
    public float SURGICAL_FRESHNESS_REDUCTION_PER_LEVEL = 0.06F;
    public int TOMOPHOBIA_DURATION_TICKS = 100;
    public float TOMOPHOBIA_JAM_CHANCE = 0.25F;
    public float TOMOPHOBIA_COOLDOWN_MULTIPLIER = 1.5F;
    public float TOMOPHOBIA_HEALING_MULTIPLIER = 0.5F;
    public float MALPRACTICE_CONTAMINATION_BONUS = 0.30F;
    public float MALPRACTICE_DEGRADATION_FRACTION = 0.25F;
    public float MALPRACTICE_PARASITE_TRANSFER_BONUS = 0.20F;
    public float MALPRACTICE_GROSS_YIELD_CHANCE = 0.25F;
    public float O_NEGATIVE_FRESHNESS_REDUCTION_PER_LEVEL = 0.08F;
    public float O_NEGATIVE_CONTAMINATION_REDUCTION_PER_LEVEL = 0.10F;
    public float O_NEGATIVE_ORGAN_BOX_DECAY_REDUCTION_PER_LEVEL = 0.20F;

    public boolean ENABLE_ORGAN_BOX = true;
    public boolean ENABLE_ORGAN_FRIDGE = true;
    public boolean ENABLE_ORGAN_FREEZER = true;
    public boolean ENABLE_PARASITES = true;
    public boolean ENABLE_BASE_PARASITE_PACK = true;
    public boolean ENABLE_NATURAL_PARASITE_INFECTION = true;
    public boolean ENABLE_SURGERY_TRANSFER_INFECTION = true;
    public boolean ENABLE_PARASITE_MIGRATION = true;
    public boolean ENABLE_HIDDEN_PARASITES = true;
    public boolean ENABLE_STORAGE_BORNE_INFECTION = true;
    public boolean ENABLE_CAPACITY_PRESSURE_PARASITES = true;
    public java.util.List<String> PARASITE_ENTITY_ALLOWLIST = new ArrayList<String>();
    public java.util.List<String> PARASITE_ENTITY_BLOCKLIST = new ArrayList<String>();
    public Map<String, Boolean> PARASITE_TOGGLES = new LinkedHashMap<String, Boolean>();
    public boolean ENABLE_CORPSE_EXPANSION = false;
    public boolean ENABLE_CORPSE_RENDERING = true;
    public boolean ENABLE_CORPSE_SPAWNING = true;
    public boolean ENABLE_CORPSE_PROCESSING = true;
    public boolean ENABLE_DISSECTING_TABLE = true;
    public boolean ENABLE_GT_CORPSE_MACHINES = true;
    public boolean ENABLE_CORPSE_RECIPE_GENERATION = true;
    public boolean AUTO_GENERATE_CORPSES = true;
    public int CORPSE_AUXILIARY_OUTPUT_SLOTS = 18;
    public int DISSECTING_TABLE_PROCESS_TICKS = 40;
    public int GT_CORPSE_FREEZER_PROCESS_TICKS = 200;
    public int GT_CORPSE_DISSECTION_PROCESS_TICKS = 120;
    public int GT_CORPSE_FREEZER_EUT = 120;
    public int GT_CORPSE_DISSECTION_EUT = 480;
    public int PLAYER_CLAVICLE_CHANCE_NUMERATOR = 1;
    public int PLAYER_CLAVICLE_CHANCE_DENOMINATOR = 100;
    public boolean PRESERVE_STORAGE_CONTENTS_ON_BREAK = true;
    public int ORGAN_BOX_SLOTS = 9;
    public int ORGAN_FRIDGE_SLOTS = 18;
    public int ORGAN_FREEZER_SLOTS = 27;
    public boolean PRESERVATION_ENABLED = true;
    public boolean INITIALIZE_LEGACY_ORGANS_AS_FRESH = true;
    public long DEFAULT_DECAY_TICKS = 24000L;
    public float NORMAL_PRESERVATION_RATE = 1.0F;
    public float ORGAN_BOX_PRESERVATION_RATE = 0.5F;
    public float ORGAN_FRIDGE_PRESERVATION_RATE = 0.25F;
    public float ORGAN_FREEZER_PRESERVATION_RATE = 0.0F;
    public float GT_FREEZER_PRESERVATION_RATE = 0.0F;
    public boolean FREEZER_SUSPENDS_PARASITES = true;
    public float THAW_INTEGRITY_LOSS = 0.03F;
    public float STORAGE_CONTAMINATION_CHANCE = 0.08F;
    public boolean SHOW_FRESHNESS_TOOLTIPS = true;
    public boolean SHOW_CONTAMINATION_TOOLTIPS = true;
    public boolean SHOW_OWNER_WARNINGS = true;
    public boolean RECONCILE_DROPPED_ITEMS = true;
    public boolean RECONCILE_PLAYER_INVENTORIES = true;
    public int PRESERVATION_SWEEP_INTERVAL = 200;
    public boolean DOCTOR_ENABLED = true;
    public boolean ENABLE_DOCTOR_PROFESSION = true;
    public boolean ENABLE_DOCTOR_TRADE_DATA = true;
    public boolean ENABLE_DOCTOR_TREASURE_BOOKS = true;
    public int DOCTOR_PROFESSION_WEIGHT = 1;
    public int DOCTOR_RESTOCK_STOCK_BASE = 4;
    public int DOCTOR_ORGAN_BUY_COUNT_BASE = 2;
    public boolean ENABLE_GROOVYSCRIPT = true;
    public boolean ENABLE_GROOVYSCRIPT_REGISTRY_HOOKS = true;
    public boolean ENABLE_GROOVYSCRIPT_LIVE_CALLBACKS = true;
    public boolean ENABLE_GREGTECH_COMPAT = true;
    public boolean ENABLE_GT_SUPER_FREEZERS = true;
    public boolean ENABLE_GT_QUANTUM_FREEZERS = true;
    public int[] GT_SUPER_FREEZER_GRID_SIZES = new int[] {1, 2, 3, 4, 5};
    public int[] GT_SUPER_FREEZER_SLOT_CAPS = new int[] {2048, 4096, 8192, 16384, 32768};
    public long[] GT_QUANTUM_FREEZER_CAPACITIES = new long[] {4194304L, 8388608L, 16777216L, 33554432L, 67108864L};

    private VivisectionConfigData data = new VivisectionConfigData();
    private File configDirectory;
    private File jsonConfigFile;
    private File defaultsFile;
    private File schemaFile;
    private File dataPackRoot;
    private boolean initialized;

    private CCConfig() {
    }

    public static void load(File legacySuggestedFile) {
        INSTANCE.loadInternal(legacySuggestedFile);
    }

    private void loadInternal(File legacySuggestedFile) {
        if (this.initialized) {
            return;
        }
        File baseConfigDirectory = legacySuggestedFile.getParentFile();
        this.configDirectory = new File(baseConfigDirectory, Tags.MOD_ID);
        this.jsonConfigFile = new File(this.configDirectory, Tags.MOD_ID + ".json");
        this.defaultsFile = new File(this.configDirectory, Tags.MOD_ID + ".defaults.json");
        this.schemaFile = new File(this.configDirectory, Tags.MOD_ID + ".schema.json");
        this.dataPackRoot = new File(this.configDirectory, "data_packs");

        VivisectionConfigData loadedData;
        boolean migratedFromLegacy = false;
        try {
            if (this.jsonConfigFile.isFile()) {
                loadedData = VivisectionJsonConfigIO.read(this.jsonConfigFile);
            } else {
                loadedData = this.importLegacy(legacySuggestedFile);
                migratedFromLegacy = legacySuggestedFile.isFile();
            }
            applyData(loadedData);
            VivisectionJsonConfigIO.write(this.jsonConfigFile, this.data);
            if (this.data.core.writeDefaultsFile) {
                VivisectionJsonConfigIO.writeDefaults(this.defaultsFile);
            }
            if (this.data.core.writeSchemaFile) {
                VivisectionJsonConfigIO.writeSchema(this.schemaFile);
            }
            if (migratedFromLegacy && this.data.debug.logConfigMigration) {
                Vivisection.LOGGER.info(
                    "Migrated legacy Vivisection config {} into canonical JSON config {}",
                    legacySuggestedFile,
                    this.jsonConfigFile
                );
            }
            this.initialized = true;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load Vivisection config", exception);
        }
    }

    public VivisectionConfigData getData() {
        ensureInitialized();
        return data;
    }

    public File getConfigDirectory() {
        ensureInitialized();
        return configDirectory;
    }

    public File getJsonConfigFile() {
        ensureInitialized();
        return jsonConfigFile;
    }

    public File getDefaultsFile() {
        ensureInitialized();
        return defaultsFile;
    }

    public File getSchemaFile() {
        ensureInitialized();
        return schemaFile;
    }

    public File getDataPackRoot() {
        ensureInitialized();
        return this.dataPackRoot;
    }

    public void reapplyCurrentData() {
        ensureInitialized();
        applyData(this.data);
    }

    public void saveCanonicalJson() {
        ensureInitialized();
        try {
            VivisectionJsonConfigIO.write(this.jsonConfigFile, this.data);
            if (this.data.core.writeDefaultsFile) {
                VivisectionJsonConfigIO.writeDefaults(this.defaultsFile);
            }
            if (this.data.core.writeSchemaFile) {
                VivisectionJsonConfigIO.writeSchema(this.schemaFile);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to save Vivisection JSON config", exception);
        }
    }

    private VivisectionConfigData importLegacy(File legacySuggestedFile) {
        VivisectionConfigData imported = new VivisectionConfigData();
        if (!legacySuggestedFile.isFile()) {
            return imported;
        }

        Configuration configuration = new Configuration(legacySuggestedFile);
        configuration.load();

        imported.opening.canOpenOtherPlayers =
            configuration.getBoolean("CAN_OPEN_OTHER_PLAYERS", "core", imported.opening.canOpenOtherPlayers, "Whether other players can be opened.");
        imported.opening.absoluteHealthThreshold =
            configuration.getInt("CHEST_OPENER_ABSOLUTE_HEALTH_THRESHOLD", "core", imported.opening.absoluteHealthThreshold, Integer.MIN_VALUE, Integer.MAX_VALUE, "Absolute health threshold below which a chest can be opened.");
        imported.opening.fractionalHealthThreshold =
            configuration.getFloat("CHEST_OPENER_FRACTIONAL_HEALTH_THRESHOLD", "core", imported.opening.fractionalHealthThreshold, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Fractional health threshold below which a chest can be opened.");
        imported.opening.damage =
            configuration.getFloat("CHEST_OPENER_DAMAGE", "core", imported.opening.damage, 0.0F, Float.POSITIVE_INFINITY, "Base chest opener damage before surgery modifiers.");
        imported.opening.damageMultiplier =
            configuration.getFloat("CHEST_OPENER_DAMAGE_MULTIPLIER", "core", imported.opening.damageMultiplier, 0.0F, Float.POSITIVE_INFINITY, "Global chest opener damage multiplier.");
        imported.opening.extractionDamageFactor =
            configuration.getFloat("CHEST_OPENER_EXTRACTION_DAMAGE_FACTOR", "core", imported.opening.extractionDamageFactor, 0.0F, Float.POSITIVE_INFINITY, "Damage multiplier when using single-organ extraction mode.");
        imported.opening.anesthesiaFactor =
            configuration.getFloat("CHEST_OPENER_ANESTHESIA_FACTOR", "core", imported.opening.anesthesiaFactor, 0.0F, Float.POSITIVE_INFINITY, "Damage multiplier when the target is anesthetized.");
        imported.opening.surgicalDamageReductionPerLevel =
            configuration.getFloat("SURGICAL_DAMAGE_REDUCTION_PER_LEVEL", "core", imported.opening.surgicalDamageReductionPerLevel, 0.0F, 1.0F, "How much each Surgical level reduces chest opener damage.");
        imported.opening.unsupportedEntityMode =
            configuration.getString("UNSUPPORTED_ENTITY_MODE", "core", imported.opening.unsupportedEntityMode, "Fallback mode for unsupported entities: UNOPENABLE, PSEUDO_ORGAN, or DIRT.");

        imported.core.keepChestCavity =
            configuration.getBoolean("KEEP_CHEST_CAVITY", "core", imported.core.keepChestCavity, "Whether the chest cavity persists after death.");
        imported.core.disableOrganRejection =
            configuration.getBoolean("DISABLE_ORGAN_REJECTION", "core", imported.core.disableOrganRejection, "Whether organ rejection is disabled.");

        imported.scores.appendixLuck =
            configuration.getFloat("APPENDIX_LUCK", "core", imported.scores.appendixLuck, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How lucky the appendix is.");
        imported.scores.heartHp =
            configuration.getFloat("HEART_HP", "core", imported.scores.heartHp, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much health each heart is worth.");
        imported.scores.muscleStrength =
            configuration.getFloat("MUSCLE_STRENGTH", "core", imported.scores.muscleStrength, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much 8 stacks of muscles contribute to attack damage.");
        imported.scores.muscleSpeed =
            configuration.getFloat("MUSCLE_SPEED", "core", imported.scores.muscleSpeed, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much 8 stacks of muscles contribute to movement speed.");
        imported.scores.nervesHaste =
            configuration.getFloat("NERVES_HASTE", "core", imported.scores.nervesHaste, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much a spine contributes to mining and attack speed.");
        imported.scores.boneDefense =
            configuration.getFloat("BONE_DEFENSE", "core", imported.scores.boneDefense, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Damage reduction from 4 stacks of ribs.");
        imported.scores.filtrationDurationFactor =
            configuration.getFloat("FILTRATION_DURATION_FACTOR", "core", imported.scores.filtrationDurationFactor, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much extra kidneys reduce poison duration.");
        imported.scores.universalDonorRate =
            configuration.getFloat("UNIVERSAL_DONOR_RATE", "core", imported.scores.universalDonorRate, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Base universal donor rate.");

        imported.passives.organRejectionDamage =
            configuration.getInt("ORGAN_REJECTION_DAMAGE", "core", imported.passives.organRejectionDamage, Integer.MIN_VALUE, Integer.MAX_VALUE, "How much rejecting organs hurts.");
        imported.passives.organRejectionRate =
            configuration.getInt("ORGAN_REJECTION_RATE", "core", imported.passives.organRejectionRate, Integer.MIN_VALUE, Integer.MAX_VALUE, "Base speed of organ rejection in ticks.");
        imported.passives.heartbleedRate =
            configuration.getInt("HEARTBLEED_RATE", "core", imported.passives.heartbleedRate, Integer.MIN_VALUE, Integer.MAX_VALUE, "How fast lacking a heart hurts in ticks.");
        imported.passives.kidneyRate =
            configuration.getInt("KIDNEY_RATE", "core", imported.passives.kidneyRate, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often kidneys prevent blood poisoning in ticks.");
        imported.passives.arrowDodgeDistance =
            configuration.getInt("ARROW_DODGE_DISTANCE", "more", imported.passives.arrowDodgeDistance, Integer.MIN_VALUE, Integer.MAX_VALUE, "How far entities can teleport when dodging projectiles.");
        imported.passives.fireproofDefense =
            configuration.getFloat("FIREPROOF_DEFENSE", "more", imported.passives.fireproofDefense, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Damage reduction from 4 stacks of fireproof organs.");
        imported.passives.impactDefense =
            configuration.getFloat("IMPACT_DEFENSE", "more", imported.passives.impactDefense, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Damage reduction from 4 stacks of impact resistant organs.");
        imported.passives.ironRepairPercent =
            configuration.getFloat("IRON_REPAIR_PERCENT", "more", imported.passives.ironRepairPercent, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Percent healed by iron repair.");
        imported.passives.launchingPower =
            configuration.getFloat("LAUNCHING_POWER", "more", imported.passives.launchingPower, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "Upward velocity per launching stack.");
        imported.passives.maxTeleportAttempts =
            configuration.getInt("MAX_TELEPORT_ATTEMPTS", "more", imported.passives.maxTeleportAttempts, Integer.MIN_VALUE, Integer.MAX_VALUE, "Maximum teleport attempts for dodge logic.");
        imported.passives.photosynthesisFrequency =
            configuration.getInt("PHOTOSYNTHESIS_FREQUENCY", "more", imported.passives.photosynthesisFrequency, Integer.MIN_VALUE, Integer.MAX_VALUE, "Ticks 8 photosynthetic organs need to restore 1 hunger.");
        imported.passives.crystalsynthesisRange =
            configuration.getInt("CRYSTALSYNTHESIS_RANGE", "more", imported.passives.crystalsynthesisRange, Integer.MIN_VALUE, Integer.MAX_VALUE, "Range for linking to an End Crystal.");
        imported.passives.crystalsynthesisFrequency =
            configuration.getInt("CRYSTALSYNTHESIS_FREQUENCY", "more", imported.passives.crystalsynthesisFrequency, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often the End Crystal link updates.");
        imported.passives.ruminationTime =
            configuration.getInt("RUMINATION_TIME", "more", imported.passives.ruminationTime, Integer.MIN_VALUE, Integer.MAX_VALUE, "Time to eat one unit of grass.");
        imported.passives.ruminationGrassPerSquare =
            configuration.getInt("RUMINATION_GRASS_PER_SQUARE", "more", imported.passives.ruminationGrassPerSquare, Integer.MIN_VALUE, Integer.MAX_VALUE, "Grass units per square.");
        imported.passives.ruminationSquaresPerStomach =
            configuration.getInt("RUMINATION_SQUARES_PER_STOMACH", "more", imported.passives.ruminationSquaresPerStomach, Integer.MIN_VALUE, Integer.MAX_VALUE, "Grass squares a stomach can hold.");
        imported.passives.shulkerBulletTargetingRange =
            configuration.getInt("SHULKER_BULLET_TARGETING_RANGE", "more", imported.passives.shulkerBulletTargetingRange, Integer.MIN_VALUE, Integer.MAX_VALUE, "Shulker bullet targeting range.");
        imported.passives.swimspeedFactor =
            configuration.getFloat("SWIMSPEED_FACTOR", "more", imported.passives.swimspeedFactor, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much 8 swimming muscles boost swim speed.");

        imported.food.riskOfPrions =
            configuration.getFloat("RISK_OF_PRIONS", "core", imported.food.riskOfPrions, 0.0F, 1.0F, "Risk of debuffs from human-derived foods.");

        imported.statusEffects.buffPurgingDurationFactor =
            configuration.getFloat("BUFF_PURGING_DURATION_FACTOR", "more", imported.statusEffects.buffPurgingDurationFactor, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much beneficial effects are reduced by buff purging.");
        imported.statusEffects.witheredDurationFactor =
            configuration.getFloat("WITHERED_DURATION_FACTOR", "more", imported.statusEffects.witheredDurationFactor, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much withered bones reduce wither duration.");
        imported.statusEffects.immunosuppressantWitherChance =
            configuration.getFloat("IMMUNOSUPPRESSANT_WITHER_CHANCE", "core", imported.statusEffects.immunosuppressantWitherChance, 0.0F, 1.0F, "Chance to suffer wither backlash when hurt while immunosuppressed.");
        imported.statusEffects.immunosuppressantWitherDuration =
            configuration.getInt("IMMUNOSUPPRESSANT_WITHER_DURATION", "core", imported.statusEffects.immunosuppressantWitherDuration, 1, Integer.MAX_VALUE, "Base wither backlash duration in ticks while immunosuppressed.");

        imported.loot.organBundleLootingBoost =
            configuration.getFloat("ORGAN_BUNDLE_LOOTING_BOOST", "core", imported.loot.organBundleLootingBoost, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, "How much looting boosts organ bundle drops.");

        imported.actives.arrowDodgeCooldown =
            configuration.getInt("ARROW_DODGE_COOLDOWN", "cooldown", imported.actives.arrowDodgeCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can dodge projectiles.");
        imported.actives.dragonBombCooldown =
            configuration.getInt("DRAGON_BOMB_COOLDOWN", "cooldown", imported.actives.dragonBombCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can fire bombs.");
        imported.actives.dragonBreathCooldown =
            configuration.getInt("DRAGON_BREATH_COOLDOWN", "cooldown", imported.actives.dragonBreathCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can fire dragon breath.");
        imported.actives.explosionCooldown =
            configuration.getInt("EXPLOSION_COOLDOWN", "cooldown", imported.actives.explosionCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can try exploding.");
        imported.actives.forcefulSpitCooldown =
            configuration.getInt("FORCEFUL_SPIT_COOLDOWN", "cooldown", imported.actives.forcefulSpitCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can spit.");
        imported.actives.ghastlyCooldown =
            configuration.getInt("GHASTLY_COOLDOWN", "cooldown", imported.actives.ghastlyCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can fire ghast bombs.");
        imported.actives.ironRepairCooldown =
            configuration.getInt("IRON_REPAIR_COOLDOWN", "cooldown", imported.actives.ironRepairCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can use iron to heal.");
        imported.actives.pyromancyCooldown =
            configuration.getInt("PYROMANCY_COOLDOWN", "cooldown", imported.actives.pyromancyCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can spew fireballs.");
        imported.actives.shulkerBulletCooldown =
            configuration.getInt("SHULKER_BULLET_COOLDOWN", "cooldown", imported.actives.shulkerBulletCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can shoot bullets.");
        imported.actives.silkCooldown =
            configuration.getInt("SILK_COOLDOWN", "cooldown", imported.actives.silkCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can lay silk.");
        imported.actives.venomCooldown =
            configuration.getInt("VENOM_COOLDOWN", "cooldown", imported.actives.venomCooldown, Integer.MIN_VALUE, Integer.MAX_VALUE, "How often an entity can poison targets.");

        imported.compat.backroomsIntegration =
            configuration.getBoolean("BACKROOMS_INTEGRATION", "integration", imported.compat.backroomsIntegration, "Retained placeholder for Backrooms integration.");
        imported.compat.backroomsChestOrganLootAttempts =
            configuration.getInt("BACKROOMS_CHEST_ORGAN_LOOT_ATTEMPTS", "integration", imported.compat.backroomsChestOrganLootAttempts, Integer.MIN_VALUE, Integer.MAX_VALUE, "Retained placeholder for Backrooms chest organ loot attempts.");
        imported.compat.backroomsChestOrganLootChance =
            configuration.getFloat("BACKROOMS_CHEST_ORGAN_LOOT_CHANCE", "integration", imported.compat.backroomsChestOrganLootChance, 0.0F, 1.0F, "Retained placeholder for Backrooms chest organ loot chance.");
        imported.compat.requiemIntegration =
            configuration.getBoolean("REQUIEM_INTEGRATION", "integration", imported.compat.requiemIntegration, "Retained placeholder for Requiem integration.");

        return imported;
    }

    private void applyData(VivisectionConfigData loadedData) {
        VivisectionConfigData defaults = new VivisectionConfigData();
        this.data = loadedData == null ? defaults : loadedData;

        if (this.data.core == null) this.data.core = defaults.core;
        if (this.data.opening == null) this.data.opening = defaults.opening;
        if (this.data.scores == null) this.data.scores = defaults.scores;
        if (this.data.passives == null) this.data.passives = defaults.passives;
        if (this.data.actives == null) this.data.actives = defaults.actives;
        if (this.data.food == null) this.data.food = defaults.food;
        if (this.data.statusEffects == null) this.data.statusEffects = defaults.statusEffects;
        if (this.data.loot == null) this.data.loot = defaults.loot;
        if (this.data.recipes == null) this.data.recipes = defaults.recipes;
        if (this.data.enchantments == null) this.data.enchantments = defaults.enchantments;
        if (this.data.parasites == null) this.data.parasites = defaults.parasites;
        if (this.data.corpses == null) this.data.corpses = defaults.corpses;
        if (this.data.storage == null) this.data.storage = defaults.storage;
        if (this.data.preservation == null) this.data.preservation = defaults.preservation;
        if (this.data.doctor == null) this.data.doctor = defaults.doctor;
        if (this.data.unsupportedEntities == null) this.data.unsupportedEntities = defaults.unsupportedEntities;
        if (this.data.scripting == null) this.data.scripting = defaults.scripting;
        if (this.data.gregtech == null) this.data.gregtech = defaults.gregtech;
        if (this.data.compat == null) this.data.compat = defaults.compat;
        if (this.data.debug == null) this.data.debug = defaults.debug;
        if (this.data.storage.fridgeAcceptedTags == null) {
            this.data.storage.fridgeAcceptedTags = new ArrayList<String>(defaults.storage.fridgeAcceptedTags);
        }
        if (this.data.storage.freezerAcceptedTags == null) {
            this.data.storage.freezerAcceptedTags = new ArrayList<String>(defaults.storage.freezerAcceptedTags);
        }
        if (this.data.parasites.entityAllowlist == null) {
            this.data.parasites.entityAllowlist = new ArrayList<String>(defaults.parasites.entityAllowlist);
        }
        if (this.data.parasites.entityBlocklist == null) {
            this.data.parasites.entityBlocklist = new ArrayList<String>(defaults.parasites.entityBlocklist);
        }
        if (this.data.parasites.parasiteToggles == null) {
            this.data.parasites.parasiteToggles = new LinkedHashMap<String, Boolean>(defaults.parasites.parasiteToggles);
        }
        if (this.data.gregtech.superFreezerGridSizes == null || this.data.gregtech.superFreezerGridSizes.length != 5) {
            this.data.gregtech.superFreezerGridSizes =
                Arrays.copyOf(defaults.gregtech.superFreezerGridSizes, defaults.gregtech.superFreezerGridSizes.length);
        }
        if (this.data.gregtech.superFreezerSlotCaps == null || this.data.gregtech.superFreezerSlotCaps.length != 5) {
            this.data.gregtech.superFreezerSlotCaps =
                Arrays.copyOf(defaults.gregtech.superFreezerSlotCaps, defaults.gregtech.superFreezerSlotCaps.length);
        }
        if (this.data.gregtech.quantumFreezerCapacities == null || this.data.gregtech.quantumFreezerCapacities.length != 5) {
            this.data.gregtech.quantumFreezerCapacities =
                Arrays.copyOf(defaults.gregtech.quantumFreezerCapacities, defaults.gregtech.quantumFreezerCapacities.length);
        }
        this.data.storage.organBoxSlots = sanitizeChestSlotCount(this.data.storage.organBoxSlots);
        this.data.storage.organFridgeSlots = sanitizeChestSlotCount(this.data.storage.organFridgeSlots);
        this.data.storage.organFreezerSlots = sanitizeChestSlotCount(this.data.storage.organFreezerSlots);
        for (int i = 0; i < this.data.gregtech.superFreezerGridSizes.length; i++) {
            this.data.gregtech.superFreezerGridSizes[i] = Math.max(1, this.data.gregtech.superFreezerGridSizes[i]);
            this.data.gregtech.superFreezerSlotCaps[i] = Math.max(1, this.data.gregtech.superFreezerSlotCaps[i]);
            this.data.gregtech.quantumFreezerCapacities[i] =
                Math.max(1L, this.data.gregtech.quantumFreezerCapacities[i]);
        }

        this.ORGAN_BUNDLE_LOOTING_BOOST = this.data.loot.organBundleLootingBoost;
        this.UNIVERSAL_DONOR_RATE = this.data.scores.universalDonorRate;
        this.ORGAN_REJECTION_DAMAGE = this.data.passives.organRejectionDamage;
        this.ORGAN_REJECTION_RATE = this.data.passives.organRejectionRate;
        this.HEARTBLEED_RATE = this.data.passives.heartbleedRate;
        this.KIDNEY_RATE = this.data.passives.kidneyRate;
        this.FILTRATION_DURATION_FACTOR = this.data.scores.filtrationDurationFactor;
        this.APPENDIX_LUCK = this.data.scores.appendixLuck;
        this.HEART_HP = this.data.scores.heartHp;
        this.MUSCLE_STRENGTH = this.data.scores.muscleStrength;
        this.MUSCLE_SPEED = this.data.scores.muscleSpeed;
        this.NERVES_HASTE = this.data.scores.nervesHaste;
        this.BONE_DEFENSE = this.data.scores.boneDefense;
        this.RISK_OF_PRIONS = this.data.food.riskOfPrions;
        this.CHEST_OPENER_ABSOLUTE_HEALTH_THRESHOLD = this.data.opening.absoluteHealthThreshold;
        this.CHEST_OPENER_FRACTIONAL_HEALTH_THRESHOLD = this.data.opening.fractionalHealthThreshold;
        this.CHEST_OPENER_DAMAGE = this.data.opening.damage;
        this.CHEST_OPENER_DAMAGE_MULTIPLIER = this.data.opening.damageMultiplier;
        this.CHEST_OPENER_EXTRACTION_DAMAGE_FACTOR = this.data.opening.extractionDamageFactor;
        this.CHEST_OPENER_ANESTHESIA_FACTOR = this.data.opening.anesthesiaFactor;
        this.SURGICAL_DAMAGE_REDUCTION_PER_LEVEL = this.data.opening.surgicalDamageReductionPerLevel;
        this.CAN_OPEN_OTHER_PLAYERS = this.data.opening.canOpenOtherPlayers;
        this.KEEP_CHEST_CAVITY = this.data.core.keepChestCavity;
        this.DISABLE_ORGAN_REJECTION = this.data.core.disableOrganRejection;
        this.UNSUPPORTED_ENTITY_MODE = parseUnsupportedEntityMode(this.data.opening.unsupportedEntityMode);
        this.IMMUNOSUPPRESSANT_WITHER_CHANCE = this.data.statusEffects.immunosuppressantWitherChance;
        this.IMMUNOSUPPRESSANT_WITHER_DURATION = this.data.statusEffects.immunosuppressantWitherDuration;

        this.ARROW_DODGE_DISTANCE = this.data.passives.arrowDodgeDistance;
        this.BUFF_PURGING_DURATION_FACTOR = this.data.statusEffects.buffPurgingDurationFactor;
        this.CRYSTALSYNTHESIS_RANGE = this.data.passives.crystalsynthesisRange;
        this.CRYSTALSYNTHESIS_FREQUENCY = this.data.passives.crystalsynthesisFrequency;
        this.FIREPROOF_DEFENSE = this.data.passives.fireproofDefense;
        this.IMPACT_DEFENSE = this.data.passives.impactDefense;
        this.IRON_REPAIR_PERCENT = this.data.passives.ironRepairPercent;
        this.LAUNCHING_POWER = this.data.passives.launchingPower;
        this.MAX_TELEPORT_ATTEMPTS = this.data.passives.maxTeleportAttempts;
        this.PHOTOSYNTHESIS_FREQUENCY = this.data.passives.photosynthesisFrequency;
        this.RUMINATION_TIME = this.data.passives.ruminationTime;
        this.RUMINATION_GRASS_PER_SQUARE = this.data.passives.ruminationGrassPerSquare;
        this.RUMINATION_SQUARES_PER_STOMACH = this.data.passives.ruminationSquaresPerStomach;
        this.SHULKER_BULLET_TARGETING_RANGE = this.data.passives.shulkerBulletTargetingRange;
        this.SWIMSPEED_FACTOR = this.data.passives.swimspeedFactor;
        this.WITHERED_DURATION_FACTOR = this.data.statusEffects.witheredDurationFactor;

        this.ARROW_DODGE_COOLDOWN = this.data.actives.arrowDodgeCooldown;
        this.DRAGON_BOMB_COOLDOWN = this.data.actives.dragonBombCooldown;
        this.DRAGON_BREATH_COOLDOWN = this.data.actives.dragonBreathCooldown;
        this.EXPLOSION_COOLDOWN = this.data.actives.explosionCooldown;
        this.FORCEFUL_SPIT_COOLDOWN = this.data.actives.forcefulSpitCooldown;
        this.GHASTLY_COOLDOWN = this.data.actives.ghastlyCooldown;
        this.IRON_REPAIR_COOLDOWN = this.data.actives.ironRepairCooldown;
        this.PYROMANCY_COOLDOWN = this.data.actives.pyromancyCooldown;
        this.SHULKER_BULLET_COOLDOWN = this.data.actives.shulkerBulletCooldown;
        this.SILK_COOLDOWN = this.data.actives.silkCooldown;
        this.VENOM_COOLDOWN = this.data.actives.venomCooldown;

        this.BACKROOMS_INTEGRATION = this.data.compat.backroomsIntegration;
        this.BACKROOMS_CHEST_ORGAN_LOOT_ATTEMPTS = this.data.compat.backroomsChestOrganLootAttempts;
        this.BACKROOMS_CHEST_ORGAN_LOOT_CHANCE = this.data.compat.backroomsChestOrganLootChance;
        this.REQUIEM_INTEGRATION = this.data.compat.requiemIntegration;

        this.ENABLE_SURGICAL_RECOVERY_EFFECTS = this.data.enchantments.enableSurgicalRecoveryEffects;
        this.ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS = this.data.enchantments.enableTomophobiaDisruptionEffects;
        this.ENABLE_MALPRACTICE_DEGRADATION_EFFECTS = this.data.enchantments.enableMalpracticeDegradationEffects;
        this.ENABLE_O_NEGATIVE_COMPATIBILITY_EFFECTS = this.data.enchantments.enableONegativeCompatibilityEffects;
        this.ENABLE_O_NEGATIVE_STORAGE_EFFECTS = this.data.enchantments.enableONegativeStorageEffects;
        this.SURGICAL_CONTAMINATION_REDUCTION_PER_LEVEL = this.data.enchantments.surgicalContaminationReductionPerLevel;
        this.SURGICAL_DEGRADATION_REDUCTION_PER_LEVEL = this.data.enchantments.surgicalDegradationReductionPerLevel;
        this.SURGICAL_FRESHNESS_REDUCTION_PER_LEVEL = this.data.enchantments.surgicalFreshnessReductionPerLevel;
        this.TOMOPHOBIA_DURATION_TICKS = Math.max(20, this.data.enchantments.tomophobiaDurationTicks);
        this.TOMOPHOBIA_JAM_CHANCE = this.data.enchantments.tomophobiaJamChance;
        this.TOMOPHOBIA_COOLDOWN_MULTIPLIER = Math.max(1.0F, this.data.enchantments.tomophobiaCooldownMultiplier);
        this.TOMOPHOBIA_HEALING_MULTIPLIER = this.data.enchantments.tomophobiaHealingMultiplier;
        this.MALPRACTICE_CONTAMINATION_BONUS = this.data.enchantments.malpracticeContaminationBonus;
        this.MALPRACTICE_DEGRADATION_FRACTION = this.data.enchantments.malpracticeDegradationFraction;
        this.MALPRACTICE_PARASITE_TRANSFER_BONUS = this.data.enchantments.malpracticeParasiteTransferBonus;
        this.MALPRACTICE_GROSS_YIELD_CHANCE = this.data.enchantments.malpracticeGrossYieldChance;
        this.O_NEGATIVE_FRESHNESS_REDUCTION_PER_LEVEL = this.data.enchantments.oNegativeFreshnessReductionPerLevel;
        this.O_NEGATIVE_CONTAMINATION_REDUCTION_PER_LEVEL = this.data.enchantments.oNegativeContaminationReductionPerLevel;
        this.O_NEGATIVE_ORGAN_BOX_DECAY_REDUCTION_PER_LEVEL = this.data.enchantments.oNegativeOrganBoxDecayReductionPerLevel;

        this.ENABLE_PARASITES = this.data.parasites.enabled;
        this.ENABLE_BASE_PARASITE_PACK = this.data.parasites.enableBasePack;
        this.ENABLE_NATURAL_PARASITE_INFECTION = this.data.parasites.enableNaturalInfection;
        this.ENABLE_SURGERY_TRANSFER_INFECTION = this.data.parasites.enableSurgeryTransferInfection;
        this.ENABLE_PARASITE_MIGRATION = this.data.parasites.enableMigration;
        this.ENABLE_HIDDEN_PARASITES = this.data.parasites.enableHiddenParasites;
        this.ENABLE_STORAGE_BORNE_INFECTION = this.data.parasites.enableStorageBorneInfection;
        this.ENABLE_CAPACITY_PRESSURE_PARASITES = this.data.parasites.enableCapacityPressure;
        this.PARASITE_ENTITY_ALLOWLIST = new ArrayList<String>(this.data.parasites.entityAllowlist);
        this.PARASITE_ENTITY_BLOCKLIST = new ArrayList<String>(this.data.parasites.entityBlocklist);
        this.PARASITE_TOGGLES = new LinkedHashMap<String, Boolean>(this.data.parasites.parasiteToggles);
        this.ENABLE_CORPSE_EXPANSION = this.data.corpses.enabled;
        this.ENABLE_CORPSE_RENDERING = this.data.corpses.enableRendering;
        this.ENABLE_CORPSE_SPAWNING = this.data.corpses.enableSpawning;
        this.ENABLE_CORPSE_PROCESSING = this.data.corpses.enableProcessing;
        this.ENABLE_DISSECTING_TABLE = this.data.corpses.enableDissectingTable;
        this.ENABLE_GT_CORPSE_MACHINES = this.data.corpses.enableGregTechMachines;
        this.ENABLE_CORPSE_RECIPE_GENERATION = this.data.corpses.enableRecipeGeneration;
        this.AUTO_GENERATE_CORPSES = this.data.corpses.autoGenerateEligibleEntities;
        this.CORPSE_AUXILIARY_OUTPUT_SLOTS = Math.max(9, this.data.corpses.auxiliaryOutputSlots);
        this.DISSECTING_TABLE_PROCESS_TICKS = Math.max(1, this.data.corpses.tableProcessTicks);
        this.GT_CORPSE_FREEZER_PROCESS_TICKS = Math.max(1, this.data.corpses.gtFreezerProcessTicks);
        this.GT_CORPSE_DISSECTION_PROCESS_TICKS = Math.max(1, this.data.corpses.gtDissectionProcessTicks);
        this.GT_CORPSE_FREEZER_EUT = Math.max(1, this.data.corpses.gtFreezerEuT);
        this.GT_CORPSE_DISSECTION_EUT = Math.max(1, this.data.corpses.gtDissectionEuT);
        this.PLAYER_CLAVICLE_CHANCE_NUMERATOR = Math.max(0, this.data.corpses.playerClavicleChanceNumerator);
        this.PLAYER_CLAVICLE_CHANCE_DENOMINATOR = Math.max(1, this.data.corpses.playerClavicleChanceDenominator);
        this.ENABLE_ORGAN_BOX = this.data.storage.enableOrganBox;
        this.ENABLE_ORGAN_FRIDGE = this.data.storage.enableOrganFridge;
        this.ENABLE_ORGAN_FREEZER = this.data.storage.enableOrganFreezer;
        this.PRESERVE_STORAGE_CONTENTS_ON_BREAK = this.data.storage.preserveContentsOnBreak;
        this.ORGAN_BOX_SLOTS = this.data.storage.organBoxSlots;
        this.ORGAN_FRIDGE_SLOTS = this.data.storage.organFridgeSlots;
        this.ORGAN_FREEZER_SLOTS = this.data.storage.organFreezerSlots;
        this.PRESERVATION_ENABLED = this.data.preservation.enabled;
        this.INITIALIZE_LEGACY_ORGANS_AS_FRESH = this.data.preservation.initializeLegacyOrgansAsFresh;
        this.DEFAULT_DECAY_TICKS = this.data.preservation.defaultDecayTicks;
        this.NORMAL_PRESERVATION_RATE = this.data.preservation.normalRate;
        this.ORGAN_BOX_PRESERVATION_RATE = this.data.preservation.organBoxRate;
        this.ORGAN_FRIDGE_PRESERVATION_RATE = this.data.preservation.fridgeRate;
        this.ORGAN_FREEZER_PRESERVATION_RATE = this.data.preservation.freezerRate;
        this.GT_FREEZER_PRESERVATION_RATE = this.data.preservation.gtFreezerRate;
        this.FREEZER_SUSPENDS_PARASITES = this.data.preservation.freezerSuspendsParasites;
        this.THAW_INTEGRITY_LOSS = this.data.preservation.thawIntegrityLoss;
        this.STORAGE_CONTAMINATION_CHANCE = this.data.preservation.storageContaminationChance;
        this.SHOW_FRESHNESS_TOOLTIPS = this.data.preservation.showFreshnessTooltips;
        this.SHOW_CONTAMINATION_TOOLTIPS = this.data.preservation.showContaminationTooltips;
        this.SHOW_OWNER_WARNINGS = this.data.preservation.showOwnerWarnings;
        this.RECONCILE_DROPPED_ITEMS = this.data.preservation.reconcileDroppedItems;
        this.RECONCILE_PLAYER_INVENTORIES = this.data.preservation.reconcilePlayerInventories;
        this.PRESERVATION_SWEEP_INTERVAL = this.data.preservation.inventorySweepInterval;
        this.DOCTOR_ENABLED = this.data.doctor.enabled;
        this.ENABLE_DOCTOR_PROFESSION = this.data.doctor.enableVillagerProfession;
        this.ENABLE_DOCTOR_TRADE_DATA = this.data.doctor.enableTradeData;
        this.ENABLE_DOCTOR_TREASURE_BOOKS = this.data.doctor.enableTreasureBookOffers;
        this.DOCTOR_PROFESSION_WEIGHT = this.data.doctor.professionWeight;
        this.DOCTOR_RESTOCK_STOCK_BASE = this.data.doctor.restockStockBase;
        this.DOCTOR_ORGAN_BUY_COUNT_BASE = this.data.doctor.organBuyCountBase;
        this.ENABLE_GROOVYSCRIPT = this.data.scripting.enableGroovyScript;
        this.ENABLE_GROOVYSCRIPT_REGISTRY_HOOKS = this.data.scripting.enableRegistryHooks;
        this.ENABLE_GROOVYSCRIPT_LIVE_CALLBACKS = this.data.scripting.enableLiveCallbacks;
        this.ENABLE_GREGTECH_COMPAT = this.data.gregtech.enabled;
        this.ENABLE_GT_SUPER_FREEZERS = this.data.gregtech.enableSuperFreezers;
        this.ENABLE_GT_QUANTUM_FREEZERS = this.data.gregtech.enableQuantumFreezers;
        this.GT_SUPER_FREEZER_GRID_SIZES = Arrays.copyOf(this.data.gregtech.superFreezerGridSizes, this.data.gregtech.superFreezerGridSizes.length);
        this.GT_SUPER_FREEZER_SLOT_CAPS = Arrays.copyOf(this.data.gregtech.superFreezerSlotCaps, this.data.gregtech.superFreezerSlotCaps.length);
        this.GT_QUANTUM_FREEZER_CAPACITIES = Arrays.copyOf(this.data.gregtech.quantumFreezerCapacities, this.data.gregtech.quantumFreezerCapacities.length);
    }

    public enum UnsupportedEntityMode {
        UNOPENABLE,
        PSEUDO_ORGAN,
        DIRT
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            loadInternal(new File(Loader.instance().getConfigDir(), Tags.MOD_ID + ".cfg"));
        }
    }

    private static UnsupportedEntityMode parseUnsupportedEntityMode(String rawMode) {
        if (rawMode == null) {
            return UnsupportedEntityMode.UNOPENABLE;
        }
        try {
            return UnsupportedEntityMode.valueOf(rawMode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return UnsupportedEntityMode.UNOPENABLE;
        }
    }

    private static int sanitizeChestSlotCount(int rawSlots) {
        int clamped = Math.max(9, rawSlots);
        int remainder = clamped % 9;
        return remainder == 0 ? clamped : clamped + (9 - remainder);
    }

    public boolean isParasiteEnabled(net.minecraft.util.ResourceLocation parasiteId) {
        if (!this.ENABLE_PARASITES || parasiteId == null) {
            return false;
        }
        Boolean enabled = this.PARASITE_TOGGLES.get(parasiteId.toString());
        if (enabled == null) {
            enabled = this.PARASITE_TOGGLES.get(parasiteId.getPath());
        }
        return enabled == null || enabled.booleanValue();
    }
}
