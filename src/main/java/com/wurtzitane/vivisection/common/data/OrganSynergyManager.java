package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OrganSynergyManager {

    private static final Map<ResourceLocation, OrganSynergyDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, OrganSynergyDefinition>();
    private static final Map<ResourceLocation, OrganSynergyDefinition> SCRIPTED_DEFINITIONS =
        new LinkedHashMap<ResourceLocation, OrganSynergyDefinition>();

    private OrganSynergyManager() {
    }

    public static void load(CCDataManifest manifest, List<ResourceFile> externalResources) throws IOException {
        DEFINITIONS.clear();
        for (String resourcePath : manifest.organSynergies) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            OrganSynergyJsonFormat json = CCClasspathResources.readJson(resourcePath, OrganSynergyJsonFormat.class);
            register(sourceId, json, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            OrganSynergyJsonFormat json = CCClasspathResources.readJson(resourceFile.getFile(), OrganSynergyJsonFormat.class);
            register(sourceId, json, resourceFile.getDisplayPath());
        }
        DEFINITIONS.putAll(SCRIPTED_DEFINITIONS);
        Vivisection.LOGGER.info(
            "Loaded {} organ synergy definitions ({} external).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static Map<ResourceLocation, OrganSynergyDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    public static OrganSynergyDefinition get(ResourceLocation id) {
        return DEFINITIONS.get(id);
    }

    public static void registerScripted(OrganSynergyDefinition definition) {
        SCRIPTED_DEFINITIONS.put(definition.getId(), definition);
        DEFINITIONS.put(definition.getId(), definition);
    }

    public static void clearScripted() {
        SCRIPTED_DEFINITIONS.clear();
    }

    private static void register(ResourceLocation sourceId, OrganSynergyJsonFormat json, String displayPath) {
        if (json == null) {
            throw new JsonSyntaxException("Missing organ synergy definition in " + displayPath);
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "organ_synergies/") : CCDataIds.parse(json.id);
        DEFINITIONS.put(
            id,
            new OrganSynergyDefinition(
                id,
                readIds(json.requiredTags),
                Math.max(1, json.minCount),
                json.maxCount <= 0 ? Integer.MAX_VALUE : json.maxCount,
                CCOrganScoreSerializer.readScores(id, json.scoreBonuses),
                readPowers(id, json.powerBonuses)
            )
        );
    }

    private static Map<ResourceLocation, Float> readPowers(ResourceLocation sourceId, JsonArray values) {
        Map<ResourceLocation, Float> bonuses = new LinkedHashMap<ResourceLocation, Float>();
        if (values == null) {
            return bonuses;
        }
        for (com.google.gson.JsonElement element : values) {
            com.google.gson.JsonObject object = element.getAsJsonObject();
            if (!object.has("id") || !object.has("value")) {
                throw new JsonSyntaxException("Malformed organ synergy power bonus in " + sourceId);
            }
            bonuses.put(CCDataIds.parse(object.get("id").getAsString()), Float.valueOf(object.get("value").getAsFloat()));
        }
        return bonuses;
    }

    private static List<ResourceLocation> readIds(List<String> values) {
        List<ResourceLocation> ids = new ArrayList<ResourceLocation>();
        if (values == null) {
            return ids;
        }
        for (String value : values) {
            ids.add(CCDataIds.parse(value));
        }
        return ids;
    }

    private static ResourceLocation deriveId(ResourceLocation sourceId, String prefix) {
        String path = sourceId.getPath();
        if (path.startsWith(prefix) && path.endsWith(".json")) {
            return new ResourceLocation(sourceId.getNamespace(), path.substring(prefix.length(), path.length() - 5));
        }
        return sourceId;
    }
}

final class OrganSynergyJsonFormat {
    public String id;
    @SerializedName("required_tags")
    public List<String> requiredTags = new ArrayList<String>();
    @SerializedName("min_count")
    public int minCount = 2;
    @SerializedName("max_count")
    public int maxCount = Integer.MAX_VALUE;
    @SerializedName("score_bonuses")
    public JsonArray scoreBonuses = new JsonArray();
    @SerializedName("power_bonuses")
    public JsonArray powerBonuses = new JsonArray();
}
