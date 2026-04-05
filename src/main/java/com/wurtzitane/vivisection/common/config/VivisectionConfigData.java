package com.wurtzitane.vivisection.common.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VivisectionConfigData {

    public int schemaVersion = 1;
    public Core core = new Core();
    public Opening opening = new Opening();
    public Scores scores = new Scores();
    public Passives passives = new Passives();
    public Actives actives = new Actives();
    public Food food = new Food();
    public StatusEffects statusEffects = new StatusEffects();
    public Loot loot = new Loot();
    public Recipes recipes = new Recipes();
    public Enchantments enchantments = new Enchantments();
    public Parasites parasites = new Parasites();
    public Corpses corpses = new Corpses();
    public Storage storage = new Storage();
    public Preservation preservation = new Preservation();
    public Doctor doctor = new Doctor();
    public UnsupportedEntities unsupportedEntities = new UnsupportedEntities();
    public Scripting scripting = new Scripting();
    public GregTech gregtech = new GregTech();
    public Compat compat = new Compat();
    public Debug debug = new Debug();

    public static final class Core {
        public boolean enabled = true;
        public boolean keepChestCavity = false;
        public boolean disableOrganRejection = false;
        public boolean writeDefaultsFile = true;
        public boolean writeSchemaFile = true;
    }

    public static final class Opening {
        public boolean canOpenOtherPlayers = false;
        public boolean canOpenNonPlayers = true;
        public boolean creativeModeSafeOpening = true;
        public boolean spectatorSafeNoOp = true;
        public int absoluteHealthThreshold = 20;
        public float fractionalHealthThreshold = 0.5F;
        public float damage = 4.0F;
        public float damageMultiplier = 1.0F;
        public float extractionDamageFactor = 0.75F;
        public float anesthesiaFactor = 0.35F;
        public float surgicalDamageReductionPerLevel = 0.25F;
        public String unsupportedEntityMode = "UNOPENABLE";
        public boolean sendUnsupportedEntityMessage = true;
    }

    public static final class Scores {
        public float appendixLuck = 0.1F;
        public float heartHp = 4.0F;
        public float muscleStrength = 1.0F;
        public float muscleSpeed = 0.5F;
        public float nervesHaste = 0.1F;
        public float boneDefense = 0.5F;
        public float filtrationDurationFactor = 1.0F;
        public float universalDonorRate = 0.1F;
    }

    public static final class Passives {
        public int organRejectionDamage = 2;
        public int organRejectionRate = 600;
        public int heartbleedRate = 20;
        public int kidneyRate = 60;
        public int arrowDodgeDistance = 32;
        public float fireproofDefense = 0.75F;
        public float impactDefense = 0.75F;
        public float ironRepairPercent = 0.25F;
        public float launchingPower = 0.1F;
        public int maxTeleportAttempts = 5;
        public int photosynthesisFrequency = 50;
        public int crystalsynthesisRange = 32;
        public int crystalsynthesisFrequency = 10;
        public int ruminationTime = 400;
        public int ruminationGrassPerSquare = 2;
        public int ruminationSquaresPerStomach = 3;
        public int shulkerBulletTargetingRange = 20;
        public float swimspeedFactor = 1.0F;
    }

    public static final class Actives {
        public int arrowDodgeCooldown = 200;
        public int dragonBombCooldown = 200;
        public int dragonBreathCooldown = 200;
        public int explosionCooldown = 200;
        public int forcefulSpitCooldown = 20;
        public int ghastlyCooldown = 60;
        public int ironRepairCooldown = 1200;
        public int pyromancyCooldown = 78;
        public int shulkerBulletCooldown = 100;
        public int silkCooldown = 20;
        public int venomCooldown = 40;
    }

    public static final class Food {
        public float riskOfPrions = 0.01F;
        public boolean rewriteFoodEffects = true;
        public boolean rewriteFoodStats = true;
    }

    public static final class StatusEffects {
        public float buffPurgingDurationFactor = 0.5F;
        public float witheredDurationFactor = 0.5F;
        public float immunosuppressantWitherChance = 0.35F;
        public int immunosuppressantWitherDuration = 100;
        public boolean enableAnesthesia = true;
        public boolean enableImmunosuppression = true;
        public boolean enableDetoxTea = true;
    }

    public static final class Loot {
        public float organBundleLootingBoost = 0.04F;
        public boolean enableOrganDrops = true;
        public boolean enableSalvageDrops = true;
        public boolean preserveCompatibilityOnDeath = true;
    }

    public static final class Recipes {
        public boolean enableRetainedCrafting = true;
        public boolean enableRetainedSmelting = true;
        public boolean enableSalvageRecipes = true;
        public boolean enableVenomInfusion = true;
    }

    public static final class Enchantments {
        public boolean enableSurgicalRecoveryEffects = true;
        public boolean enableTomophobiaDisruptionEffects = true;
        public boolean enableMalpracticeDegradationEffects = true;
        public boolean enableONegativeCompatibilityEffects = true;
        public boolean enableONegativeStorageEffects = true;
        public float surgicalContaminationReductionPerLevel = 0.10F;
        public float surgicalDegradationReductionPerLevel = 0.10F;
        public float surgicalFreshnessReductionPerLevel = 0.06F;
        public int tomophobiaDurationTicks = 100;
        public float tomophobiaJamChance = 0.25F;
        public float tomophobiaCooldownMultiplier = 1.5F;
        public float tomophobiaHealingMultiplier = 0.5F;
        public float malpracticeContaminationBonus = 0.30F;
        public float malpracticeDegradationFraction = 0.25F;
        public float malpracticeParasiteTransferBonus = 0.20F;
        public float malpracticeGrossYieldChance = 0.25F;
        public float oNegativeFreshnessReductionPerLevel = 0.08F;
        public float oNegativeContaminationReductionPerLevel = 0.10F;
        public float oNegativeOrganBoxDecayReductionPerLevel = 0.20F;
    }

    public static final class Parasites {
        public boolean enabled = true;
        public boolean enableBasePack = true;
        public boolean enableNaturalInfection = true;
        public boolean enableSurgeryTransferInfection = true;
        public boolean enableMigration = true;
        public boolean enableHiddenParasites = true;
        public boolean enableStorageBorneInfection = true;
        public boolean enableCapacityPressure = true;
        public List<String> entityAllowlist = new ArrayList<String>();
        public List<String> entityBlocklist = new ArrayList<String>();
        public Map<String, Boolean> parasiteToggles = new LinkedHashMap<String, Boolean>();
    }

    public static final class Corpses {
        public boolean enabled = false;
        public boolean enableRendering = true;
        public boolean enableSpawning = true;
        public boolean enableProcessing = true;
        public boolean enableDissectingTable = true;
        public boolean enableGregTechMachines = true;
        public boolean enableRecipeGeneration = true;
        public boolean autoGenerateEligibleEntities = true;
        public int auxiliaryOutputSlots = 18;
        public int tableProcessTicks = 40;
        public int gtFreezerProcessTicks = 200;
        public int gtDissectionProcessTicks = 120;
        public int gtFreezerEuT = 120;
        public int gtDissectionEuT = 480;
        public int playerClavicleChanceNumerator = 1;
        public int playerClavicleChanceDenominator = 100;
    }

    public static final class Storage {
        public boolean enableOrganBox = true;
        public boolean enableOrganFridge = true;
        public boolean enableOrganFreezer = true;
        public boolean preserveContentsOnBreak = true;
        public int organBoxSlots = 9;
        public int organFridgeSlots = 18;
        public int organFreezerSlots = 27;
        public List<String> fridgeAcceptedTags = new ArrayList<String>(
            Arrays.asList(
                "chestcavity:medical_storage",
                "chestcavity:medical_supplies",
                "chestcavity:transplant_relevant"
            )
        );
        public List<String> freezerAcceptedTags = new ArrayList<String>(
            Arrays.asList(
                "chestcavity:medical_storage",
                "chestcavity:medical_supplies",
                "chestcavity:transplant_relevant"
            )
        );
    }

    public static final class Preservation {
        public boolean enabled = true;
        public boolean initializeLegacyOrgansAsFresh = true;
        public long defaultDecayTicks = 24000L;
        public float normalRate = 1.0F;
        public float organBoxRate = 0.5F;
        public float fridgeRate = 0.25F;
        public float freezerRate = 0.0F;
        public float gtFreezerRate = 0.0F;
        public boolean freezerSuspendsParasites = true;
        public float thawIntegrityLoss = 0.03F;
        public float storageContaminationChance = 0.08F;
        public boolean showFreshnessTooltips = true;
        public boolean showContaminationTooltips = true;
        public boolean showOwnerWarnings = true;
        public boolean reconcileDroppedItems = true;
        public boolean reconcilePlayerInventories = true;
        public int inventorySweepInterval = 200;
    }

    public static final class Doctor {
        public boolean enabled = true;
        public boolean enableVillagerProfession = true;
        public boolean enableTradeData = true;
        public boolean enableTreasureBookOffers = true;
        public int professionWeight = 1;
        public int restockStockBase = 4;
        public int organBuyCountBase = 2;
    }

    public static final class UnsupportedEntities {
        public boolean enabled = true;
        public boolean diagnoseCommand = true;
        public boolean allowFallbackOpening = true;
        public boolean messageOnUnsupported = true;
    }

    public static final class Scripting {
        public boolean enableGroovyScript = true;
        public boolean enableRegistryHooks = true;
        public boolean enableLiveCallbacks = true;
        public boolean restartRequired = true;
        public boolean logRegistrations = false;
    }

    public static final class GregTech {
        public boolean enabled = true;
        public boolean enableSuperFreezers = true;
        public boolean enableQuantumFreezers = true;
        public int[] superFreezerGridSizes = new int[] {1, 2, 3, 4, 5};
        public int[] superFreezerSlotCaps = new int[] {2048, 4096, 8192, 16384, 32768};
        public long[] quantumFreezerCapacities = new long[] {
            4194304L,
            8388608L,
            16777216L,
            33554432L,
            67108864L
        };
    }

    public static final class Compat {
        public boolean backroomsIntegration = true;
        public int backroomsChestOrganLootAttempts = 2;
        public float backroomsChestOrganLootChance = 0.2F;
        public boolean requiemIntegration = true;
    }

    public static final class Debug {
        public boolean logConfigMigration = true;
        public boolean logPreservationReconciliation = false;
        public boolean logDoctorTrades = false;
        public boolean logGroovyBridge = false;
        public boolean logGregTechCompat = false;
    }
}
