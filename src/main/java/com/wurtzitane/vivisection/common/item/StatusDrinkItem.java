package com.wurtzitane.vivisection.common.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class StatusDrinkItem extends MedicalDrinkItem {

    private final Potion potion;
    private final int duration;
    private final int amplifier;

    public StatusDrinkItem(int maxStackSize, Potion potion, int duration, int amplifier) {
        super(maxStackSize);
        this.potion = potion;
        this.duration = duration;
        this.amplifier = amplifier;
    }

    @Override
    protected void applyEffect(EntityLivingBase entityLiving, ItemStack stack) {
        if (potion != null) {
            entityLiving.addPotionEffect(new PotionEffect(potion, duration, amplifier, false, true));
        }
    }
}
