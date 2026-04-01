package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganFoodEffectCallbacks {

    private static final List<OrganFoodEffectListener> LISTENERS = new ArrayList<OrganFoodEffectListener>();

    private CCOrganFoodEffectCallbacks() {
    }

    public static void register(OrganFoodEffectListener listener) {
        LISTENERS.add(listener);
    }

    public static List<PotionEffect> dispatch(
        List<PotionEffect> effects,
        ItemStack itemStack,
        World world,
        EntityLivingBase entity,
        ChestCavityInstance chestCavity
    ) {
        List<PotionEffect> current = effects;
        for (OrganFoodEffectListener listener : LISTENERS) {
            current = listener.onApplyFoodEffects(current, itemStack, world, entity, chestCavity);
        }
        return current;
    }
}
