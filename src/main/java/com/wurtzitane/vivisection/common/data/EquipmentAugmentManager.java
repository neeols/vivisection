package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EquipmentAugmentManager {

    private static final Map<ResourceLocation, EquipmentAugmentDefinition> DEFINITIONS =
        new LinkedHashMap<ResourceLocation, EquipmentAugmentDefinition>();
    private static final Map<String, EquipmentAugmentDefinition> BY_ITEM_KEY =
        new LinkedHashMap<String, EquipmentAugmentDefinition>();

    private EquipmentAugmentManager() {
    }

    public static void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        DEFINITIONS.clear();
        BY_ITEM_KEY.clear();
        for (String resourcePath : manifest.equipmentAugments) {
            ResourceLocation sourceId = CCDataIds.resourceIdFromManifestPath(resourcePath);
            EquipmentAugmentJsonFormat json = CCClasspathResources.readJson(resourcePath, EquipmentAugmentJsonFormat.class);
            register(sourceId, json, resolver, resourcePath);
        }
        for (ResourceFile resourceFile : externalResources) {
            ResourceLocation sourceId = resourceFile.getResourceId();
            EquipmentAugmentJsonFormat json = CCClasspathResources.readJson(resourceFile.getFile(), EquipmentAugmentJsonFormat.class);
            register(sourceId, json, resolver, resourceFile.getDisplayPath());
        }
        Vivisection.LOGGER.info(
            "Loaded {} equipment augment definitions ({} external).",
            Integer.valueOf(DEFINITIONS.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public static Map<ResourceLocation, EquipmentAugmentDefinition> getAll() {
        return Collections.unmodifiableMap(DEFINITIONS);
    }

    @Nullable
    public static EquipmentAugmentDefinition resolve(ItemStack stack, EntityEquipmentSlot slot) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return null;
        }
        EquipmentAugmentDefinition definition = BY_ITEM_KEY.get(stack.getItem().getRegistryName().toString() + "#" + stack.getMetadata());
        if (definition == null) {
            definition = BY_ITEM_KEY.get(stack.getItem().getRegistryName().toString() + "#0");
        }
        return definition != null && definition.getEquipmentSlot() == slot ? definition : null;
    }

    private static void register(
        ResourceLocation sourceId,
        EquipmentAugmentJsonFormat json,
        CCCompatibilityResolver resolver,
        String displayPath
    ) {
        if (json == null || json.itemID == null) {
            throw new JsonSyntaxException("Missing equipment augment item in " + displayPath);
        }
        ResourceLocation id = json.id == null ? deriveId(sourceId, "equipment_augments/") : CCDataIds.parse(json.id);
        CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(CCDataIds.parse(json.itemID));
        if (itemReference == null) {
            throw new JsonSyntaxException("Unsupported equipment augment item " + json.itemID + " in " + displayPath);
        }
        int normalizedExtraActiveSlots = ChestCavityInventory.normalizeExtraActiveSlots(Math.max(0, json.extraActiveSlots));
        if (normalizedExtraActiveSlots != Math.max(0, json.extraActiveSlots)) {
            Vivisection.LOGGER.warn(
                "Normalized equipment augment extra_active_slots from {} to {} for {}. Chest cavity UI only supports whole rows.",
                Integer.valueOf(json.extraActiveSlots),
                Integer.valueOf(normalizedExtraActiveSlots),
                displayPath
            );
        }
        EquipmentAugmentDefinition definition = new EquipmentAugmentDefinition(
            id,
            itemReference.getRegistryName(),
            itemReference.getMeta(),
            EntityEquipmentSlot.valueOf(json.equipmentSlot.trim().toUpperCase(Locale.ROOT)),
            normalizedExtraActiveSlots,
            json.obstructsOpening,
            CCOrganScoreSerializer.readScores(id, json.supportFloors)
        );
        DEFINITIONS.put(id, definition);
        BY_ITEM_KEY.put(itemReference.asKey(), definition);
    }

    private static ResourceLocation deriveId(ResourceLocation sourceId, String prefix) {
        String path = sourceId.getPath();
        if (path.startsWith(prefix) && path.endsWith(".json")) {
            return new ResourceLocation(sourceId.getNamespace(), path.substring(prefix.length(), path.length() - 5));
        }
        return sourceId;
    }
}

final class EquipmentAugmentJsonFormat {
    public String id;
    public String itemID;
    @SerializedName("equipment_slot")
    public String equipmentSlot = "CHEST";
    @SerializedName("extra_active_slots")
    public int extraActiveSlots;
    @SerializedName("obstructs_opening")
    public boolean obstructsOpening = true;
    @SerializedName("support_floors")
    public JsonArray supportFloors = new JsonArray();
}
