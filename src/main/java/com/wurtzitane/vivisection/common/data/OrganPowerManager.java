package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OrganPowerManager {

    private static final Map<ResourceLocation, OrganPowerDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, OrganPowerDefinition>();
    private static final Map<ResourceLocation, OrganPowerDefinition> SCRIPTED_DEFINITIONS =
        new LinkedHashMap<ResourceLocation, OrganPowerDefinition>();

    private OrganPowerManager() {
    }

    public static void load(CCDataManifest manifest, List<ResourceFile> externalResources) throws IOException {
        DEFINITIONS.clear();
        for (String resourcePath : manifest.organPowers) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            OrganPowerJsonFormat json = CCClasspathResources.readJson(resourcePath, OrganPowerJsonFormat.class);
            register(sourceId, json, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            OrganPowerJsonFormat json = CCClasspathResources.readJson(resourceFile.getFile(), OrganPowerJsonFormat.class);
            register(sourceId, json, resourceFile.getDisplayPath());
        }
        DEFINITIONS.putAll(SCRIPTED_DEFINITIONS);
        Vivisection.LOGGER.info(
            "Loaded {} organ power definitions ({} external).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static Map<ResourceLocation, OrganPowerDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    public static OrganPowerDefinition get(ResourceLocation id) {
        return DEFINITIONS.get(id);
    }

    public static void registerScripted(OrganPowerDefinition definition) {
        SCRIPTED_DEFINITIONS.put(definition.getId(), definition);
        DEFINITIONS.put(definition.getId(), definition);
    }

    public static void clearScripted() {
        SCRIPTED_DEFINITIONS.clear();
    }

    private static void register(ResourceLocation sourceId, OrganPowerJsonFormat json, String displayPath) {
        if (json == null) {
            throw new JsonSyntaxException("Missing organ power definition in " + displayPath);
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "organ_powers/") : CCDataIds.parse(json.id);
        ResourceLocation handlerId = json.handler == null ? id : CCDataIds.parse(json.handler);
        DEFINITIONS.put(
            id,
            new OrganPowerDefinition(
                id,
                handlerId,
                json.sortOrder,
                json.minDisplayValue,
                json.displayScale,
                json.showWhenZero
            )
        );
    }

    private static ResourceLocation deriveId(ResourceLocation sourceId, String prefix) {
        String path = sourceId.getPath();
        if (path.startsWith(prefix) && path.endsWith(".json")) {
            return new ResourceLocation(sourceId.getNamespace(), path.substring(prefix.length(), path.length() - 5));
        }
        return sourceId;
    }
}

final class OrganPowerJsonFormat {
    public String id;
    public String handler;
    public int sortOrder;
    public float minDisplayValue = 0.01F;
    public float displayScale = 1.0F;
    public boolean showWhenZero;
}
