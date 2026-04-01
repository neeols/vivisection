package com.wurtzitane.vivisection.common.recipe;

import com.google.gson.JsonObject;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.data.CCClasspathResources;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class CCRecipeBootstrap {

    private static final String RECIPE_MANIFEST_PATH = "data/chestcavity/recipe_manifest.json";

    private static boolean factoriesRegistered;
    private static boolean craftingRegistered;
    private static boolean smeltingRegistered;

    private CCRecipeBootstrap() {
    }

    public static synchronized void registerCraftingRecipes(IForgeRegistry<IRecipe> registry) {
        if (craftingRegistered) {
            return;
        }
        craftingRegistered = true;
        initFactories();
        CCStaticData.load();

        RecipeManifest manifest = readManifest();
        JsonContext context = new JsonContext(Tags.MOD_ID);
        int registered = 0;
        for (String recipePath : manifest.crafting) {
            try {
                JsonObject json = CCClasspathResources.readJson(recipePath, JsonObject.class);
                IRecipe recipe = CraftingHelper.getRecipe(json, context);
                recipe.setRegistryName(recipeIdFromPath(recipePath));
                registry.register(recipe);
                registered++;
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.error("Failed to register retained crafting recipe {}", recipePath, exception);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to read retained crafting recipe " + recipePath, exception);
            }
        }

        Vivisection.LOGGER.info(
            "Registered {} retained crafting recipes ({} dropped at conversion time).",
            Integer.valueOf(registered),
            Integer.valueOf(manifest.dropped.size())
        );
    }

    public static synchronized void registerSmeltingRecipes() {
        if (smeltingRegistered) {
            return;
        }
        smeltingRegistered = true;
        CCStaticData.load();

        RecipeManifest manifest = readManifest();
        JsonContext context = new JsonContext(Tags.MOD_ID);
        Set<String> registeredInputs = new LinkedHashSet<String>();
        int smeltingRecipes = 0;
        int expandedInputs = 0;
        for (String recipePath : manifest.smelting) {
            try {
                JsonObject json = CCClasspathResources.readJson(recipePath, JsonObject.class);
                CCRecipeIngredient ingredient = CCRecipeIngredient.read(
                    recipeIdFromPath(recipePath),
                    JsonUtils.getJsonObject(json, "ingredient")
                );
                ItemStack output = CraftingHelper.getItemStack(JsonUtils.getJsonObject(json, "result"), context);
                float experience = JsonUtils.getFloat(json, "experience", 0.0F);
                List<ItemStack> inputs = ingredient.getMatchingStacks();
                for (ItemStack input : inputs) {
                    String inputKey = input.getItem().getRegistryName() + "#" + input.getMetadata();
                    if (!registeredInputs.add(inputKey)) {
                        continue;
                    }
                    GameRegistry.addSmelting(input.copy(), output.copy(), experience);
                    expandedInputs++;
                }
                smeltingRecipes++;
            } catch (RuntimeException exception) {
                Vivisection.LOGGER.error("Failed to register retained smelting recipe {}", recipePath, exception);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to read retained smelting recipe " + recipePath, exception);
            }
        }

        Vivisection.LOGGER.info(
            "Registered {} retained furnace recipes across {} expanded inputs.",
            Integer.valueOf(smeltingRecipes),
            Integer.valueOf(expandedInputs)
        );
    }

    private static void initFactories() {
        if (factoriesRegistered) {
            return;
        }
        factoriesRegistered = true;
        CraftingHelper.register(new ResourceLocation(Tags.MOD_ID, "crafting_salvage"), new SalvageRecipeFactory());
        CraftingHelper.register(
            new ResourceLocation(Tags.MOD_ID, "crafting_special_infuse_venom_gland"),
            new InfuseVenomGlandRecipeFactory()
        );
    }

    private static RecipeManifest readManifest() {
        try {
            return CCClasspathResources.readJson(RECIPE_MANIFEST_PATH, RecipeManifest.class);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load retained recipe manifest", exception);
        }
    }

    private static ResourceLocation recipeIdFromPath(String recipePath) {
        String relative = recipePath.substring("data/chestcavity/recipes/".length(), recipePath.length() - ".json".length());
        return new ResourceLocation(Tags.MOD_ID, relative);
    }

    private static final class RecipeManifest {
        public List<String> crafting = new ArrayList<String>();
        public List<String> smelting = new ArrayList<String>();
        public List<String> dropped = new ArrayList<String>();
    }
}
