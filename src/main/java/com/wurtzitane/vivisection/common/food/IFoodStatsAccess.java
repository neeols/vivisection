package com.wurtzitane.vivisection.common.food;

import net.minecraft.entity.player.EntityPlayer;

public interface IFoodStatsAccess {

    EntityPlayer vivisection$getOwner();

    void vivisection$setOwner(EntityPlayer owner);

    int vivisection$getFoodLevel();

    void vivisection$setFoodLevel(int foodLevel);

    float vivisection$getSaturationLevel();

    void vivisection$setSaturationLevel(float saturationLevel);
}
