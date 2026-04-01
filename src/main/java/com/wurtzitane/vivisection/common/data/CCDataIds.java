package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Tags;
import net.minecraft.util.ResourceLocation;

public final class CCDataIds {

    public static final String RETAINED_NAMESPACE = "chestcavity";
    private static final String MANIFEST_ROOT = "data/" + RETAINED_NAMESPACE + "/";
    private static final String ITEM_TAG_ROOT = MANIFEST_ROOT + "tags/items/";

    private CCDataIds() {
    }

    public static ResourceLocation parse(String value) {
        return new ResourceLocation(value);
    }

    public static ResourceLocation normalizeRuntimeNamespace(ResourceLocation id) {
        if (RETAINED_NAMESPACE.equals(id.getNamespace())) {
            return new ResourceLocation(Tags.MOD_ID, id.getPath());
        }
        return id;
    }

    public static ResourceLocation resourceIdFromManifestPath(String manifestPath) {
        if (!manifestPath.startsWith(MANIFEST_ROOT)) {
            throw new IllegalArgumentException("Unsupported manifest resource path: " + manifestPath);
        }
        return new ResourceLocation(RETAINED_NAMESPACE, manifestPath.substring(MANIFEST_ROOT.length()));
    }

    public static ResourceLocation itemTagIdFromManifestPath(String manifestPath) {
        if (!manifestPath.startsWith(ITEM_TAG_ROOT) || !manifestPath.endsWith(".json")) {
            throw new IllegalArgumentException("Unsupported item tag manifest path: " + manifestPath);
        }
        String relativePath = manifestPath.substring(ITEM_TAG_ROOT.length(), manifestPath.length() - ".json".length());
        return new ResourceLocation(RETAINED_NAMESPACE, relativePath);
    }
}
