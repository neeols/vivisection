package com.wurtzitane.vivisection.common.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class ONegativeEnchantment extends Enchantment {

    public ONegativeEnchantment() {
        super(Rarity.RARE, EnumEnchantmentType.ALL, new EntityEquipmentSlot[0]);
    }

    @Override
    public int getMinEnchantability(int level) {
        return 50 * level;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 100 * level;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return CCEnchantmentUtil.isONegativeApplicable(stack);
    }

    @Override
    public boolean isTreasureEnchantment() {
        return true;
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }
}
