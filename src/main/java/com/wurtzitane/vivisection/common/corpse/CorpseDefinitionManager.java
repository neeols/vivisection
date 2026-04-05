package com.wurtzitane.vivisection.common.corpse;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCClasspathResources;
import com.wurtzitane.vivisection.common.data.CCCompatibilityResolver;
import com.wurtzitane.vivisection.common.data.CCDataIds;
import com.wurtzitane.vivisection.common.data.CCDataManifest;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import com.wurtzitane.vivisection.common.data.EntityAssignmentManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CorpseDefinitionManager {

    private static final Map<ResourceLocation, CorpseDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, CorpseDefinition>();
    private static final Map<ResourceLocation, ResourceLocation> DEFINITIONS_BY_ENTITY =
        new LinkedHashMap<ResourceLocation, ResourceLocation>();
    private static final Map<ResourceLocation, CorpseDefinition> SCRIPTED_DEFINITIONS =
        new LinkedHashMap<ResourceLocation, CorpseDefinition>();

    private CorpseDefinitionManager() {
    }

    public static void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources,
        EntityAssignmentManager entityAssignmentManager
    ) throws IOException {
        DEFINITIONS.clear();
        DEFINITIONS_BY_ENTITY.clear();

        for (String resourcePath : manifest.corpses) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            register(
                sourceId,
                CCClasspathResources.readJson(resourcePath, CorpseDefinitionJsonFormat.class),
                resolver,
                resourcePath,
                false
            );
        }
        for (ResourceFile resourceFile : externalResources) {
            register(
                resourceFile.getResourceId(),
                CCClasspathResources.readJson(resourceFile.getFile(), CorpseDefinitionJsonFormat.class),
                resolver,
                resourceFile.getDisplayPath(),
                true
            );
        }
        if (CCConfig.INSTANCE.AUTO_GENERATE_CORPSES) {
            autoGenerate(entityAssignmentManager);
        }
        for (CorpseDefinition definition : SCRIPTED_DEFINITIONS.values()) {
            put(definition);
        }
        Vivisection.LOGGER.info(
            "Loaded {} corpse definitions ({} external overlays, autoGenerate={}).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size()),
            Boolean.valueOf(CCConfig.INSTANCE.AUTO_GENERATE_CORPSES)
        );
    }

    public static Map<ResourceLocation, CorpseDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    public static int size() {
        return DEFINITIONS.size();
    }

    public static CorpseDefinition get(ResourceLocation definitionId) {
        return DEFINITIONS.get(definitionId);
    }

    public static CorpseDefinition getForEntity(ResourceLocation entityId) {
        ResourceLocation definitionId = DEFINITIONS_BY_ENTITY.get(entityId);
        return definitionId == null ? null : DEFINITIONS.get(definitionId);
    }

    public static boolean hasCorpseForEntity(ResourceLocation entityId) {
        return DEFINITIONS_BY_ENTITY.containsKey(entityId);
    }

    public static void registerScripted(CorpseDefinition definition) {
        if (definition == null) {
            return;
        }
        SCRIPTED_DEFINITIONS.put(definition.getId(), definition);
        put(definition);
    }

    public static void clearScripted() {
        SCRIPTED_DEFINITIONS.clear();
    }

    public static CorpseDefinition createAutoDefinition(ResourceLocation entityId) {
        return new CorpseDefinition(
            autoId(entityId),
            entityId,
            CorpseRenderMode.ENTITY,
            Collections.<ItemStack>emptyList(),
            Collections.<CorpseOutputEntry>emptyList(),
            CorpseProcessorProfile.defaults(),
            true
        );
    }

    private static void autoGenerate(EntityAssignmentManager entityAssignmentManager) {
        for (ResourceLocation entityId : entityAssignmentManager.getAll().keySet()) {
            if (DEFINITIONS_BY_ENTITY.containsKey(entityId)) {
                continue;
            }
            if (!"minecraft:player".equals(entityId.toString()) && !ForgeRegistries.ENTITIES.containsKey(entityId)) {
                continue;
            }
            put(createAutoDefinition(entityId));
        }
    }

    private static void register(
        ResourceLocation sourceId,
        CorpseDefinitionJsonFormat json,
        CCCompatibilityResolver resolver,
        String displayPath,
        boolean allowOverride
    ) {
        try {
            if (json == null || json.entity == null || json.entity.isEmpty()) {
                throw new JsonSyntaxException("Corpse definition " + displayPath + " must define entity");
            }
            ResourceLocation entityId = resolver.normalizeEntityId(CCDataIds.parse(json.entity));
            ResourceLocation definitionId = json.id == null || json.id.isEmpty()
                ? deriveId(sourceId)
                : new ResourceLocation(json.id);
            CorpseRenderMode renderMode = parseRenderMode(json.renderMode);
            CorpseDefinition definition = new CorpseDefinition(
                definitionId,
                entityId,
                renderMode,
                readDeterministicOutputs(json.deterministicOutputs, resolver, displayPath),
                readRareOutputs(json.rareOutputs, resolver, displayPath),
                new CorpseProcessorProfile(
                    json.tableProcessTicks <= 0 ? CCConfig.INSTANCE.DISSECTING_TABLE_PROCESS_TICKS : json.tableProcessTicks,
                    json.gtFreezerProcessTicks <= 0 ? CCConfig.INSTANCE.GT_CORPSE_FREEZER_PROCESS_TICKS : json.gtFreezerProcessTicks,
                    json.gtDissectionProcessTicks <= 0 ? CCConfig.INSTANCE.GT_CORPSE_DISSECTION_PROCESS_TICKS : json.gtDissectionProcessTicks,
                    json.gtFreezerEuT <= 0 ? CCConfig.INSTANCE.GT_CORPSE_FREEZER_EUT : json.gtFreezerEuT,
                    json.gtDissectionEuT <= 0 ? CCConfig.INSTANCE.GT_CORPSE_DISSECTION_EUT : json.gtDissectionEuT
                ),
                false
            );
            if (allowOverride || !DEFINITIONS_BY_ENTITY.containsKey(entityId)) {
                put(definition);
            }
        } catch (RuntimeException exception) {
            Vivisection.LOGGER.error("Failed to load corpse definition {}", displayPath, exception);
        }
    }

    private static void put(CorpseDefinition definition) {
        DEFINITIONS.put(definition.getId(), definition);
        DEFINITIONS_BY_ENTITY.put(definition.getEntityId(), definition.getId());
    }

    private static ResourceLocation deriveId(ResourceLocation sourceId) {
        String path = sourceId.getPath();
        if (path.startsWith("corpses/") && path.endsWith(".json")) {
            path = path.substring("corpses/".length(), path.length() - ".json".length());
        }
        return new ResourceLocation(Tags.MOD_ID, path.replace('/', '_'));
    }

    private static ResourceLocation autoId(ResourceLocation entityId) {
        return new ResourceLocation(Tags.MOD_ID, "auto_corpse/" + entityId.getNamespace() + "/" + entityId.getPath());
    }

    private static CorpseRenderMode parseRenderMode(String rawMode) {
        if (rawMode == null || rawMode.isEmpty()) {
            return CorpseRenderMode.ENTITY;
        }
        try {
            return CorpseRenderMode.valueOf(rawMode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return CorpseRenderMode.ENTITY;
        }
    }

    private static List<ItemStack> readDeterministicOutputs(
        List<CorpseStackJson> entries,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }
        List<ItemStack> outputs = new ArrayList<ItemStack>(entries.size());
        for (CorpseStackJson entry : entries) {
            outputs.add(resolveStack(entry, resolver, displayPath));
        }
        return outputs;
    }

    private static List<CorpseOutputEntry> readRareOutputs(
        List<CorpseOutputJson> entries,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }
        List<CorpseOutputEntry> outputs = new ArrayList<CorpseOutputEntry>(entries.size());
        for (CorpseOutputJson entry : entries) {
            outputs.add(
                new CorpseOutputEntry(
                    resolveStack(entry, resolver, displayPath),
                    Math.max(0, entry.numerator),
                    Math.max(1, entry.denominator),
                    entry.ultraRare ? CorpseOutputTier.ULTRA_RARE : CorpseOutputTier.RARE
                )
            );
        }
        return outputs;
    }

    private static ItemStack resolveStack(
        CorpseStackJson entry,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (entry == null || entry.item == null || entry.item.isEmpty()) {
            throw new JsonSyntaxException("Corpse output in " + displayPath + " must define item");
        }
        CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(CCDataIds.parse(entry.item));
        if (itemReference == null) {
            throw new JsonSyntaxException("Unsupported corpse output item " + entry.item + " in " + displayPath);
        }
        ItemStack stack = itemReference.createStack(Math.max(1, entry.count));
        if (entry.nbt != null) {
            stack.setTagCompound(entry.nbt.copy());
        }
        return stack;
    }
}

final class CorpseDefinitionJsonFormat {
    public String id;
    public String entity;
    public String renderMode = "ENTITY";
    public List<CorpseStackJson> deterministicOutputs = new ArrayList<CorpseStackJson>();
    public List<CorpseOutputJson> rareOutputs = new ArrayList<CorpseOutputJson>();
    public int tableProcessTicks;
    public int gtFreezerProcessTicks;
    public int gtDissectionProcessTicks;
    public int gtFreezerEuT;
    public int gtDissectionEuT;
}

class CorpseStackJson {
    public String item;
    public int count = 1;
    public net.minecraft.nbt.NBTTagCompound nbt;
}

final class CorpseOutputJson extends CorpseStackJson {
    public int numerator = 1;
    public int denominator = 1;
    public boolean ultraRare;
}
