package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EntityAssignmentManager {

    private final Map<ResourceLocation, ResourceLocation> assignments =
        new LinkedHashMap<ResourceLocation, ResourceLocation>();
    private final Map<ResourceLocation, ResourceLocation> scriptedAssignments =
        new LinkedHashMap<ResourceLocation, ResourceLocation>();

    public void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        assignments.clear();
        ChestCavityAssignmentSerializer serializer = new ChestCavityAssignmentSerializer(resolver);
        for (String resourcePath : manifest.entityAssignments) {
            loadAssignments(
                CCDataIds.resourceIdFromManifestPath(resourcePath),
                CCClasspathResources.readJson(resourcePath, ChestCavityAssignmentJsonFormat.class),
                serializer,
                resourcePath,
                false
            );
        }
        for (ResourceFile resourceFile : externalResources) {
            loadAssignments(
                resourceFile.getResourceId(),
                CCClasspathResources.readJson(resourceFile.getFile(), ChestCavityAssignmentJsonFormat.class),
                serializer,
                resourceFile.getDisplayPath(),
                true
            );
        }
        assignments.putAll(scriptedAssignments);
    }

    public Map<ResourceLocation, ResourceLocation> getAll() {
        return Collections.unmodifiableMap(assignments);
    }

    public int size() {
        return assignments.size();
    }

    public ResourceLocation getAssignedType(ResourceLocation entityId) {
        return assignments.get(entityId);
    }

    public void registerScripted(ResourceLocation entityId, ResourceLocation typeId) {
        if (entityId == null || typeId == null) {
            return;
        }
        scriptedAssignments.put(entityId, typeId);
        assignments.put(entityId, typeId);
    }

    public void clearScripted() {
        scriptedAssignments.clear();
    }

    private boolean isSupportedEntity(ResourceLocation entityId) {
        return "minecraft:player".equals(entityId.toString()) || ForgeRegistries.ENTITIES.containsKey(entityId);
    }

    private void loadAssignments(
        ResourceLocation sourceId,
        ChestCavityAssignmentJsonFormat json,
        ChestCavityAssignmentSerializer serializer,
        String displayPath,
        boolean allowOverride
    ) {
        try {
            for (Map.Entry<ResourceLocation, ResourceLocation> entry : serializer.read(sourceId, json).entrySet()) {
                if (isSupportedEntity(entry.getKey()) && ChestCavityTypes.hasType(entry.getValue())) {
                    if (allowOverride || !assignments.containsKey(entry.getKey())) {
                        assignments.put(entry.getKey(), entry.getValue());
                    }
                } else {
                    Vivisection.LOGGER.warn(
                        "Skipping retained assignment {} -> {} from {}",
                        entry.getKey(),
                        entry.getValue(),
                        sourceId
                    );
                }
            }
        } catch (RuntimeException exception) {
            Vivisection.LOGGER.error("Failed to load retained entity assignment {}", displayPath, exception);
        }
    }
}
