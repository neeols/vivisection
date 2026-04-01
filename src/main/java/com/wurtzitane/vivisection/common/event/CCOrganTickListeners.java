package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.util.CCDamageSource;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class CCOrganTickListeners {

    private static boolean registered;

    private CCOrganTickListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickIncompatibility);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickProjectileQueue);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickHealth);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickFiltration);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickBuoyant);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickCrystalsynthesis);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickPhotosynthesis);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickHydroallergenic);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickHydrophobia);
        CCOrganTickCallbacks.register(CCOrganTickListeners::tickGlowing);
    }

    private static void tickBuoyant(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float buoyancy =
            chestCavity.getOrganScore(CCOrganScores.BUOYANT)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BUOYANT);
        if (buoyancy == 0.0F
            || entity.onGround
            || entity.hasNoGravity()
            || (entity instanceof EntityPlayer
                && ((((EntityPlayer) entity).capabilities.isCreativeMode && ((EntityPlayer) entity).capabilities.isFlying)
                    || ((EntityPlayer) entity).isSpectator()))) {
            return;
        }

        entity.motionY += buoyancy * 0.02D;
        entity.velocityChanged = true;
    }

    private static void tickCrystalsynthesis(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float crystalsynthesis = chestCavity.getOrganScore(CCOrganScores.CRYSTALSYNTHESIS);
        EntityEnderCrystal connectedCrystal = chestCavity.getConnectedCrystal();

        if (connectedCrystal != null) {
            if (!connectedCrystal.isEntityAlive()) {
                entity.attackEntityFrom(DamageSource.STARVE, crystalsynthesis * 2.0F);
                chestCavity.setConnectedCrystal(null);
            } else if (crystalsynthesis != 0.0F) {
                connectedCrystal.setBeamTarget(entity.getPosition().down(2));
            } else {
                connectedCrystal.setBeamTarget(null);
                chestCavity.setConnectedCrystal(null);
            }
        }

        if (crystalsynthesis == 0.0F
            || entity instanceof EntityDragon
            || entity.world.getTotalWorldTime() % CCConfig.INSTANCE.CRYSTALSYNTHESIS_FREQUENCY != 0L) {
            return;
        }

        EntityEnderCrystal previousCrystal = chestCavity.getConnectedCrystal();
        EntityEnderCrystal nearestCrystal = null;
        double nearestDistance = Double.MAX_VALUE;
        AxisAlignedBB searchBox = entity.getEntityBoundingBox().grow(CCConfig.INSTANCE.CRYSTALSYNTHESIS_RANGE);
        List<EntityEnderCrystal> crystals = entity.world.getEntitiesWithinAABB(EntityEnderCrystal.class, searchBox);

        for (EntityEnderCrystal crystal : crystals) {
            double distance = crystal.getDistanceSq(entity);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestCrystal = crystal;
            }
        }

        chestCavity.setConnectedCrystal(nearestCrystal);
        if (previousCrystal != null && previousCrystal != nearestCrystal) {
            previousCrystal.setBeamTarget(null);
        }

        if (nearestCrystal == null) {
            return;
        }

        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getFoodStats().getFoodLevel() < 20) {
                if (crystalsynthesis >= 5.0F
                    || entity.world.getTotalWorldTime() % (CCConfig.INSTANCE.CRYSTALSYNTHESIS_FREQUENCY * 5L)
                    < (long) (CCConfig.INSTANCE.CRYSTALSYNTHESIS_FREQUENCY * crystalsynthesis)) {
                    player.getFoodStats().addStats(1, 0.0F);
                }
            } else if (player.getFoodStats().getSaturationLevel() < player.getFoodStats().getFoodLevel()) {
                player.getFoodStats().addStats(1, crystalsynthesis / 10.0F);
            } else {
                player.heal(crystalsynthesis / 5.0F);
            }
        } else {
            entity.heal(crystalsynthesis / 5.0F);
        }
    }

    private static void tickPhotosynthesis(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float photosynthesis =
            chestCavity.getOrganScore(CCOrganScores.PHOTOSYNTHESIS)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.PHOTOSYNTHESIS);
        if (photosynthesis <= 0.0F) {
            return;
        }

        chestCavity.addPhotosynthesisProgress(photosynthesis * entity.world.getLight(entity.getPosition()));
        if (chestCavity.getPhotosynthesisProgress() <= CCConfig.INSTANCE.PHOTOSYNTHESIS_FREQUENCY * 8 * 15) {
            return;
        }

        chestCavity.setPhotosynthesisProgress(0);
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getFoodStats().getFoodLevel() < 20) {
                player.getFoodStats().addStats(1, 0.0F);
            } else if (player.getFoodStats().getSaturationLevel() < player.getFoodStats().getFoodLevel()) {
                player.getFoodStats().addStats(1, 0.5F);
            } else {
                player.heal(1.0F);
            }
        } else {
            entity.heal(1.0F);
        }
    }

    private static void tickHealth(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (chestCavity.getOrganScore(CCOrganScores.HEALTH) <= 0.0F
            && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.HEALTH) != 0.0F) {
            if (entity.world.getTotalWorldTime() % CCConfig.INSTANCE.HEARTBLEED_RATE == 0L) {
                int heartBleedTimer = chestCavity.incrementHeartBleedTimer();
                entity.attackEntityFrom(
                    CCDamageSource.HEARTBLEED,
                    Math.min((float) heartBleedTimer, chestCavity.getChestCavityType().getHeartBleedCap())
                );
            }
        } else {
            chestCavity.setHeartBleedTimer(0);
        }
    }

    private static void tickFiltration(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float defaultFiltration = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.FILTRATION);
        if (defaultFiltration <= 0.0F) {
            return;
        }

        float kidneyRatio = chestCavity.getOrganScore(CCOrganScores.FILTRATION) / defaultFiltration;
        if (kidneyRatio >= 1.0F) {
            chestCavity.setBloodPoisonTimer(0);
            return;
        }

        if (chestCavity.incrementBloodPoisonTimer() < CCConfig.INSTANCE.KIDNEY_RATE) {
            return;
        }

        entity.addPotionEffect(
            new PotionEffect(
                MobEffects.POISON,
                Math.max(1, (int) (48.0F * (1.0F - kidneyRatio) * CCConfig.INSTANCE.FILTRATION_DURATION_FACTOR)),
                0,
                false,
                true
            )
        );
        chestCavity.setBloodPoisonTimer(0);
    }

    private static void tickProjectileQueue(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (chestCavity.getProjectileCooldown() > 0) {
            chestCavity.setProjectileCooldown(chestCavity.getProjectileCooldown() - 1);
            return;
        }

        if (chestCavity.getProjectileQueue().isEmpty()) {
            return;
        }

        chestCavity.setProjectileCooldown(5);
        chestCavity.getProjectileQueue().removeFirst().accept(entity);
    }

    private static void tickHydroallergenic(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float hydroallergy = chestCavity.getOrganScore(CCOrganScores.HYDROALLERGENIC);
        if (hydroallergy <= 0.0F || entity.isPotionActive(CCStatusEffects.WATER_VULNERABILITY)) {
            return;
        }

        if (entity.isInWater()) {
            entity.attackEntityFrom(DamageSource.MAGIC, 10.0F);
            entity.addPotionEffect(
                new PotionEffect(CCStatusEffects.WATER_VULNERABILITY, Math.max(1, (int) (260.0F / hydroallergy)), 0, false, false)
            );
        } else if (entity.isWet()) {
            entity.attackEntityFrom(DamageSource.MAGIC, 1.0F);
            entity.addPotionEffect(
                new PotionEffect(CCStatusEffects.WATER_VULNERABILITY, Math.max(1, (int) (260.0F / hydroallergy)), 0, false, false)
            );
        }
    }

    private static void tickHydrophobia(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float hydrophobia = chestCavity.getOrganScore(CCOrganScores.HYDROPHOBIA);
        if (hydrophobia <= 0.0F
            || chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.HYDROPHOBIA) != 0.0F
            || !entity.isWet()) {
            return;
        }

        CCOrganUtil.teleportRandomly(entity, hydrophobia * 32.0F);
    }

    private static void tickIncompatibility(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (CCConfig.INSTANCE.DISABLE_ORGAN_REJECTION) {
            return;
        }

        float incompatibility = chestCavity.getOrganScore(CCOrganScores.INCOMPATIBILITY);
        if (entity.isPotionActive(CCStatusEffects.IMMUNOSUPPRESSED)) {
            if (entity.isPotionActive(CCStatusEffects.ORGAN_REJECTION)) {
                entity.removePotionEffect(CCStatusEffects.ORGAN_REJECTION);
            }
            return;
        }

        if (incompatibility > 0.0F && !entity.isPotionActive(CCStatusEffects.ORGAN_REJECTION)) {
            entity.addPotionEffect(
                new PotionEffect(
                    CCStatusEffects.ORGAN_REJECTION,
                    Math.max(1, (int) (CCConfig.INSTANCE.ORGAN_REJECTION_RATE / incompatibility)),
                    0,
                    false,
                    true
                )
            );
        }
    }

    private static void tickGlowing(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (chestCavity.getOrganScore(CCOrganScores.GLOWING) > 0.0F && !entity.isPotionActive(MobEffects.GLOWING)) {
            entity.addPotionEffect(new PotionEffect(MobEffects.GLOWING, 200, 0, false, true));
        }
    }
}
