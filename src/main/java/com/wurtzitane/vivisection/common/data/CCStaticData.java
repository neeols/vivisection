package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinitionManager;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public final class CCStaticData {

    private static final String MANIFEST_PATH = "data/chestcavity/port_manifest.json";

    private static boolean loaded;
    private static CCDataManifest manifest;
    private static CCCompatibilityResolver compatibilityResolver;
    private static CCExternalDataPacks externalDataPacks = CCExternalDataPacks.empty();
    private static final CCItemTagManager ITEM_TAG_MANAGER = new CCItemTagManager();
    private static final DefaultChestCavityTypeManager DEFAULT_TYPE_MANAGER = new DefaultChestCavityTypeManager();
    private static final GeneratedChestCavityTypeManager GENERATED_TYPE_MANAGER = new GeneratedChestCavityTypeManager();
    private static final EntityAssignmentManager ENTITY_ASSIGNMENT_MANAGER = new EntityAssignmentManager();

    private CCStaticData() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        try {
            manifest = CCClasspathResources.readJson(MANIFEST_PATH, CCDataManifest.class);
            compatibilityResolver = new CCCompatibilityResolver(manifest);
            externalDataPacks = CCExternalDataPacks.discover(com.wurtzitane.vivisection.common.config.CCConfig.INSTANCE.getDataPackRoot());
            ITEM_TAG_MANAGER.load(manifest, compatibilityResolver, externalDataPacks.getItemTags());
            OrganPowerManager.load(manifest, externalDataPacks.getOrganPowers());
            ProjectilePayloadManager.load(manifest, externalDataPacks.getProjectilePayloads());
            ParasiteManager.load(manifest, externalDataPacks.getParasites());
            OrganSynergyManager.load(manifest, externalDataPacks.getOrganSynergies());
            EquipmentAugmentManager.load(manifest, compatibilityResolver, externalDataPacks.getEquipmentAugments());
            PreservationProfileManager.load(manifest, compatibilityResolver, externalDataPacks.getPreservationProfiles());
            OrganManager.load(manifest, compatibilityResolver, externalDataPacks.getOrgans());
            DoctorTradeManager.load(manifest, compatibilityResolver, externalDataPacks.getDoctorTrades());
            ChestCavityTypeSerializer typeSerializer = new ChestCavityTypeSerializer(compatibilityResolver, ITEM_TAG_MANAGER);
            DEFAULT_TYPE_MANAGER.load(manifest, typeSerializer, externalDataPacks.getTypes());
            GENERATED_TYPE_MANAGER.load(manifest, typeSerializer, externalDataPacks.getTypes());
            ChestCavityTypes.rebuild(DEFAULT_TYPE_MANAGER, GENERATED_TYPE_MANAGER);
            ENTITY_ASSIGNMENT_MANAGER.load(manifest, compatibilityResolver, externalDataPacks.getEntityAssignments());
            CorpseDefinitionManager.load(manifest, compatibilityResolver, externalDataPacks.getCorpses(), ENTITY_ASSIGNMENT_MANAGER);
            loaded = true;
            logSummary();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load retained chest cavity data", exception);
        }
    }

    public static CCCompatibilityResolver getCompatibilityResolver() {
        return compatibilityResolver;
    }

    public static CCItemTagManager getItemTagManager() {
        return ITEM_TAG_MANAGER;
    }

    public static DefaultChestCavityTypeManager getDefaultTypeManager() {
        return DEFAULT_TYPE_MANAGER;
    }

    public static GeneratedChestCavityTypeManager getGeneratedTypeManager() {
        return GENERATED_TYPE_MANAGER;
    }

    public static EntityAssignmentManager getEntityAssignmentManager() {
        return ENTITY_ASSIGNMENT_MANAGER;
    }

    public static CCExternalDataPacks getExternalDataPacks() {
        return externalDataPacks;
    }

    private static void logSummary() {
        Vivisection.LOGGER.info(
            "Retained data startup load: organs={}, powers={}, payloads={}, parasites={}, synergies={}, augments={}, types={} (default={}, generated={}), assignments={}, external_resources={}",
            Integer.valueOf(OrganManager.getAll().size()),
            Integer.valueOf(OrganPowerManager.getAll().size()),
            Integer.valueOf(ProjectilePayloadManager.getAll().size()),
            Integer.valueOf(ParasiteManager.getAll().size()),
            Integer.valueOf(OrganSynergyManager.getAll().size()),
            Integer.valueOf(EquipmentAugmentManager.getAll().size()),
            Integer.valueOf(ChestCavityTypes.size()),
            Integer.valueOf(DEFAULT_TYPE_MANAGER.size()),
            Integer.valueOf(GENERATED_TYPE_MANAGER.size()),
            Integer.valueOf(ENTITY_ASSIGNMENT_MANAGER.size()),
            Integer.valueOf(externalDataPacks.totalResources())
        );
        Vivisection.LOGGER.info(
            "Retained corpse load: definitions={} (external={}).",
            Integer.valueOf(CorpseDefinitionManager.size()),
            Integer.valueOf(externalDataPacks.getCorpses().size())
        );
        List<String> prunedEntries = manifest == null || manifest.pruning == null || manifest.pruning.entries == null
            ? Collections.<String>emptyList()
            : manifest.pruning.entries;
        Vivisection.LOGGER.info("Retained data pruned entries: {}", Integer.valueOf(prunedEntries.size()));
        for (String entry : prunedEntries) {
            Vivisection.LOGGER.info("Pruned: {}", entry);
        }
    }
}
