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

public final class ParasiteManager {

    private static final Map<ResourceLocation, ParasiteDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, ParasiteDefinition>();
    private static final Map<ResourceLocation, ParasiteDefinition> SCRIPTED_DEFINITIONS =
        new LinkedHashMap<ResourceLocation, ParasiteDefinition>();

    private ParasiteManager() {
    }

    public static void load(CCDataManifest manifest, List<ResourceFile> externalResources) throws IOException {
        DEFINITIONS.clear();
        for (String resourcePath : manifest.parasites) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            ParasiteJsonFormat json = CCClasspathResources.readJson(resourcePath, ParasiteJsonFormat.class);
            register(sourceId, json, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            ParasiteJsonFormat json = CCClasspathResources.readJson(resourceFile.getFile(), ParasiteJsonFormat.class);
            register(sourceId, json, resourceFile.getDisplayPath());
        }
        DEFINITIONS.putAll(SCRIPTED_DEFINITIONS);
        Vivisection.LOGGER.info(
            "Loaded {} parasite definitions ({} external).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static ParasiteDefinition get(ResourceLocation id) {
        return DEFINITIONS.get(id);
    }

    public static Map<ResourceLocation, ParasiteDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    public static void registerScripted(ParasiteDefinition definition) {
        SCRIPTED_DEFINITIONS.put(definition.getId(), definition);
        DEFINITIONS.put(definition.getId(), definition);
    }

    public static void clearScripted() {
        SCRIPTED_DEFINITIONS.clear();
    }

    private static void register(ResourceLocation sourceId, ParasiteJsonFormat json, String displayPath) {
        if (json == null) {
            throw new JsonSyntaxException("Missing parasite definition in " + displayPath);
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "parasites/") : CCDataIds.parse(json.id);
        DEFINITIONS.put(
            id,
            new ParasiteDefinition(
                id,
                readIds(json.hostTags),
                readIds(json.infectionSourceTags),
                Math.max(20, json.moveInterval),
                Math.max(1, json.perHostLimit),
                CCOrganScoreSerializer.readScores(id, json.scoreModifiers),
                readPowers(id, json.powerModifiers)
            )
        );
    }

    private static Map<ResourceLocation, Float> readPowers(ResourceLocation sourceId, JsonArray values) {
        Map<ResourceLocation, Float> modifiers = new LinkedHashMap<ResourceLocation, Float>();
        if (values == null) {
            return modifiers;
        }
        for (com.google.gson.JsonElement element : values) {
            com.google.gson.JsonObject object = element.getAsJsonObject();
            if (!object.has("id") || !object.has("value")) {
                throw new JsonSyntaxException("Malformed parasite power modifier in " + sourceId);
            }
            modifiers.put(CCDataIds.parse(object.get("id").getAsString()), Float.valueOf(object.get("value").getAsFloat()));
        }
        return modifiers;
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

final class ParasiteJsonFormat {
    public String id;
    @SerializedName("host_tags")
    public List<String> hostTags = new ArrayList<String>();
    @SerializedName("infection_source_tags")
    public List<String> infectionSourceTags = new ArrayList<String>();
    @SerializedName("move_interval")
    public int moveInterval = 200;
    @SerializedName("per_host_limit")
    public int perHostLimit = 1;
    @SerializedName("score_modifiers")
    public JsonArray scoreModifiers = new JsonArray();
    @SerializedName("power_modifiers")
    public JsonArray powerModifiers = new JsonArray();
}
