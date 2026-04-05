package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

public final class ImmunosuppressantItem extends MedicalDrinkItem {

    public ImmunosuppressantItem() {
        super(16);
    }

    @Override
    protected void applyEffect(EntityLivingBase entityLiving, ItemStack stack) {
        entityLiving.removePotionEffect(CCStatusEffects.ORGAN_REJECTION);
        entityLiving.addPotionEffect(new PotionEffect(CCStatusEffects.IMMUNOSUPPRESSED, 20 * 60 * 3, 0, false, true));
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(entityLiving);
        if (ParasiteUtil.applyImmunosuppressant(chestCavity)) {
            chestCavity.refreshOrganScores();
        }
    }
}
