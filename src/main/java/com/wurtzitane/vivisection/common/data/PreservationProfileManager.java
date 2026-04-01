package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import com.wurtzitane.vivisection.common.preservation.PreservationProfile;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PreservationProfileManager {

    private static final Map<ResourceLocation, PreservationProfile> PROFILES =
        new LinkedHashMap<ResourceLocation, PreservationProfile>();
    private static final Map<ResourceLocation, PreservationProfile> SCRIPTED_PROFILES =
        new LinkedHashMap<ResourceLocation, PreservationProfile>();

    private PreservationProfileManager() {
    }

    public static void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        PROFILES.clear();
        for (String resourcePath : manifest.preservationProfiles) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            PreservationProfileJsonFormat json =
                CCClasspathResources.readJson(resourcePath, PreservationProfileJsonFormat.class);
            register(sourceId, json, resolver, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            PreservationProfileJsonFormat json =
                CCClasspathResources.readJson(resourceFile.getFile(), PreservationProfileJsonFormat.class);
            register(sourceId, json, resolver, resourceFile.getDisplayPath());
        }
        PROFILES.putAll(SCRIPTED_PROFILES);
        Vivisection.LOGGER.info(
            "Loaded {} preservation profiles ({} external overlays).",
            Integer.valueOf(PROFILES.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static PreservationProfile get(ResourceLocation id) {
        return PROFILES.get(id);
    }

    public static Map<ResourceLocation, PreservationProfile> getAll() {
        return Collections.unmodifiableMap(PROFILES);
    }

    public static void registerScripted(PreservationProfile profile) {
        SCRIPTED_PROFILES.put(profile.getId(), profile);
        PROFILES.put(profile.getId(), profile);
    }

    public static void clearScripted() {
        SCRIPTED_PROFILES.clear();
    }

    public static PreservationProfile resolveFor(ItemStack stack, OrganData organData) {
        if (organData == null) {
            return null;
        }
        if (organData.preservationProfileId != null) {
            PreservationProfile profile = get(organData.preservationProfileId);
            if (profile != null) {
                return overrideProfile(profile, organData);
            }
        }
        PreservationProfile inferred = inferDefaultProfile(stack, organData);
        return inferred == null ? null : overrideProfile(inferred, organData);
    }

    private static PreservationProfile overrideProfile(PreservationProfile base, OrganData organData) {
        if (organData.decayTicks < 0L && organData.decayTargetItemId == null) {
            return base;
        }
        return new PreservationProfile(
            base.getId(),
            organData.decayTicks >= 0L ? organData.decayTicks : base.getDecayTicks(),
            organData.decayTargetItemId != null ? organData.decayTargetItemId : base.getDecayTargetItemId(),
            organData.decayTargetItemId != null ? organData.decayTargetMeta : base.getDecayTargetMeta(),
            base.isStable(),
            base.isPreserveCompatibilityTag(),
            base.isPreserveOwnerData()
        );
    }

    private static PreservationProfile inferDefaultProfile(ItemStack stack, OrganData organData) {
        if (stack.isEmpty() || organData.pseudoOrgan) {
            return get(new ResourceLocation("chestcavity", "stable"));
        }
        ResourceLocation itemId = stack.getItem().getRegistryName();
        if (itemId == null) {
            return get(new ResourceLocation("chestcavity", "stable"));
        }
        String path = itemId.getPath();
        if (path.startsWith("rotten_") || path.startsWith("withered_")) {
            return get(new ResourceLocation("chestcavity", "stable"));
        }

        ResourceLocation decayTargetId = new ResourceLocation(itemId.getNamespace(), "rotten_" + path);
        Item decayTarget = Item.REGISTRY.getObject(decayTargetId);
        if (decayTarget == null || decayTarget == net.minecraft.init.Items.AIR) {
            return get(new ResourceLocation("chestcavity", "stable"));
        }
        return new PreservationProfile(
            new ResourceLocation("chestcavity", "organic_decay"),
            CCConfig.INSTANCE.DEFAULT_DECAY_TICKS,
            decayTargetId,
            0,
            false,
            true,
            true
        );
    }

    private static void register(
        ResourceLocation sourceId,
        PreservationProfileJsonFormat json,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (json == null) {
            throw new JsonSyntaxException("Missing preservation profile in " + displayPath);
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "preservation_profiles/") : CCDataIds.parse(json.id);
        ResourceLocation decayTargetId = null;
        int decayTargetMeta = 0;
        if (json.decayTarget != null && !json.decayTarget.isEmpty()) {
            CCCompatibilityResolver.ItemReference resolved = resolver.resolveItem(CCDataIds.parse(json.decayTarget));
            if (resolved != null) {
                decayTargetId = resolved.getRegistryName();
                decayTargetMeta = resolved.getMeta();
            } else {
                Vivisection.LOGGER.warn("Skipping unsupported decay target {} in {}", json.decayTarget, displayPath);
            }
        }

        PROFILES.put(
            id,
            new PreservationProfile(
                id,
                Math.max(0L, json.decayTicks),
                decayTargetId,
                decayTargetMeta,
                json.stable,
                json.preserveCompatibilityTag,
                json.preserveOwnerData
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

final class PreservationProfileJsonFormat {
    public String id;
    public long decayTicks = 24000L;
    public String decayTarget;
    public boolean stable;
    public boolean preserveCompatibilityTag = true;
    public boolean preserveOwnerData = true;
}
