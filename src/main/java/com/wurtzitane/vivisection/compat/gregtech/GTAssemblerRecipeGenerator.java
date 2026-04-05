package com.wurtzitane.vivisection.compat.gregtech;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCClasspathResources;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.recipe.CCRecipeIngredient;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fml.common.Loader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GTAssemblerRecipeGenerator {

    private static final String RECIPE_MANIFEST_PATH = "data/chestcavity/recipe_manifest.json";

    private static boolean registered;

    private GTAssemblerRecipeGenerator() {
    }

    public static synchronized void registerRecipes() {
        if (registered || !Loader.isModLoaded("gregtech") || !CCConfig.INSTANCE.ENABLE_GREGTECH_COMPAT) {
            return;
        }
        registered = true;

        CCStaticData.load();
        RecipeManifest manifest = readManifest();
        JsonContext context = new JsonContext(Tags.MOD_ID);

        int mirrored = 0;
        List<String> skipped = new ArrayList<String>();
        for (String recipePath : manifest.crafting) {
            if (!shouldRegisterCraftingRecipe(recipePath)) {
                continue;
            }
            try {
                JsonObject json = CCClasspathResources.readJson(recipePath, JsonObject.class);
                AssemblerRecipe recipe = readAssemblerRecipe(recipePath, json, context);
                if (recipe == null) {
                    skipped.add(recipeIdFromPath(recipePath).toString());
                    continue;
                }
                registerRecipe(recipe);
                mirrored++;
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.error("Failed to mirror retained crafting recipe {} into GregTech assembler.", recipePath, exception);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to read retained crafting recipe " + recipePath, exception);
            }
        }

        Vivisection.LOGGER.info(
            "Registered {} GregTech assembler mirrors for retained crafting recipes ({} intentionally skipped).",
            Integer.valueOf(mirrored),
            Integer.valueOf(skipped.size())
        );
        if (!skipped.isEmpty()) {
            Vivisection.LOGGER.info("GregTech assembler mirror skipped non-assembler recipes: {}", skipped);
        }
    }

    private static AssemblerRecipe readAssemblerRecipe(String recipePath, JsonObject json, JsonContext context) {
        String type = JsonUtils.getString(json, "type");
        ResourceLocation recipeId = recipeIdFromPath(recipePath);
        if ("minecraft:crafting_shaped".equals(type)) {
            JsonArray patternJson = JsonUtils.getJsonArray(json, "pattern");
            JsonObject keyJson = JsonUtils.getJsonObject(json, "key");
            Map<String, ItemStack> groupedInputs = new LinkedHashMap<String, ItemStack>();
            for (int row = 0; row < patternJson.size(); row++) {
                String patternRow = patternJson.get(row).getAsString();
                for (int column = 0; column < patternRow.length(); column++) {
                    char key = patternRow.charAt(column);
                    if (key == ' ') {
                        continue;
                    }
                    String keyName = String.valueOf(key);
                    if (!keyJson.has(keyName)) {
                        throw new IllegalStateException("Shaped recipe " + recipeId + " is missing key '" + key + "'");
                    }
                    ItemStack ingredient = resolveConcreteIngredient(recipeId, keyJson.getAsJsonObject(keyName));
                    if (ingredient == null) {
                        return null;
                    }
                    addIngredient(groupedInputs, ingredient, 1);
                }
            }
            return new AssemblerRecipe(recipeId, groupedInputs.values(), CraftingHelper.getItemStack(JsonUtils.getJsonObject(json, "result"), context), true);
        }
        if ("minecraft:crafting_shapeless".equals(type)) {
            JsonArray ingredientsJson = JsonUtils.getJsonArray(json, "ingredients");
            Map<String, ItemStack> groupedInputs = new LinkedHashMap<String, ItemStack>();
            for (int index = 0; index < ingredientsJson.size(); index++) {
                ItemStack ingredient = resolveConcreteIngredient(recipeId, ingredientsJson.get(index).getAsJsonObject());
                if (ingredient == null) {
                    return null;
                }
                addIngredient(groupedInputs, ingredient, 1);
            }
            return new AssemblerRecipe(recipeId, groupedInputs.values(), CraftingHelper.getItemStack(JsonUtils.getJsonObject(json, "result"), context), false);
        }
        return null;
    }

    private static ItemStack resolveConcreteIngredient(ResourceLocation recipeId, JsonObject ingredientJson) {
        CCRecipeIngredient ingredient = CCRecipeIngredient.read(recipeId, ingredientJson);
        List<ItemStack> matches = ingredient.getMatchingStacks();
        if (matches.size() != 1) {
            Vivisection.LOGGER.warn(
                "Skipping GregTech assembler mirror for {} because ingredient {} expands to {} possible stacks.",
                recipeId,
                ingredientJson,
                Integer.valueOf(matches.size())
            );
            return null;
        }
        return matches.get(0).copy();
    }

    private static void addIngredient(Map<String, ItemStack> groupedInputs, ItemStack ingredient, int amount) {
        String key = ingredient.getItem().getRegistryName() + "#" + ingredient.getMetadata();
        ItemStack existing = groupedInputs.get(key);
        if (existing == null) {
            ItemStack copy = ingredient.copy();
            copy.setCount(amount);
            groupedInputs.put(key, copy);
        } else {
            existing.grow(amount);
        }
    }

    private static void registerRecipe(AssemblerRecipe recipe) {
        SimpleRecipeBuilder builder = RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder();
        for (ItemStack ingredient : recipe.inputs) {
            builder.inputs(ingredient.copy());
        }
        builder
            .outputs(recipe.output.copy())
            .circuitMeta(recipe.shaped ? 1 : 2)
            .duration(calculateDuration(recipe))
            .EUt(calculateEUt(recipe))
            .buildAndRegister();
    }

    private static int calculateDuration(AssemblerRecipe recipe) {
        int totalItems = 0;
        for (ItemStack ingredient : recipe.inputs) {
            totalItems += ingredient.getCount();
        }
        return Math.max(80, totalItems * 20);
    }

    private static int calculateEUt(AssemblerRecipe recipe) {
        int totalItems = 0;
        for (ItemStack ingredient : recipe.inputs) {
            totalItems += ingredient.getCount();
        }
        return totalItems >= 7 || recipe.output.getCount() > 1 ? 16 : 4;
    }

    private static RecipeManifest readManifest() {
        try {
            return CCClasspathResources.readJson(RECIPE_MANIFEST_PATH, RecipeManifest.class);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load retained recipe manifest for GregTech assembler mirroring", exception);
        }
    }

    private static ResourceLocation recipeIdFromPath(String recipePath) {
        String relative = recipePath.substring("data/chestcavity/recipes/".length(), recipePath.length() - ".json".length());
        return new ResourceLocation(Tags.MOD_ID, relative);
    }

    private static boolean shouldRegisterCraftingRecipe(String recipePath) {
        if (!"data/chestcavity/recipes/dissecting_table.json".equals(recipePath)) {
            return true;
        }
        return CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION
            && CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING
            && CCConfig.INSTANCE.ENABLE_DISSECTING_TABLE;
    }

    private static final class AssemblerRecipe {

        private final ResourceLocation id;
        private final List<ItemStack> inputs;
        private final ItemStack output;
        private final boolean shaped;

        private AssemblerRecipe(ResourceLocation id, Iterable<ItemStack> inputs, ItemStack output, boolean shaped) {
            this.id = id;
            this.inputs = new ArrayList<ItemStack>();
            for (ItemStack stack : inputs) {
                this.inputs.add(stack.copy());
            }
            this.output = output.copy();
            this.shaped = shaped;
        }
    }

    private static final class RecipeManifest {
        public List<String> crafting = new ArrayList<String>();
    }
}
