package com.wurtzitane.vivisection.common.recipe;

import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IRecipeFactory;
import net.minecraftforge.common.crafting.JsonContext;

public final class SalvageRecipeFactory implements IRecipeFactory {

    @Override
    public SalvageRecipe parse(JsonContext context, JsonObject json) {
        ResourceLocation sourceId = new ResourceLocation(context.getModId(), "crafting_salvage");
        CCRecipeIngredient ingredient = CCRecipeIngredient.read(sourceId, JsonUtils.getJsonObject(json, "ingredient"));
        int required = Math.max(1, JsonUtils.getInt(json, "required", 1));
        ItemStack output = CraftingHelper.getItemStack(JsonUtils.getJsonObject(json, "result"), context);
        return new SalvageRecipe(ingredient, required, output);
    }
}
