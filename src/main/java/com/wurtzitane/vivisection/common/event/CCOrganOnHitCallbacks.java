package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganOnHitCallbacks {

    private static final List<OrganOnHitScoreListener> LISTENERS = new ArrayList<OrganOnHitScoreListener>();

    private CCOrganOnHitCallbacks() {
    }

    public static void register(OrganOnHitScoreListener listener) {
        LISTENERS.add(listener);
    }

    public static float dispatch(
        DamageSource source,
        EntityLivingBase attacker,
        EntityLivingBase target,
        ChestCavityInstance chestCavity,
        float damage
    ) {
        float currentDamage = damage;
        for (OrganOnHitScoreListener listener : LISTENERS) {
            currentDamage = listener.onHit(source, attacker, target, chestCavity, currentDamage);
        }
        return currentDamage;
    }

    public interface OrganOnHitScoreListener {

        float onHit(
            DamageSource source,
            EntityLivingBase attacker,
            EntityLivingBase target,
            ChestCavityInstance chestCavity,
            float damage
        );
    }
}
