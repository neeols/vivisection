package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganAddStatusEffectCallbacks {

    private static final List<OrganAddStatusEffectListener> LISTENERS = new ArrayList<OrganAddStatusEffectListener>();

    private CCOrganAddStatusEffectCallbacks() {
    }

    public static void register(OrganAddStatusEffectListener listener) {
        LISTENERS.add(listener);
    }

    public static PotionEffect dispatch(EntityLivingBase entity, ChestCavityInstance chestCavity, PotionEffect effect) {
        PotionEffect current = effect;
        for (OrganAddStatusEffectListener listener : LISTENERS) {
            current = listener.onAddStatusEffect(entity, chestCavity, current);
            if (current == null) {
                return null;
            }
        }
        return current;
    }
}
