package com.wurtzitane.vivisection.common.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.wurtzitane.vivisection.common.data.CCClasspathResources;
import com.wurtzitane.vivisection.common.data.CCCompatibilityResolver;
import com.wurtzitane.vivisection.common.data.CCDataIds;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CCRecipeIngredient {

    private static final Map<ResourceLocation, List<ItemStack>> INTERNAL_TAG_CACHE =
        new LinkedHashMap<ResourceLocation, List<ItemStack>>();
    private static final Map<ResourceLocation, List<ItemStack>> EXTERNAL_TAG_CACHE =
        new LinkedHashMap<ResourceLocation, List<ItemStack>>();

    private final CCCompatibilityResolver.ItemReference itemReference;
    private final ResourceLocation internalTagId;
    private final ResourceLocation externalTagId;

    private CCRecipeIngredient(
        CCCompatibilityResolver.ItemReference itemReference,
        ResourceLocation internalTagId,
        ResourceLocation externalTagId
    ) {
        this.itemReference = itemReference;
        this.internalTagId = internalTagId;
        this.externalTagId = externalTagId;
    }

    public static CCRecipeIngredient read(ResourceLocation sourceId, JsonObject ingredientJson) {
        CCStaticData.load();
        if (ingredientJson.has("item")) {
            ResourceLocation retainedId = CCDataIds.parse(ingredientJson.get("item").getAsString());
            CCCompatibilityResolver.ItemReference itemReference =
                CCStaticData.getCompatibilityResolver().resolveItem(retainedId);
            if (itemReference == null) {
                throw new JsonSyntaxException("Unsupported item ingredient " + retainedId + " in " + sourceId);
            }
            return new CCRecipeIngredient(itemReference, null, null);
        }
        if (ingredientJson.has("tag")) {
            ResourceLocation tagId = CCDataIds.parse(ingredientJson.get("tag").getAsString());
            if (CCDataIds.RETAINED_NAMESPACE.equals(tagId.getNamespace())) {
                return new CCRecipeIngredient(null, tagId, null);
            }
            if (!CCStaticData.getCompatibilityResolver().supportsExternalTag(tagId)) {
                throw new JsonSyntaxException("Unsupported external tag " + tagId + " in " + sourceId);
            }
            return new CCRecipeIngredient(null, null, tagId);
        }
        throw new JsonSyntaxException("Ingredient in " + sourceId + " must define either item or tag");
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (itemReference != null) {
            return itemReference.matches(stack);
        }
        if (internalTagId != null) {
            CCStaticData.load();
            return CCStaticData.getItemTagManager().matches(internalTagId, stack);
        }
        if (externalTagId != null) {
            CCStaticData.load();
            return CCStaticData.getCompatibilityResolver().matchesExternalTag(externalTagId, stack);
        }
        return false;
    }

    public Ingredient toVanillaIngredient() {
        List<ItemStack> stacks = getMatchingStacks();
        if (stacks.isEmpty()) {
            return Ingredient.EMPTY;
        }
        return Ingredient.fromStacks(stacks.toArray(new ItemStack[0]));
    }

    public List<ItemStack> getMatchingStacks() {
        if (itemReference != null) {
            return Collections.singletonList(itemReference.createStack(1));
        }
        if (internalTagId != null) {
            return copyStacks(expandInternalTag(internalTagId, new LinkedHashSet<ResourceLocation>()));
        }
        if (externalTagId != null) {
            return copyStacks(expandExternalTag(externalTagId));
        }
        return Collections.emptyList();
    }

    private static List<ItemStack> expandInternalTag(ResourceLocation tagId, Set<ResourceLocation> visiting) {
        List<ItemStack> cached = INTERNAL_TAG_CACHE.get(tagId);
        if (cached != null) {
            return cached;
        }
        if (!visiting.add(tagId)) {
            return Collections.emptyList();
        }
        try {
            ItemTagJsonFormat json = CCClasspathResources.readJson(tagPath(tagId), ItemTagJsonFormat.class);
            List<ItemStack> expanded = new ArrayList<ItemStack>();
            for (String value : json.values) {
                if (value.startsWith("#")) {
                    ResourceLocation childTag = CCDataIds.parse(value.substring(1));
                    if (CCDataIds.RETAINED_NAMESPACE.equals(childTag.getNamespace())) {
                        expanded.addAll(expandInternalTag(childTag, visiting));
                    } else {
                        expanded.addAll(expandExternalTag(childTag));
                    }
                    continue;
                }
                CCCompatibilityResolver.ItemReference itemReference =
                    CCStaticData.getCompatibilityResolver().resolveItem(CCDataIds.parse(value));
                if (itemReference != null) {
                    expanded.add(itemReference.createStack(1));
                }
            }
            List<ItemStack> unique = dedupe(expanded);
            INTERNAL_TAG_CACHE.put(tagId, unique);
            return unique;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to expand retained item tag " + tagId, exception);
        } finally {
            visiting.remove(tagId);
        }
    }

    private static List<ItemStack> expandExternalTag(ResourceLocation tagId) {
        List<ItemStack> cached = EXTERNAL_TAG_CACHE.get(tagId);
        if (cached != null) {
            return cached;
        }
        CCStaticData.load();
        List<ItemStack> expanded = new ArrayList<ItemStack>();
        List<String> oreNames = CCStaticData.getCompatibilityResolver().getOreDictionaryAliases().get(tagId.toString());
        if (oreNames != null) {
            for (String oreName : oreNames) {
                if (!OreDictionary.doesOreNameExist(oreName)) {
                    continue;
                }
                for (ItemStack oreStack : OreDictionary.getOres(oreName)) {
                    if (!oreStack.isEmpty()) {
                        expanded.add(oreStack.copy());
                    }
                }
            }
        }
        List<ItemStack> unique = dedupe(expanded);
        EXTERNAL_TAG_CACHE.put(tagId, unique);
        return unique;
    }

    private static String tagPath(ResourceLocation tagId) {
        return "data/" + CCDataIds.RETAINED_NAMESPACE + "/tags/items/" + tagId.getPath() + ".json";
    }

    private static List<ItemStack> dedupe(List<ItemStack> stacks) {
        LinkedHashMap<String, ItemStack> unique = new LinkedHashMap<String, ItemStack>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            String key = stack.getItem().getRegistryName() + "#" + stack.getMetadata();
            if (!unique.containsKey(key)) {
                unique.put(key, stack.copy());
            }
        }
        return new ArrayList<ItemStack>(unique.values());
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(stack.copy());
        }
        return copies;
    }

    private static final class ItemTagJsonFormat {
        public boolean replace;
        public List<String> values = new ArrayList<String>();
    }
}
