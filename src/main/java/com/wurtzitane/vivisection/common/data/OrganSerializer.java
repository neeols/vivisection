package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class OrganSerializer {

    Entry read(ResourceLocation sourceId, OrganJsonFormat organJson) {
        if (organJson.itemID == null) {
            throw new JsonSyntaxException("Organ " + sourceId + " must define itemID");
        }
        if (organJson.organScores == null) {
            throw new JsonSyntaxException("Organ " + sourceId + " must define organScores");
        }
        OrganData organData = new OrganData();
        organData.pseudoOrgan = organJson.pseudoOrgan;
        ResourceLocation itemId = CCDataIds.parse(organJson.itemID);
        organData.artificial = organJson.artificial || isArtificialItemId(itemId);
        organData.parasiteHost = organJson.parasiteHost == null ? !organData.artificial : organJson.parasiteHost.booleanValue();
        organData.parasiteCapacity = organJson.parasiteCapacity == null ? 1 : Math.max(0, organJson.parasiteCapacity.intValue());
        organData.organScores.putAll(CCOrganScoreSerializer.readScores(sourceId, organJson.organScores));
        organData.powers.putAll(readPowers(sourceId, organJson.powers));
        organData.organTags.addAll(readOrganTags(sourceId, organJson.organTags));
        if (organJson.preservationProfile != null && !organJson.preservationProfile.isEmpty()) {
            organData.preservationProfileId = CCDataIds.parse(organJson.preservationProfile);
        }
        if (organJson.decayTarget != null && !organJson.decayTarget.isEmpty()) {
            organData.decayTargetItemId = CCDataIds.parse(organJson.decayTarget);
            organData.decayTargetMeta = organJson.decayTargetMeta;
        }
        if (organJson.decayTicks != null) {
            organData.decayTicks = organJson.decayTicks.longValue();
        }
        if (organJson.projectilePayloads != null) {
            for (String projectilePayloadId : organJson.projectilePayloads) {
                organData.projectilePayloadIds.add(CCDataIds.parse(projectilePayloadId));
            }
        }
        organData.organTags.addAll(inferOrganTags(itemId, organData));
        organData.organTags = new ArrayList<ResourceLocation>(new LinkedHashSet<ResourceLocation>(organData.organTags));
        return new Entry(itemId, organData);
    }

    private Map<ResourceLocation, Float> readPowers(ResourceLocation sourceId, JsonObject powersJson) {
        java.util.LinkedHashMap<ResourceLocation, Float> powers =
            new java.util.LinkedHashMap<ResourceLocation, Float>();
        if (powersJson == null) {
            return powers;
        }
        for (Map.Entry<String, JsonElement> entry : powersJson.entrySet()) {
            if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isNumber()) {
                throw new JsonSyntaxException("Organ " + sourceId + " power " + entry.getKey() + " must be numeric");
            }
            powers.put(CCDataIds.parse(entry.getKey()), Float.valueOf(entry.getValue().getAsFloat()));
        }
        return powers;
    }

    private List<ResourceLocation> readOrganTags(ResourceLocation sourceId, List<String> organTagValues) {
        List<ResourceLocation> organTags = new ArrayList<ResourceLocation>();
        if (organTagValues == null) {
            return organTags;
        }
        for (String organTagValue : organTagValues) {
            if (organTagValue == null || organTagValue.trim().isEmpty()) {
                throw new JsonSyntaxException("Organ " + sourceId + " contains an empty organ tag");
            }
            organTags.add(CCDataIds.parse(organTagValue));
        }
        return organTags;
    }

    private Set<ResourceLocation> inferOrganTags(ResourceLocation itemId, OrganData organData) {
        LinkedHashSet<ResourceLocation> tags = new LinkedHashSet<ResourceLocation>();
        String path = itemId.getPath();

        if (organData.pseudoOrgan) {
            tags.add(tag("pseudo"));
        }
        if (organData.artificial || path.startsWith("golem_") || path.startsWith("piston_") || path.startsWith("compressor_")
            || path.startsWith("filter_") || path.endsWith("_frame") || path.endsWith("_satchel")) {
            tags.add(tag("artificial"));
            tags.add(tag("construct"));
        }
        if (path.startsWith("rotten_") || path.startsWith("withered_")) {
            tags.add(tag("rotten"));
        }
        if (path.contains("fish") || path.contains("gill") || path.contains("saltwater") || path.contains("guardian")
            || path.contains("squid") || path.contains("siphon") || path.contains("lens")) {
            tags.add(tag("aquatic"));
        }
        if (path.contains("guardian")) {
            tags.add(tag("guardian"));
        }
        if (path.contains("squid") || path.contains("siphon")) {
            tags.add(tag("cephalopod"));
        }
        if (path.contains("heart")) {
            tags.add(tag("heart"));
        }
        if (path.contains("lung") || path.contains("gills") || path.contains("gill") || path.contains("funnel")) {
            tags.add(tag("respiratory"));
        }
        if (path.contains("kidney") || path.contains("filter")) {
            tags.add(tag("kidney"));
        }
        if (path.contains("liver")) {
            tags.add(tag("liver"));
        }
        if (path.contains("spleen")) {
            tags.add(tag("spleen"));
        }
        if (path.contains("stomach") || path.contains("rumen")) {
            tags.add(tag("stomach"));
            tags.add(tag("digestion"));
        }
        if (path.contains("intestine") || path.contains("caeca")) {
            tags.add(tag("intestine"));
            tags.add(tag("digestion"));
        }
        if (path.contains("appendix")) {
            tags.add(tag("appendix"));
        }
        if (path.contains("muscle")) {
            tags.add(tag("muscle"));
        }
        if (path.contains("rib") || path.contains("plating") || path.contains("shell")) {
            tags.add(tag("rib"));
        }
        if (path.contains("spine") || path.contains("cable")) {
            tags.add(tag("spine"));
        }

        for (ResourceLocation scoreId : organData.organScores.keySet()) {
            String scorePath = scoreId.getPath();
            if (scorePath.contains("health")) {
                tags.add(tag("heart"));
            } else if (scorePath.contains("breath") || scorePath.contains("water_breath")) {
                tags.add(tag("respiratory"));
            } else if (scorePath.contains("digestion") || scorePath.contains("nutrition")) {
                tags.add(tag("digestion"));
            } else if (scorePath.contains("strength") || scorePath.contains("speed")) {
                tags.add(tag("muscle"));
            } else if (scorePath.contains("defense") || scorePath.contains("impact") || scorePath.contains("knockback")) {
                tags.add(tag("rib"));
            } else if (scorePath.contains("nerves")) {
                tags.add(tag("spine"));
            } else if (scorePath.contains("filtration")) {
                tags.add(tag("kidney"));
            } else if (scorePath.contains("detoxification")) {
                tags.add(tag("liver"));
            } else if (scorePath.contains("metabolism")) {
                tags.add(tag("spleen"));
            }
        }

        return tags;
    }

    private static ResourceLocation tag(String path) {
        return new ResourceLocation(CCDataIds.RETAINED_NAMESPACE, path);
    }

    private static boolean isArtificialItemId(ResourceLocation itemId) {
        String path = itemId.getPath();
        return path.startsWith("golem_")
            || path.startsWith("piston_")
            || path.startsWith("compressor_")
            || path.startsWith("filter_")
            || path.endsWith("_frame");
    }

    static final class Entry {

        private final ResourceLocation retainedItemId;
        private final OrganData organData;

        private Entry(ResourceLocation retainedItemId, OrganData organData) {
            this.retainedItemId = retainedItemId;
            this.organData = organData;
        }

        ResourceLocation getRetainedItemId() {
            return retainedItemId;
        }

        OrganData getOrganData() {
            return organData;
        }
    }
}

final class OrganJsonFormat {
    public String itemID;
    public boolean pseudoOrgan;
    public boolean artificial;
    @SerializedName("parasite_host")
    public Boolean parasiteHost;
    @SerializedName("parasite_capacity")
    public Integer parasiteCapacity;
    public JsonArray organScores;
    public JsonObject powers;
    @SerializedName("organ_tags")
    public java.util.List<String> organTags;
    @SerializedName("projectile_payloads")
    public java.util.List<String> projectilePayloads;
    @SerializedName("preservation_profile")
    public String preservationProfile;
    @SerializedName("decay_target")
    public String decayTarget;
    @SerializedName("decay_target_meta")
    public int decayTargetMeta;
    @SerializedName("decay_ticks")
    public Long decayTicks;
}
