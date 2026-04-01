package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.DamageSource;

public final class CCOrganOnHitListeners {

    private static boolean registered;

    private CCOrganOnHitListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganOnHitCallbacks.register(CCOrganOnHitListeners::applyLaunching);
    }

    private static float applyLaunching(
        DamageSource source,
        EntityLivingBase attacker,
        EntityLivingBase target,
        ChestCavityInstance chestCavity,
        float damage
    ) {
        float launchingDiff =
            chestCavity.getOrganScore(CCOrganScores.LAUNCHING)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LAUNCHING);
        if (launchingDiff == 0.0F || attacker.getDistance(target) > 4.0F) {
            return damage;
        }

        IAttributeInstance knockbackResistance = target.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.KNOCKBACK_RESISTANCE);
        double resistance = knockbackResistance == null ? 0.0D : knockbackResistance.getAttributeValue();
        double velocity = Math.max(0.0D, CCConfig.INSTANCE.LAUNCHING_POWER * launchingDiff * (1.0D - resistance));
        if (velocity > 0.0D) {
            target.addVelocity(0.0D, velocity, 0.0D);
            target.velocityChanged = true;
        }
        return damage;
    }
}
