package com.wurtzitane.vivisection.common.recipe;

import com.google.gson.JsonObject;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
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
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class CCRecipeBootstrap {

    private static final String RECIPE_MANIFEST_PATH = "data/chestcavity/recipe_manifest.json";
    private static final Set<String> REQUIRED_CRAFTING_RECIPES = new LinkedHashSet<String>(Arrays.asList(
        "data/chestcavity/recipes/chest_cavity_identifier.json",
        "data/chestcavity/recipes/luminous_chest_cavity_identifier.json",
        "data/chestcavity/recipes/chest_key.json",
        "data/chestcavity/recipes/chest_opener.json",
        "data/chestcavity/recipes/wooden_cleaver.json",
        "data/chestcavity/recipes/stone_cleaver.json",
        "data/chestcavity/recipes/gold_cleaver.json",
        "data/chestcavity/recipes/iron_cleaver.json",
        "data/chestcavity/recipes/diamond_cleaver.json",
        "data/chestcavity/recipes/golem_cable.json",
        "data/chestcavity/recipes/golem_core.json",
        "data/chestcavity/recipes/golem_plating.json",
        "data/chestcavity/recipes/inner_furnace.json",
        "data/chestcavity/recipes/piston_muscle.json",
        "data/chestcavity/recipes/water_generator.json",
        "data/chestcavity/recipes/gas_turbine.json",
        "data/chestcavity/recipes/magnetite_nodule.json",
        "data/chestcavity/recipes/anesthesia_draught.json",
        "data/chestcavity/recipes/anesthesia_needle.json",
        "data/chestcavity/recipes/detox_tea.json",
        "data/chestcavity/recipes/immunosuppressant.json",
        "data/chestcavity/recipes/antiparasitic_needle.json",
        "data/chestcavity/recipes/organ_box.json",
        "data/chestcavity/recipes/organ_fridge.json",
        "data/chestcavity/recipes/organ_freezer.json",
        "data/chestcavity/recipes/organ_satchel.json",
        "data/chestcavity/recipes/thoracic_frame.json",
        "data/chestcavity/recipes/compressor_lung.json",
        "data/chestcavity/recipes/filter_cartridge.json",
        "data/chestcavity/recipes/guardian_pressure_core.json",
        "data/chestcavity/recipes/guardian_plating.json",
        "data/chestcavity/recipes/squid_heart.json",
        "data/chestcavity/recipes/siphon_funnel.json",
        "data/chestcavity/recipes/elder_lens_gland.json",
        "data/chestcavity/recipes/dissecting_table.json"
    ));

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
        auditCoverage(manifest);
        JsonContext context = new JsonContext(Tags.MOD_ID);
        int registered = 0;
        for (String recipePath : manifest.crafting) {
            if (!shouldRegisterCraftingRecipe(recipePath)) {
                continue;
            }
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

    private static void auditCoverage(RecipeManifest manifest) {
        Set<String> seen = new LinkedHashSet<String>();
        Set<String> duplicates = new LinkedHashSet<String>();
        for (String recipePath : manifest.crafting) {
            if (!seen.add(recipePath)) {
                duplicates.add(recipePath);
            }
        }
        Set<String> missing = new LinkedHashSet<String>(REQUIRED_CRAFTING_RECIPES);
        missing.removeAll(seen);
        if (!duplicates.isEmpty()) {
            Vivisection.LOGGER.warn("Retained crafting recipe manifest contains duplicates: {}", duplicates);
        }
        if (!missing.isEmpty()) {
            Vivisection.LOGGER.warn("Retained crafting recipe coverage is missing expected entries: {}", missing);
        } else {
            Vivisection.LOGGER.info(
                "Retained crafting recipe coverage audit passed for {} expected player-facing recipes.",
                Integer.valueOf(REQUIRED_CRAFTING_RECIPES.size())
            );
        }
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

    private static boolean shouldRegisterCraftingRecipe(String recipePath) {
        if (!"data/chestcavity/recipes/dissecting_table.json".equals(recipePath)) {
            return true;
        }
        return CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION
            && CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING
            && CCConfig.INSTANCE.ENABLE_DISSECTING_TABLE;
    }

    private static final class RecipeManifest {
        public List<String> crafting = new ArrayList<String>();
        public List<String> smelting = new ArrayList<String>();
        public List<String> dropped = new ArrayList<String>();
    }
}
