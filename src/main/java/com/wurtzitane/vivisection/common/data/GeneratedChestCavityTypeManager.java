package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GeneratedChestCavityTypeManager {

    private static final String DEFAULT_TYPE_ID = "chestcavity:types/default.json";
    private static final String NULL_TYPE_ID = "chestcavity:types/null.json";

    private final Map<ResourceLocation, GeneratedChestCavityType> types =
        new LinkedHashMap<ResourceLocation, GeneratedChestCavityType>();

    public void load(
        CCDataManifest manifest,
        ChestCavityTypeSerializer serializer,
        List<ResourceFile> externalResources
    ) throws IOException {
        types.clear();
        for (String resourcePath : manifest.types) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            String sourceKey = sourceId.toString();
            if (DEFAULT_TYPE_ID.equals(sourceKey) || NULL_TYPE_ID.equals(sourceKey)) {
                continue;
            }
            loadType(sourceId, CCClasspathResources.readJson(resourcePath, ChestCavityTypeJsonFormat.class), serializer, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            String sourceKey = sourceId.toString();
            if (DEFAULT_TYPE_ID.equals(sourceKey) || NULL_TYPE_ID.equals(sourceKey)) {
                continue;
            }
            loadType(
                sourceId,
                CCClasspathResources.readJson(resourceFile.getFile(), ChestCavityTypeJsonFormat.class),
                serializer,
                resourceFile.getDisplayPath()
            );
        }
    }

    public Map<ResourceLocation, GeneratedChestCavityType> getAll() {
        return Collections.unmodifiableMap(types);
    }

    public int size() {
        return types.size();
    }

    private void loadType(
        ResourceLocation sourceId,
        ChestCavityTypeJsonFormat json,
        ChestCavityTypeSerializer serializer,
        String displayPath
    ) {
        try {
            types.put(sourceId, serializer.read(sourceId, json, new GeneratedChestCavityType()));
        } catch (RuntimeException exception) {
            Vivisection.LOGGER.error("Failed to load retained generated chest cavity type {}", displayPath, exception);
        }
    }
}
