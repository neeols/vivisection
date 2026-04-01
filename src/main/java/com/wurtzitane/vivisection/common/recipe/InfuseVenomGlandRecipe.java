package com.wurtzitane.vivisection.common.recipe;

import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public final class InfuseVenomGlandRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return findInputs(inv).valid;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        RecipeInputs inputs = findInputs(inv);
        if (!inputs.valid) {
            return ItemStack.EMPTY;
        }
        ItemStack output = inputs.venomGland.copy();
        CCOrganUtil.setStatusEffects(output, inputs.potion);
        return output;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(CCItems.VENOM_GLAND);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        return IRecipe.super.getRemainingItems(inv);
    }

    @Override
    public boolean isDynamic() {
        return true;
    }

    private RecipeInputs findInputs(InventoryCrafting inv) {
        ItemStack venomGland = ItemStack.EMPTY;
        ItemStack potion = ItemStack.EMPTY;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() == CCItems.VENOM_GLAND) {
                if (!venomGland.isEmpty()) {
                    return RecipeInputs.invalid();
                }
                venomGland = stack;
                continue;
            }
            if (stack.getItem() == Items.POTIONITEM || stack.getItem() == Items.SPLASH_POTION || stack.getItem() == Items.LINGERING_POTION) {
                if (!potion.isEmpty()) {
                    return RecipeInputs.invalid();
                }
                potion = stack;
                continue;
            }
            return RecipeInputs.invalid();
        }
        return venomGland.isEmpty() || potion.isEmpty()
            ? RecipeInputs.invalid()
            : new RecipeInputs(true, venomGland, potion);
    }

    private static final class RecipeInputs {

        private final boolean valid;
        private final ItemStack venomGland;
        private final ItemStack potion;

        private RecipeInputs(boolean valid, ItemStack venomGland, ItemStack potion) {
            this.valid = valid;
            this.venomGland = venomGland;
            this.potion = potion;
        }

        private static RecipeInputs invalid() {
            return new RecipeInputs(false, ItemStack.EMPTY, ItemStack.EMPTY);
        }
    }
}
