package com.wurtzitane.vivisection.common.recipe;

import com.google.gson.JsonObject;
import net.minecraftforge.common.crafting.IRecipeFactory;
import net.minecraftforge.common.crafting.JsonContext;

public final class InfuseVenomGlandRecipeFactory implements IRecipeFactory {

    @Override
    public InfuseVenomGlandRecipe parse(JsonContext context, JsonObject json) {
        return new InfuseVenomGlandRecipe();
    }
}
