package com.wurtzitane.vivisection.common.enchantment;

import com.wurtzitane.vivisection.common.init.CCEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class MalpracticeCurseEnchantment extends Enchantment {

    public MalpracticeCurseEnchantment() {
        super(Rarity.VERY_RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinEnchantability(int level) {
        return 25;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return CCEnchantmentUtil.isMalpracticeApplicable(stack);
    }

    @Override
    public boolean isTreasureEnchantment() {
        return true;
    }

    @Override
    protected boolean canApplyTogether(Enchantment other) {
        return super.canApplyTogether(other)
            && other != CCEnchantments.TOMOPHOBIA
            && other != CCEnchantments.SURGICAL;
    }

    @Override
    public boolean isCurse() {
        return true;
    }
}
