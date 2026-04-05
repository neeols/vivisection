package com.wurtzitane.vivisection.common.enchantment;

import com.wurtzitane.vivisection.common.init.CCEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;

public class SurgicalEnchantment extends Enchantment {

    public SurgicalEnchantment() {
        super(Rarity.VERY_RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinEnchantability(int level) {
        return 15 + (level - 1) * 9;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return getMinEnchantability(level) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    protected boolean canApplyTogether(Enchantment other) {
        return super.canApplyTogether(other)
            && other != CCEnchantments.TOMOPHOBIA
            && other != CCEnchantments.MALPRACTICE
            && other != Enchantments.LOOTING;
    }
}
