package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

final class ChestCavityAssignmentSerializer {

    private final CCCompatibilityResolver resolver;

    ChestCavityAssignmentSerializer(CCCompatibilityResolver resolver) {
        this.resolver = resolver;
    }

    Map<ResourceLocation, ResourceLocation> read(ResourceLocation sourceId, ChestCavityAssignmentJsonFormat json) {
        if (json.chestcavity == null) {
            throw new JsonSyntaxException("Chest cavity assignment " + sourceId + " must define chestcavity");
        }
        if (json.entities == null) {
            throw new JsonSyntaxException("Chest cavity assignment " + sourceId + " must define entities");
        }
        Map<ResourceLocation, ResourceLocation> assignments = new LinkedHashMap<ResourceLocation, ResourceLocation>();
        ResourceLocation typeId = CCDataIds.parse(json.chestcavity);
        for (JsonElement element : json.entities) {
            ResourceLocation retainedEntityId = CCDataIds.parse(element.getAsString());
            assignments.put(resolver.normalizeEntityId(retainedEntityId), typeId);
        }
        return assignments;
    }
}

final class ChestCavityAssignmentJsonFormat {
    public String chestcavity;
    public com.google.gson.JsonArray entities;
}
