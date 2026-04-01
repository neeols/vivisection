package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OrganManager {

    private static final OrganSerializer SERIALIZER = new OrganSerializer();
    private static final Map<String, OrganData> GENERATED_ORGAN_DATA = new LinkedHashMap<String, OrganData>();

    private OrganManager() {
    }

    public static void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        GENERATED_ORGAN_DATA.clear();
        for (String resourcePath : manifest.organs) {
            loadEntry(
                CCDataIds.resourceIdFromManifestPath(resourcePath),
                CCClasspathResources.readJson(resourcePath, OrganJsonFormat.class),
                resolver,
                resourcePath
            );
        }
        for (ResourceFile resourceFile : externalResources) {
            loadEntry(
                resourceFile.getResourceId(),
                CCClasspathResources.readJson(resourceFile.getFile(), OrganJsonFormat.class),
                resolver,
                resourceFile.getDisplayPath()
            );
        }
        Vivisection.LOGGER.info(
            "Loaded {} retained organs ({} external overlays).",
            Integer.valueOf(GENERATED_ORGAN_DATA.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static Map<String, OrganData> getAll() {
        return Collections.unmodifiableMap(GENERATED_ORGAN_DATA);
    }

    public static boolean hasEntry(ItemStack stack) {
        return getEntry(stack) != null;
    }

    public static boolean hasEntry(Item item) {
        return hasEntry(new ItemStack(item));
    }

    public static OrganData getEntry(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return GENERATED_ORGAN_DATA.get(keyForStack(stack));
    }

    public static OrganData getEntry(Item item) {
        return getEntry(new ItemStack(item));
    }

    public static boolean isTrueOrgan(ItemStack stack) {
        OrganData organData = getEntry(stack);
        return organData != null && !organData.pseudoOrgan;
    }

    public static boolean isTrueOrgan(Item item) {
        return isTrueOrgan(new ItemStack(item));
    }

    private static String keyForStack(ItemStack stack) {
        ResourceLocation registryName = stack.getItem().getRegistryName();
        String itemId = registryName == null ? "unknown" : registryName.toString();
        return itemId + "#" + stack.getMetadata();
    }

    private static void loadEntry(
        ResourceLocation sourceId,
        OrganJsonFormat organJson,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        try {
            OrganSerializer.Entry entry = SERIALIZER.read(sourceId, organJson);
            CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(entry.getRetainedItemId());
            if (itemReference == null) {
                Vivisection.LOGGER.warn("Skipping unsupported organ item {} from {}", entry.getRetainedItemId(), sourceId);
                return;
            }
            GENERATED_ORGAN_DATA.put(itemReference.asKey(), entry.getOrganData());
        } catch (RuntimeException exception) {
            Vivisection.LOGGER.error("Failed to load retained organ {}", displayPath, exception);
        }
    }
}
