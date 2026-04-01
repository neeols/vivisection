package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public interface OrganOnHitListener {

    float onHit(
        DamageSource source,
        EntityLivingBase attacker,
        EntityLivingBase target,
        ChestCavityInstance chestCavity,
        ItemStack organ,
        float damage
    );
}
