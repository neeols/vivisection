package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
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
        if (CCConfig.INSTANCE.ENABLE_BASE_PARASITE_PACK) {
            for (String resourcePath : manifest.parasites) {
                ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
                ParasiteJsonFormat json = CCClasspathResources.readJson(resourcePath, ParasiteJsonFormat.class);
                register(sourceId, json, resourcePath);
            }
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
                ParasiteBehavior.fromString(json.behavior),
                readIds(json.hostTags),
                readIds(json.preferredHostTags),
                readIds(json.infectionSourceTags),
                Math.max(20, json.moveInterval),
                Math.max(1, json.perHostLimit),
                Math.max(0, json.hiddenUntilStage),
                json.storageBorne,
                json.suspendInFreezer,
                json.baseGrowth <= 0.0F ? 0.0125F : json.baseGrowth,
                Math.max(0.05F, json.stageOneProgress),
                Math.max(Math.max(0.1F, json.stageOneProgress), json.stageTwoProgress),
                Math.max(Math.max(0.2F, json.stageTwoProgress), json.stageThreeProgress),
                Math.max(Math.max(0.3F, json.stageThreeProgress), json.terminalProgress),
                Math.max(0.0F, json.needleReduction),
                Math.max(0.0F, json.detoxReduction),
                Math.max(0, json.detoxSuppressionTicks),
                Math.max(0, json.immunosuppressantSuppressionTicks),
                Math.max(0.0F, json.immunosuppressantGrowth),
                Math.max(0.0F, json.needleCureThreshold),
                readBehaviorValues(json.behaviorValues),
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

    private static Map<String, Float> readBehaviorValues(JsonObject values) {
        Map<String, Float> parsed = new LinkedHashMap<String, Float>();
        if (values == null) {
            return parsed;
        }
        for (Map.Entry<String, com.google.gson.JsonElement> entry : values.entrySet()) {
            if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isNumber()) {
                throw new JsonSyntaxException("Malformed parasite behavior value for key " + entry.getKey());
            }
            parsed.put(entry.getKey(), Float.valueOf(entry.getValue().getAsFloat()));
        }
        return parsed;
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
    public String behavior;
    @SerializedName("host_tags")
    public List<String> hostTags = new ArrayList<String>();
    @SerializedName("preferred_host_tags")
    public List<String> preferredHostTags = new ArrayList<String>();
    @SerializedName("infection_source_tags")
    public List<String> infectionSourceTags = new ArrayList<String>();
    @SerializedName("move_interval")
    public int moveInterval = 200;
    @SerializedName("per_host_limit")
    public int perHostLimit = 1;
    @SerializedName("hidden_until_stage")
    public int hiddenUntilStage = 0;
    @SerializedName("storage_borne")
    public boolean storageBorne;
    @SerializedName("suspend_in_freezer")
    public boolean suspendInFreezer;
    @SerializedName("base_growth")
    public float baseGrowth = 0.0125F;
    @SerializedName("stage_one_progress")
    public float stageOneProgress = 0.2F;
    @SerializedName("stage_two_progress")
    public float stageTwoProgress = 0.45F;
    @SerializedName("stage_three_progress")
    public float stageThreeProgress = 0.75F;
    @SerializedName("terminal_progress")
    public float terminalProgress = 1.0F;
    @SerializedName("needle_reduction")
    public float needleReduction = 0.55F;
    @SerializedName("detox_reduction")
    public float detoxReduction = 0.2F;
    @SerializedName("detox_suppression_ticks")
    public int detoxSuppressionTicks = 20 * 30;
    @SerializedName("immunosuppressant_suppression_ticks")
    public int immunosuppressantSuppressionTicks = 20 * 20;
    @SerializedName("immunosuppressant_growth")
    public float immunosuppressantGrowth = 0.06F;
    @SerializedName("needle_cure_threshold")
    public float needleCureThreshold = 0.25F;
    @SerializedName("behavior_values")
    public JsonObject behaviorValues = new JsonObject();
    @SerializedName("score_modifiers")
    public JsonArray scoreModifiers = new JsonArray();
    @SerializedName("power_modifiers")
    public JsonArray powerModifiers = new JsonArray();
}
