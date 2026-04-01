package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganFoodCallbacks {

    private static final List<OrganFoodListener> LISTENERS = new ArrayList<OrganFoodListener>();

    private CCOrganFoodCallbacks() {
    }

    public static void register(OrganFoodListener listener) {
        LISTENERS.add(listener);
    }

    public static EffectiveFoodScores dispatch(
        ItemStack stack,
        ItemFood foodItem,
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        EffectiveFoodScores effectiveFoodScores
    ) {
        EffectiveFoodScores current = effectiveFoodScores;
        for (OrganFoodListener listener : LISTENERS) {
            current = listener.onEatFood(stack, foodItem, player, chestCavity, current);
        }
        return current;
    }
}
