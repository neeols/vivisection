package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;

public interface OrganUpdateListener {

    void onOrganUpdate(EntityLivingBase entity, ChestCavityInstance chestCavity);
}
