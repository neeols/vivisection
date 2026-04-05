package com.wurtzitane.vivisection.compat.gregtech;

import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.RecipeMapBuilder;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;

public final class CorpseGTRecipeMaps {

    public static final RecipeMap<SimpleRecipeBuilder> CORPSE_FREEZER_RECIPES = new RecipeMapBuilder<>(
        "vivisection_corpse_freezer",
        new SimpleRecipeBuilder()
    )
        .itemInputs(1)
        .modifyItemInputs(false)
        .itemOutputs(CorpseGTSupport.TOTAL_OUTPUT_SLOTS)
        .modifyItemOutputs(false)
        .fluidInputs(0)
        .modifyFluidInputs(false)
        .fluidOutputs(0)
        .modifyFluidOutputs(false)
        .allowEmptyOutputs()
        .build();

    public static final RecipeMap<SimpleRecipeBuilder> CORPSE_DISSECTION_RECIPES = new RecipeMapBuilder<>(
        "vivisection_corpse_dissection",
        new SimpleRecipeBuilder()
    )
        .itemInputs(1)
        .modifyItemInputs(false)
        .itemOutputs(CorpseGTSupport.TOTAL_OUTPUT_SLOTS)
        .modifyItemOutputs(false)
        .fluidInputs(0)
        .modifyFluidInputs(false)
        .fluidOutputs(0)
        .modifyFluidOutputs(false)
        .allowEmptyOutputs()
        .build();

    private CorpseGTRecipeMaps() {
    }
}
