package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class ChestCavityTypeSerializer {

    private final CCCompatibilityResolver resolver;
    private final CCIngredientSerializer ingredientSerializer;

    ChestCavityTypeSerializer(CCCompatibilityResolver resolver, CCItemTagManager itemTagManager) {
        this.resolver = resolver;
        this.ingredientSerializer = new CCIngredientSerializer(resolver, itemTagManager);
    }

    <T extends AbstractChestCavityType> T read(ResourceLocation sourceId, ChestCavityTypeJsonFormat json, T type) {
        if (json.defaultChestCavity == null) {
            throw new JsonSyntaxException("Chest cavity type " + sourceId + " must define defaultChestCavity");
        }
        type.setId(sourceId);
        type.setForbiddenSlots(readForbiddenSlots(sourceId, json.forbiddenSlots));
        type.setDefaultChestCavity(readDefaultChestCavity(sourceId, json.defaultChestCavity));
        type.setBaseOrganScores(CCOrganScoreSerializer.readScores(sourceId, json.baseOrganScores));
        type.setExceptionalOrganEntries(readExceptionalOrgans(sourceId, json.exceptionalOrgans));
        type.setBossChestCavity(json.bossChestCavity);
        type.setPlayerChestCavity(json.playerChestCavity);
        type.setDropRateMultiplier(json.dropRateMultiplier);
        type.refreshDefaultOrganScores();
        return type;
    }

    private ChestCavityInventory readDefaultChestCavity(ResourceLocation sourceId, JsonArray defaultChestCavityJson) {
        ChestCavityInventory inventory = new ChestCavityInventory();
        int index = 0;
        for (JsonElement element : defaultChestCavityJson) {
            index++;
            try {
                JsonObject entry = element.getAsJsonObject();
                if (!entry.has("item") || !entry.has("position")) {
                    throw new JsonSyntaxException("Default chest cavity entry " + index + " in " + sourceId + " is malformed");
                }
                ResourceLocation retainedItemId = CCDataIds.parse(entry.get("item").getAsString());
                CCCompatibilityResolver.ItemReference itemReference = resolver.resolveItem(retainedItemId);
                if (itemReference == null) {
                    throw new JsonSyntaxException("Unsupported default chest cavity item " + retainedItemId + " in " + sourceId);
                }
                int position = entry.get("position").getAsInt();
                if (position < 0 || position >= inventory.size()) {
                    throw new JsonSyntaxException("Out of bounds default chest cavity slot " + position + " in " + sourceId);
                }
                ItemStack stack = entry.has("count")
                    ? itemReference.createStack(entry.get("count").getAsInt())
                    : itemReference.createDefaultStack();
                inventory.setStack(position, stack);
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.warn(
                    "Skipping default chest cavity entry {} in {}",
                    Integer.valueOf(index),
                    sourceId,
                    exception
                );
            }
        }
        return inventory;
    }

    private List<Integer> readForbiddenSlots(ResourceLocation sourceId, JsonArray forbiddenSlotsJson) {
        List<Integer> forbiddenSlots = new ArrayList<Integer>();
        if (forbiddenSlotsJson == null) {
            return forbiddenSlots;
        }
        for (JsonElement element : forbiddenSlotsJson) {
            try {
                forbiddenSlots.add(Integer.valueOf(element.getAsInt()));
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.warn("Skipping malformed forbidden slot in {}", sourceId, exception);
            }
        }
        return forbiddenSlots;
    }

    private List<AbstractChestCavityType.ExceptionalOrganEntry> readExceptionalOrgans(
        ResourceLocation sourceId,
        JsonArray exceptionalOrgansJson
    ) {
        List<AbstractChestCavityType.ExceptionalOrganEntry> entries =
            new ArrayList<AbstractChestCavityType.ExceptionalOrganEntry>();
        if (exceptionalOrgansJson == null) {
            return entries;
        }
        int index = 0;
        for (JsonElement element : exceptionalOrgansJson) {
            index++;
            try {
                JsonObject entry = element.getAsJsonObject();
                if (!entry.has("ingredient") || !entry.has("value")) {
                    throw new JsonSyntaxException("Malformed exceptional organ entry in " + sourceId);
                }
                CCDataIngredient ingredient = ingredientSerializer.read(sourceId, entry.getAsJsonObject("ingredient"));
                Map<ResourceLocation, Float> organScores =
                    CCOrganScoreSerializer.readScores(sourceId, entry.getAsJsonArray("value"));
                entries.add(new AbstractChestCavityType.ExceptionalOrganEntry(ingredient, organScores));
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.warn(
                    "Skipping exceptional organ entry {} in {}",
                    Integer.valueOf(index),
                    sourceId,
                    exception
                );
            }
        }
        return entries;
    }
}

final class ChestCavityTypeJsonFormat {
    public JsonArray defaultChestCavity;
    public JsonArray baseOrganScores;
    public JsonArray exceptionalOrgans;
    public JsonArray forbiddenSlots;
    public boolean bossChestCavity;
    public boolean playerChestCavity;
    public float dropRateMultiplier = 1.0F;
}
