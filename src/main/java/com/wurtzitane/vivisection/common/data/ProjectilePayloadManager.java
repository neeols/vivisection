package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ProjectilePayloadManager {

    private static final Map<ResourceLocation, ProjectilePayloadDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, ProjectilePayloadDefinition>();
    private static final Map<ResourceLocation, ProjectilePayloadDefinition> SCRIPTED_DEFINITIONS =
        new LinkedHashMap<ResourceLocation, ProjectilePayloadDefinition>();

    private ProjectilePayloadManager() {
    }

    public static void load(CCDataManifest manifest, List<ResourceFile> externalResources) throws IOException {
        DEFINITIONS.clear();
        for (String resourcePath : manifest.projectilePayloads) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            ProjectilePayloadJsonFormat json = CCClasspathResources.readJson(resourcePath, ProjectilePayloadJsonFormat.class);
            register(sourceId, json, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            ProjectilePayloadJsonFormat json =
                CCClasspathResources.readJson(resourceFile.getFile(), ProjectilePayloadJsonFormat.class);
            register(sourceId, json, resourceFile.getDisplayPath());
        }
        DEFINITIONS.putAll(SCRIPTED_DEFINITIONS);
        Vivisection.LOGGER.info(
            "Loaded {} projectile payload definitions ({} external).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static ProjectilePayloadDefinition get(ResourceLocation id) {
        return DEFINITIONS.get(id);
    }

    public static Map<ResourceLocation, ProjectilePayloadDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    public static void registerScripted(ProjectilePayloadDefinition definition) {
        SCRIPTED_DEFINITIONS.put(definition.getId(), definition);
        DEFINITIONS.put(definition.getId(), definition);
    }

    public static void clearScripted() {
        SCRIPTED_DEFINITIONS.clear();
    }

    private static void register(ResourceLocation sourceId, ProjectilePayloadJsonFormat json, String displayPath) {
        if (json == null || json.type == null) {
            throw new JsonSyntaxException("Projectile payload " + displayPath + " must define type");
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "projectile_payloads/") : CCDataIds.parse(json.id);
        if (!"status_effect".equals(json.type)) {
            throw new JsonSyntaxException("Unsupported projectile payload type " + json.type + " in " + displayPath);
        }
        if (json.potion == null) {
            throw new JsonSyntaxException("Projectile payload " + displayPath + " must define potion");
        }

        Potion potion = CCPotionUtil.resolvePotion(CCDataIds.parse(json.potion), displayPath);
        if (potion == null) {
            return;
        }
        if (potion.isInstant() && !json.allowInstant) {
            Vivisection.LOGGER.warn(
                "Skipping instant projectile payload {} in {} because allowInstant=false",
                sourceId,
                displayPath
            );
            return;
        }

        DEFINITIONS.put(
            id,
            new ProjectilePayloadDefinition(
                id,
                ProjectilePayloadDefinition.Kind.STATUS_EFFECT,
                potion,
                Math.max(1, json.duration),
                Math.max(0, json.amplifier),
                json.chance,
                json.allowInstant,
                json.ambient,
                json.showParticles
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

final class ProjectilePayloadJsonFormat {
    public String id;
    public String type;
    public String potion;
    public int duration = 100;
    public int amplifier;
    public float chance = 1.0F;
    public boolean allowInstant;
    public boolean ambient;
    public boolean showParticles = true;
}
