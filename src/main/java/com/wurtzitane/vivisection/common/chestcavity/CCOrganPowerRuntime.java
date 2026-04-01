package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Random;

public final class CCOrganPowerRuntime {

    public static final ResourceLocation PICKUP_RANGE = new ResourceLocation("chestcavity", "pickup_range");
    public static final ResourceLocation MAGNETISM = new ResourceLocation("chestcavity", "magnetism");
    public static final ResourceLocation SUBMERGED_MINING = new ResourceLocation("chestcavity", "submerged_mining");
    public static final ResourceLocation HYDRO_DRAWING = new ResourceLocation("chestcavity", "hydro_drawing");
    public static final ResourceLocation AIR_CURRENT_POWERED = new ResourceLocation("chestcavity", "air_current_powered");
    public static final ResourceLocation AEROGENERATION = new ResourceLocation("chestcavity", "aerogeneration");
    public static final ResourceLocation FUNNEL_PROPULSION = new ResourceLocation("chestcavity", "funnel_propulsion");
    public static final ResourceLocation ABYSSAL_GAZE = new ResourceLocation("chestcavity", "abyssal_gaze");

    private CCOrganPowerRuntime() {
    }

    public static float applyBreakSpeed(EntityPlayer player, ChestCavityInstance chestCavity, float miningProgress) {
        if (player == null || chestCavity == null || !player.isInsideOfMaterial(Material.WATER)) {
            return miningProgress;
        }

        float submergedMining = chestCavity.getOrganPower(SUBMERGED_MINING);
        if (submergedMining <= 0.0F) {
            return miningProgress;
        }
        return miningProgress * (1.0F + (submergedMining * 4.0F));
    }

    public static void tickPassivePowers(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (entity == null || chestCavity == null || entity.world.isRemote || entity.isDead) {
            return;
        }

        applyPickupRange(entity, chestCavity);
        applyMagnetism(entity, chestCavity);
        applyHydroDrawing(entity, chestCavity);
        applyAirCurrentPowered(entity, chestCavity);
        applyAerogeneration(entity, chestCavity);
        applyFunnelPropulsion(entity, chestCavity);
        applyAbyssalGaze(entity, chestCavity);
    }

    public static void applyProjectilePayloads(
        DamageSource source,
        EntityLivingBase attacker,
        EntityLivingBase target,
        ChestCavityInstance chestCavity
    ) {
        if (source == null || attacker == null || target == null || chestCavity == null || !source.isProjectile()) {
            return;
        }
        List<com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition> payloads =
            chestCavity.getProjectilePayloads();
        if (payloads.isEmpty() || attacker.isPotionActive(CCStatusEffects.VENOM_COOLDOWN)) {
            return;
        }

        Random random = attacker.getRNG();
        boolean applied = false;
        for (com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition payload : payloads) {
            if (payload == null) {
                continue;
            }
            payload.apply(target, random);
            applied = true;
        }
        if (!applied) {
            return;
        }

        attacker.addPotionEffect(
            new PotionEffect(CCStatusEffects.VENOM_COOLDOWN, CCConfig.INSTANCE.VENOM_COOLDOWN, 0, false, false)
        );
        if (attacker instanceof EntityPlayer) {
            ((EntityPlayer) attacker).addExhaustion(0.1F);
        }
    }

    private static void applyPickupRange(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }

        float pickupRange = chestCavity.getOrganPower(PICKUP_RANGE);
        if (pickupRange <= 0.0F) {
            return;
        }

        AxisAlignedBB box = entity.getEntityBoundingBox().grow(Math.max(0.5D, pickupRange));
        for (EntityItem entityItem : entity.world.getEntitiesWithinAABB(EntityItem.class, box)) {
            if (entityItem == null || entityItem.isDead || entityItem.getItem().isEmpty()) {
                continue;
            }
            entityItem.onCollideWithPlayer((EntityPlayer) entity);
        }
    }

    private static void applyMagnetism(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float magnetism = chestCavity.getOrganPower(MAGNETISM);
        if (magnetism <= 0.0F) {
            return;
        }

        double range = 2.0D + chestCavity.getOrganPower(PICKUP_RANGE) + (magnetism * 3.0D);
        AxisAlignedBB box = entity.getEntityBoundingBox().grow(range);
        Vec3d targetPos = new Vec3d(entity.posX, entity.posY + entity.height * 0.5D, entity.posZ);
        for (EntityItem entityItem : entity.world.getEntitiesWithinAABB(EntityItem.class, box)) {
            if (entityItem == null || entityItem.isDead || entityItem.getItem().isEmpty()) {
                continue;
            }
            Vec3d itemPos = new Vec3d(entityItem.posX, entityItem.posY, entityItem.posZ);
            Vec3d pull = targetPos.subtract(itemPos);
            double distance = pull.length();
            if (distance < 0.001D || distance > range) {
                continue;
            }
            Vec3d motion = pull.normalize().scale(0.05D + (magnetism * 0.03D));
            entityItem.motionX += motion.x;
            entityItem.motionY += motion.y * 0.5D;
            entityItem.motionZ += motion.z;
            entityItem.velocityChanged = true;
        }
    }

    private static void applyHydroDrawing(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float hydroDrawing = chestCavity.getOrganPower(HYDRO_DRAWING);
        if (hydroDrawing <= 0.0F) {
            chestCavity.setPowerProgress(HYDRO_DRAWING, 0);
            return;
        }

        if (!entity.isWet()) {
            chestCavity.setPowerProgress(HYDRO_DRAWING, 0);
            return;
        }

        int gain = Math.max(1, Math.round(hydroDrawing * (entity.isInWater() ? 10.0F : 4.0F)));
        if (chestCavity.addPowerProgress(HYDRO_DRAWING, gain) >= 100) {
            chestCavity.setPowerProgress(HYDRO_DRAWING, chestCavity.getPowerProgress(HYDRO_DRAWING) - 100);
            restoreSustenance(entity, hydroDrawing);
        }
    }

    private static void applyAirCurrentPowered(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float power = chestCavity.getOrganPower(AIR_CURRENT_POWERED);
        if (power <= 0.0F) {
            chestCavity.setPowerProgress(AIR_CURRENT_POWERED, 0);
            return;
        }

        BlockPos position = entity.getPosition();
        if (position.getY() < 63 || !entity.world.canSeeSky(position.up())) {
            chestCavity.setPowerProgress(AIR_CURRENT_POWERED, 0);
            return;
        }

        float altitudeFactor = 1.0F + Math.max(0.0F, (position.getY() - 63) / 32.0F);
        int gain = Math.max(1, Math.round(power * altitudeFactor * 5.0F));
        if (chestCavity.addPowerProgress(AIR_CURRENT_POWERED, gain) >= 100) {
            chestCavity.setPowerProgress(AIR_CURRENT_POWERED, chestCavity.getPowerProgress(AIR_CURRENT_POWERED) - 100);
            restoreSustenance(entity, power * altitudeFactor);
        }
    }

    private static void applyAerogeneration(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float power = chestCavity.getOrganPower(AEROGENERATION);
        if (power <= 0.0F) {
            chestCavity.setPowerProgress(AEROGENERATION, 0);
            return;
        }

        boolean activelyMovingThroughAir = !entity.onGround
            && !entity.isInWater()
            && entity.getEntityBoundingBox().minY > 0.0D
            && ((entity.motionX * entity.motionX) + (entity.motionZ * entity.motionZ) + (entity.motionY * entity.motionY)) > 0.01D;
        if (!activelyMovingThroughAir) {
            chestCavity.setPowerProgress(AEROGENERATION, 0);
            return;
        }

        int gain = Math.max(1, Math.round(power * 6.0F));
        if (chestCavity.addPowerProgress(AEROGENERATION, gain) >= 100) {
            chestCavity.setPowerProgress(AEROGENERATION, chestCavity.getPowerProgress(AEROGENERATION) - 100);
            restoreSustenance(entity, power * 1.5F);
        }
    }

    private static void restoreSustenance(EntityLivingBase entity, float healingScale) {
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getFoodStats().getFoodLevel() < 20) {
                player.getFoodStats().addStats(1, 0.0F);
                return;
            }
            if (player.getFoodStats().getSaturationLevel() < player.getFoodStats().getFoodLevel()) {
                player.getFoodStats().addStats(1, 0.5F);
                return;
            }
        }
        entity.heal(Math.max(0.5F, healingScale * 0.5F));
    }

    private static void applyFunnelPropulsion(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float power = chestCavity.getOrganPower(FUNNEL_PROPULSION);
        if (power <= 0.0F || !entity.isInWater()) {
            return;
        }
        Vec3d look = entity.getLookVec();
        double horizontal = Math.abs(entity.moveForward) + Math.abs(entity.moveStrafing);
        if (look == null || horizontal <= 0.0D) {
            return;
        }
        double thrust = 0.03D + (power * 0.025D);
        entity.motionX += look.x * thrust;
        entity.motionY += look.y * thrust * 0.5D;
        entity.motionZ += look.z * thrust;
        entity.velocityChanged = true;
    }

    private static void applyAbyssalGaze(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float power = chestCavity.getOrganPower(ABYSSAL_GAZE);
        if (power <= 0.0F || !entity.isWet() || entity.ticksExisted % 40 != 0) {
            return;
        }

        EntityLivingBase target = entity.getRevengeTarget();
        if (target == null || !target.isEntityAlive() || !entity.canEntityBeSeen(target)) {
            List<EntityLivingBase> nearby = entity.world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                entity.getEntityBoundingBox().grow(8.0D + (power * 6.0D)),
                candidate -> candidate != null
                    && candidate != entity
                    && candidate.isEntityAlive()
                    && candidate instanceof IMob
                    && entity.canEntityBeSeen(candidate)
            );
            target = nearby.isEmpty() ? null : nearby.get(0);
        }
        if (target == null) {
            return;
        }

        int duration = Math.max(40, (int) (40 + (power * 20.0F)));
        target.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, duration, 0, false, true));
        target.addPotionEffect(new PotionEffect(MobEffects.GLOWING, duration, 0, false, true));
    }
}
