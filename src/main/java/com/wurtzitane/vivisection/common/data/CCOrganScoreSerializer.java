package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.wurtzitane.vivisection.Vivisection;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

final class CCOrganScoreSerializer {

    private CCOrganScoreSerializer() {
    }

    static Map<ResourceLocation, Float> readScores(ResourceLocation sourceId, JsonArray jsonArray) {
        Map<ResourceLocation, Float> organScores = new LinkedHashMap<ResourceLocation, Float>();
        if (jsonArray == null) {
            return organScores;
        }
        for (JsonElement entry : jsonArray) {
            try {
                JsonObject object = entry.getAsJsonObject();
                if (!object.has("id") || !object.has("value")) {
                    Vivisection.LOGGER.warn("Skipping malformed organ score entry in {}", sourceId);
                    continue;
                }
                ResourceLocation scoreId = CCDataIds.normalizeRuntimeNamespace(
                    CCDataIds.parse(object.get("id").getAsString())
                );
                organScores.put(scoreId, Float.valueOf(object.get("value").getAsFloat()));
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.warn("Failed to parse organ score entry in {}", sourceId, exception);
            }
        }
        return organScores;
    }
}
