package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

public interface OrganAddStatusEffectListener {

    PotionEffect onAddStatusEffect(EntityLivingBase entity, ChestCavityInstance chestCavity, PotionEffect effect);
}
