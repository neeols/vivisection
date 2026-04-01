package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public interface OrganFoodListener {

    EffectiveFoodScores onEatFood(
        ItemStack stack,
        ItemFood foodItem,
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        EffectiveFoodScores effectiveFoodScores
    );
}
