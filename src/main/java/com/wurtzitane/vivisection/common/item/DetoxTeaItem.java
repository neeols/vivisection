package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public final class DetoxTeaItem extends MedicalDrinkItem {

    public DetoxTeaItem() {
        super(16);
    }

    @Override
    protected void applyEffect(EntityLivingBase entityLiving, ItemStack stack) {
        CCPotionUtil.reduceHarmfulEffects(entityLiving, 0.35F, 40);
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(entityLiving);
        if (ParasiteUtil.applyDetoxTea(chestCavity)) {
            chestCavity.refreshOrganScores();
        }
    }
}
