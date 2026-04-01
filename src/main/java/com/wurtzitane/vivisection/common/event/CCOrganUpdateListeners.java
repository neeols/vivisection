package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import java.util.UUID;

public final class CCOrganUpdateListeners {

    private static final UUID APPENDIX_ID = UUID.fromString("ac606ec3-4cc3-42b5-9399-7fa8ceba8722");
    private static final UUID HEART_ID = UUID.fromString("edb1e124-a951-48bd-b711-782ec1364722");
    private static final UUID MUSCLE_STRENGTH_ID = UUID.fromString("bf560396-9855-496e-a942-99824467e1ad");
    private static final UUID MUSCLE_SPEED_ID = UUID.fromString("979aa156-3f01-45d3-8784-56185eeef96d");
    private static final UUID SWIM_SPEED_ID = UUID.fromString("56845e5a-fffd-4c07-8bd6-84dab6b2de08");
    private static final UUID SPINE_ATTACK_SPEED_ID = UUID.fromString("709e3e77-0586-4304-80b5-d28bc477e947");
    private static final UUID SPINE_MOVEMENT_ID = UUID.fromString("8f56feed-589f-416f-86c5-315765d41f57");
    private static final UUID KNOCKBACK_RESISTANCE_ID = UUID.fromString("673566d3-5daa-40d7-955f-cbabc27a84cf");

    private static boolean registered;

    private CCOrganUpdateListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateAppendix);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateHeart);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateStrength);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateSpeed);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateSwimSpeed);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateSpine);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateKnockbackResistance);
        CCOrganUpdateCallbacks.register(CCOrganUpdateListeners::updateIncompatibility);
    }

    private static void updateAppendix(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote || chestCavity.getOldOrganScore(CCOrganScores.LUCK) == chestCavity.getOrganScore(CCOrganScores.LUCK)) {
            return;
        }
        replaceModifier(
            entity,
            SharedMonsterAttributes.LUCK,
            APPENDIX_ID,
            "ChestCavityAppendixLuck",
            (chestCavity.getOrganScore(CCOrganScores.LUCK)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LUCK))
                * CCConfig.INSTANCE.APPENDIX_LUCK,
            0
        );
    }

    private static void updateHeart(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote || chestCavity.getOldOrganScore(CCOrganScores.HEALTH) == chestCavity.getOrganScore(CCOrganScores.HEALTH)) {
            return;
        }
        replaceModifier(
            entity,
            SharedMonsterAttributes.MAX_HEALTH,
            HEART_ID,
            "ChestCavityHeartMaxHP",
            (chestCavity.getOrganScore(CCOrganScores.HEALTH)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.HEALTH))
                * CCConfig.INSTANCE.HEART_HP,
            0
        );
        if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        }
    }

    private static void updateStrength(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote
            || chestCavity.getOldOrganScore(CCOrganScores.STRENGTH) == chestCavity.getOrganScore(CCOrganScores.STRENGTH)) {
            return;
        }
        replaceModifier(
            entity,
            SharedMonsterAttributes.ATTACK_DAMAGE,
            MUSCLE_STRENGTH_ID,
            "ChestCavityMuscleAttackDamage",
            (chestCavity.getOrganScore(CCOrganScores.STRENGTH)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.STRENGTH))
                * CCConfig.INSTANCE.MUSCLE_STRENGTH / 8.0F,
            1
        );
    }

    private static void updateSpeed(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote || chestCavity.getOldOrganScore(CCOrganScores.SPEED) == chestCavity.getOrganScore(CCOrganScores.SPEED)) {
            return;
        }
        replaceModifier(
            entity,
            SharedMonsterAttributes.MOVEMENT_SPEED,
            MUSCLE_SPEED_ID,
            "ChestCavityMovementSpeed",
            (chestCavity.getOrganScore(CCOrganScores.SPEED)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.SPEED))
                * CCConfig.INSTANCE.MUSCLE_SPEED / 8.0F,
            1
        );
    }

    private static void updateSwimSpeed(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote
            || chestCavity.getOldOrganScore(CCOrganScores.SWIM_SPEED) == chestCavity.getOrganScore(CCOrganScores.SWIM_SPEED)) {
            return;
        }
        replaceModifier(
            entity,
            EntityLivingBase.SWIM_SPEED,
            SWIM_SPEED_ID,
            "ChestCavitySwimSpeed",
            ChestCavityUtil.applySwimSpeedMultiplier(chestCavity) - 1.0F,
            1
        );
    }

    private static void updateSpine(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote
            || chestCavity.getOldOrganScore(CCOrganScores.NERVES) == chestCavity.getOrganScore(CCOrganScores.NERVES)
            || chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.NERVES) == 0.0F) {
            return;
        }

        replaceModifier(
            entity,
            SharedMonsterAttributes.MOVEMENT_SPEED,
            SPINE_MOVEMENT_ID,
            "ChestCavitySpineMovement",
            chestCavity.getOrganScore(CCOrganScores.NERVES) > 0.0F ? 0.0D : -1.0D,
            2
        );
        replaceModifier(
            entity,
            SharedMonsterAttributes.ATTACK_SPEED,
            SPINE_ATTACK_SPEED_ID,
            "ChestCavitySpineAttackSpeed",
            (chestCavity.getOrganScore(CCOrganScores.NERVES)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.NERVES))
                * CCConfig.INSTANCE.NERVES_HASTE,
            1
        );
    }

    private static void updateKnockbackResistance(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote
            || chestCavity.getOldOrganScore(CCOrganScores.KNOCKBACK_RESISTANT)
            == chestCavity.getOrganScore(CCOrganScores.KNOCKBACK_RESISTANT)) {
            return;
        }
        replaceModifier(
            entity,
            SharedMonsterAttributes.KNOCKBACK_RESISTANCE,
            KNOCKBACK_RESISTANCE_ID,
            "ChestCavityKnockbackResistance",
            (chestCavity.getOrganScore(CCOrganScores.KNOCKBACK_RESISTANT)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.KNOCKBACK_RESISTANT))
                * 0.1F,
            0
        );
    }

    private static void updateIncompatibility(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity.world.isRemote
            || chestCavity.getOldOrganScore(CCOrganScores.INCOMPATIBILITY)
            == chestCavity.getOrganScore(CCOrganScores.INCOMPATIBILITY)) {
            return;
        }
        entity.removePotionEffect(CCStatusEffects.ORGAN_REJECTION);
    }

    private static void replaceModifier(
        EntityLivingBase entity,
        IAttribute attribute,
        UUID modifierId,
        String name,
        double amount,
        int operation
    ) {
        IAttributeInstance instance = entity.getEntityAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(modifierId);
        if (Math.abs(amount) < 1.0E-6D) {
            return;
        }
        instance.applyModifier(new AttributeModifier(modifierId, name, amount, operation));
    }
}
