package com.wurtzitane.vivisection.common.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public final class SalvageRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    private final CCRecipeIngredient input;
    private final int required;
    private final ItemStack outputStack;

    public SalvageRecipe(CCRecipeIngredient input, int required, ItemStack outputStack) {
        this.input = input;
        this.required = required;
        this.outputStack = outputStack.copy();
    }

    public CCRecipeIngredient getInput() {
        return input;
    }

    public int getRequired() {
        return required;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return getSalvageCount(inv) > 0;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        int count = getSalvageCount(inv);
        if (count <= 0) {
            return ItemStack.EMPTY;
        }
        int outputCount = (count / required) * outputStack.getCount();
        if (outputCount > outputStack.getMaxStackSize()) {
            return ItemStack.EMPTY;
        }
        ItemStack output = getRecipeOutput();
        output.setCount(outputCount);
        return output;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height > 0;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return outputStack.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(required, Ingredient.EMPTY);
        Ingredient ingredient = input.toVanillaIngredient();
        for (int i = 0; i < required; i++) {
            ingredients.set(i, ingredient);
        }
        return ingredients;
    }

    private int getSalvageCount(InventoryCrafting inv) {
        int count = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!input.matches(stack)) {
                return 0;
            }
            count += stack.getCount();
        }
        return count > 0 && count % required == 0 ? count : 0;
    }
}
