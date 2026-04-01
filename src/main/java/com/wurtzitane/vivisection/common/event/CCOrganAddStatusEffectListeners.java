package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;

public final class CCOrganAddStatusEffectListeners {

    private static boolean registered;

    private CCOrganAddStatusEffectListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganAddStatusEffectCallbacks.register(CCOrganAddStatusEffectListeners::applyBuffPurging);
        CCOrganAddStatusEffectCallbacks.register(CCOrganAddStatusEffectListeners::applyDetoxification);
        CCOrganAddStatusEffectCallbacks.register(CCOrganAddStatusEffectListeners::applyWithered);
    }

    private static PotionEffect applyBuffPurging(
        EntityLivingBase entity,
        ChestCavityInstance chestCavity,
        PotionEffect effect
    ) {
        float buffPurging = chestCavity.getOrganScore(CCOrganScores.BUFF_PURGING);
        if (buffPurging <= 0.0F || !CCPotionUtil.isBeneficial(effect.getPotion())) {
            return effect;
        }

        return CCPotionUtil.withDuration(
            effect,
            Math.max(1, (int) (effect.getDuration() / (1.0F + (CCConfig.INSTANCE.BUFF_PURGING_DURATION_FACTOR * buffPurging))))
        );
    }

    private static PotionEffect applyDetoxification(
        EntityLivingBase entity,
        ChestCavityInstance chestCavity,
        PotionEffect effect
    ) {
        float defaultDetoxification = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.DETOXIFICATION);
        float detoxification = chestCavity.getOrganScore(CCOrganScores.DETOXIFICATION);
        if (defaultDetoxification <= 0.0F
            || detoxification == defaultDetoxification
            || !CCPotionUtil.isHarmful(effect.getPotion())) {
            return effect;
        }

        float detoxRatio = detoxification / defaultDetoxification;
        return CCPotionUtil.withDuration(
            effect,
            Math.max(1, (int) (effect.getDuration() * 2.0F / (1.0F + detoxRatio)))
        );
    }

    private static PotionEffect applyWithered(
        EntityLivingBase entity,
        ChestCavityInstance chestCavity,
        PotionEffect effect
    ) {
        float withered = chestCavity.getOrganScore(CCOrganScores.WITHERED);
        if (withered <= 0.0F || effect.getPotion() != MobEffects.WITHER) {
            return effect;
        }

        return CCPotionUtil.withDuration(
            effect,
            Math.max(1, (int) (effect.getDuration() / (1.0F + (CCConfig.INSTANCE.WITHERED_DURATION_FACTOR * withered))))
        );
    }
}
