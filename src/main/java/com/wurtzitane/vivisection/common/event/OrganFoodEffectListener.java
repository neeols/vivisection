package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.List;

public interface OrganFoodEffectListener {

    List<PotionEffect> onApplyFoodEffects(
        List<PotionEffect> effects,
        ItemStack itemStack,
        World world,
        EntityLivingBase entity,
        ChestCavityInstance chestCavity
    );
}
