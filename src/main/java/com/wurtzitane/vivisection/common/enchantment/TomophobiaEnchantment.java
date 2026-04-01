package com.wurtzitane.vivisection.common.enchantment;

import com.wurtzitane.vivisection.common.init.CCEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

public class TomophobiaEnchantment extends Enchantment {

    public TomophobiaEnchantment() {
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
    public boolean isTreasureEnchantment() {
        return true;
    }

    @Override
    protected boolean canApplyTogether(Enchantment other) {
        return super.canApplyTogether(other)
            && other != CCEnchantments.SURGICAL
            && other != CCEnchantments.MALPRACTICE;
    }
}
