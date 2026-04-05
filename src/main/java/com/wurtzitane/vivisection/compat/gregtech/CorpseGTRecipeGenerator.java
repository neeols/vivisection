package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinition;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinitionManager;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessingPlan;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessingService;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessorKind;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import gregtech.api.recipes.ingredients.nbtmatch.NBTCondition;
import gregtech.api.recipes.ingredients.nbtmatch.NBTMatcher;
import gregtech.api.recipes.ingredients.nbtmatch.NBTTagType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.util.List;

public final class CorpseGTRecipeGenerator {

    private static boolean registered;

    private CorpseGTRecipeGenerator() {
    }

    public static synchronized void registerRecipes() {
        if (registered
            || !Loader.isModLoaded("gregtech")
            || !CCConfig.INSTANCE.ENABLE_GREGTECH_COMPAT
            || !CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION
            || !CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING
            || !CCConfig.INSTANCE.ENABLE_GT_CORPSE_MACHINES
            || !CCConfig.INSTANCE.ENABLE_CORPSE_RECIPE_GENERATION) {
            return;
        }
        registered = true;

        int freezerRecipes = 0;
        int dissectionRecipes = 0;
        for (CorpseDefinition definition : CorpseDefinitionManager.getAll().values()) {
            registerRecipe(definition, CorpseProcessorKind.GT_FREEZER);
            freezerRecipes++;
            registerRecipe(definition, CorpseProcessorKind.GT_DISSECTION);
            dissectionRecipes++;
        }
        Vivisection.LOGGER.info(
            "Registered {} GregTech corpse freezer recipes and {} corpse dissection recipes.",
            Integer.valueOf(freezerRecipes),
            Integer.valueOf(dissectionRecipes)
        );
    }

    private static void registerRecipe(CorpseDefinition definition, CorpseProcessorKind processorKind) {
        CorpseProcessingPlan previewPlan = CorpseProcessingService.buildPreviewPlan(definition, processorKind);
        if (previewPlan.getAuxiliaryOutputs().size() > CorpseGTSupport.AUXILIARY_OUTPUT_SLOTS) {
            throw new IllegalStateException(
                "Corpse definition " + definition.getId() + " exceeds the GregTech auxiliary output cap of "
                    + CorpseGTSupport.AUXILIARY_OUTPUT_SLOTS
            );
        }

        List<ItemStack> previewOutputs = CorpseGTSupport.nonEmpty(CorpseGTSupport.flattenPlan(previewPlan));
        ItemStack previewCorpse = CorpseGTSupport.createPreviewCorpseStack(definition);
        NBTCondition definitionCondition = NBTCondition.create(
            NBTTagType.COMPOUND,
            "CorpseSnapshot",
            NBTCondition.create(NBTTagType.STRING, "DefinitionId", definition.getId().toString())
        );

        SimpleRecipeBuilder builder = (SimpleRecipeBuilder) (processorKind == CorpseProcessorKind.GT_FREEZER
            ? CorpseGTRecipeMaps.CORPSE_FREEZER_RECIPES.recipeBuilder()
            : CorpseGTRecipeMaps.CORPSE_DISSECTION_RECIPES.recipeBuilder());
        builder
            .inputNBT(previewCorpse, NBTMatcher.RECURSIVE_EQUAL_TO, definitionCondition)
            .outputs(previewOutputs)
            .duration(definition.getProcessorProfile().getTicks(processorKind))
            .EUt(definition.getProcessorProfile().getEuT(processorKind))
            .buildAndRegister();
    }
}
