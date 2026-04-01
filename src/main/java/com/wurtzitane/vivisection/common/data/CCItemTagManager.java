package com.wurtzitane.vivisection.common.data;

import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCExternalDataPacks.ResourceFile;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CCItemTagManager {

    private final Map<ResourceLocation, List<CCDataIngredient>> itemTags = new LinkedHashMap<ResourceLocation, List<CCDataIngredient>>();
    private final Map<ResourceLocation, Set<ResourceLocation>> scriptedExactItems = new LinkedHashMap<ResourceLocation, Set<ResourceLocation>>();
    private CCCompatibilityResolver resolver;

    public void load(
        CCDataManifest manifest,
        CCCompatibilityResolver resolver,
        List<ResourceFile> externalResources
    ) throws IOException {
        itemTags.clear();
        this.resolver = resolver;
        for (String resourcePath : manifest.itemTags) {
            ResourceLocation tagId = CCDataIds.itemTagIdFromManifestPath(resourcePath);
            itemTags.put(tagId, Collections.<CCDataIngredient>emptyList());
        }
        for (ResourceFile resourceFile : externalResources) {
            itemTags.put(resourceFile.getItemTagId(), Collections.<CCDataIngredient>emptyList());
        }
        CCIngredientSerializer ingredientSerializer = new CCIngredientSerializer(resolver, this);
        for (String resourcePath : manifest.itemTags) {
            loadTagResource(
                CCDataIds.itemTagIdFromManifestPath(resourcePath),
                CCClasspathResources.readJson(resourcePath, ItemTagJsonFormat.class),
                resourcePath,
                ingredientSerializer
            );
        }
        for (ResourceFile resourceFile : externalResources) {
            loadTagResource(
                resourceFile.getItemTagId(),
                CCClasspathResources.readJson(resourceFile.getFile(), ItemTagJsonFormat.class),
                resourceFile.getDisplayPath(),
                ingredientSerializer
            );
        }
        Vivisection.LOGGER.info(
            "Loaded {} retained item tags ({} external overlays).",
            Integer.valueOf(itemTags.size()),
            Integer.valueOf(externalResources.size())
        );
    }

    public boolean hasTag(ResourceLocation tagId) {
        return itemTags.containsKey(tagId);
    }

    public Map<ResourceLocation, List<CCDataIngredient>> getAll() {
        return Collections.unmodifiableMap(itemTags);
    }

    public boolean matches(ResourceLocation tagId, ItemStack stack) {
        return matches(tagId, stack, new HashSet<ResourceLocation>());
    }

    boolean matches(ResourceLocation tagId, ItemStack stack, Set<ResourceLocation> visiting) {
        if (!visiting.add(tagId)) {
            return false;
        }
        try {
            if (matchesScriptedItem(tagId, stack)) {
                return true;
            }
            List<CCDataIngredient> ingredients = itemTags.get(tagId);
            if (ingredients == null) {
                return false;
            }
            for (CCDataIngredient ingredient : ingredients) {
                if (ingredient.matches(stack, this, resolver, visiting)) {
                    return true;
                }
            }
            return false;
        } finally {
            visiting.remove(tagId);
        }
    }

    public void registerScriptedExactItem(ResourceLocation tagId, ResourceLocation itemId) {
        if (tagId == null || itemId == null) {
            return;
        }
        Set<ResourceLocation> items = scriptedExactItems.get(tagId);
        if (items == null) {
            items = new HashSet<ResourceLocation>();
            scriptedExactItems.put(tagId, items);
        }
        items.add(itemId);
    }

    public void clearScriptedExactItems(ResourceLocation tagId) {
        if (tagId == null) {
            scriptedExactItems.clear();
        } else {
            scriptedExactItems.remove(tagId);
        }
    }

    private boolean matchesScriptedItem(ResourceLocation tagId, ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }
        Set<ResourceLocation> items = scriptedExactItems.get(tagId);
        return items != null && items.contains(stack.getItem().getRegistryName());
    }

    private CCDataIngredient readTagValue(
        ResourceLocation sourceTagId,
        String value,
        CCIngredientSerializer ingredientSerializer
    ) {
        if (value.startsWith("#")) {
            JsonObjectBuilder builder = new JsonObjectBuilder("tag", value.substring(1));
            return ingredientSerializer.read(sourceTagId, builder.build());
        }
        JsonObjectBuilder builder = new JsonObjectBuilder("item", value);
        return ingredientSerializer.read(sourceTagId, builder.build());
    }

    private void loadTagResource(
        ResourceLocation tagId,
        ItemTagJsonFormat json,
        String displayPath,
        CCIngredientSerializer ingredientSerializer
    ) {
        try {
            List<CCDataIngredient> ingredients = json.replace
                ? new ArrayList<CCDataIngredient>()
                : new ArrayList<CCDataIngredient>(itemTags.getOrDefault(tagId, Collections.<CCDataIngredient>emptyList()));
            if (json.values != null) {
                for (String value : json.values) {
                    try {
                        ingredients.add(readTagValue(tagId, value, ingredientSerializer));
                    } catch (RuntimeException exception) {
                        Vivisection.LOGGER.warn("Skipping retained tag value {} from {}", value, tagId, exception);
                    }
                }
            }
            itemTags.put(tagId, ingredients);
        } catch (RuntimeException exception) {
            Vivisection.LOGGER.error("Failed to load retained item tag {}", displayPath, exception);
        }
    }

    private static final class ItemTagJsonFormat {
        public boolean replace;
        public List<String> values = new ArrayList<String>();
    }

    private static final class JsonObjectBuilder {

        private final HashMap<String, String> values = new HashMap<String, String>();

        private JsonObjectBuilder(String key, String value) {
            values.put(key, value);
        }

        private com.google.gson.JsonObject build() {
            com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
            for (Map.Entry<String, String> entry : values.entrySet()) {
                jsonObject.addProperty(entry.getKey(), entry.getValue());
            }
            return jsonObject;
        }
    }
}
