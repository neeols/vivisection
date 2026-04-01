package com.wurtzitane.vivisection.common.util;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAreaEffectCloud;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityDragonFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityLlamaSpit;
import net.minecraft.entity.projectile.EntityShulkerBullet;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class CCOrganUtil {

    private static final Map<Entity, EntityLivingBase> PROJECTILE_OWNERS =
        Collections.synchronizedMap(new WeakHashMap<Entity, EntityLivingBase>());

    private CCOrganUtil() {
    }

    public static List<PotionEffect> getStatusEffects(ItemStack organ) {
        return PotionUtils.getFullEffectsFromItem(organ);
    }

    public static void setStatusEffects(ItemStack organ, ItemStack potionStack) {
        PotionType potion = PotionUtils.getPotionFromItem(potionStack);
        PotionUtils.addPotionToItemStack(organ, potion);
        PotionUtils.appendEffects(organ, PotionUtils.getFullEffectsFromItem(potionStack));
    }

    public static void addFoodFromItem(EntityPlayer player, ItemFood foodItem, ItemStack stack) {
        player.getFoodStats().addStats(foodItem, stack);
    }

    public static void addExhaustion(EntityLivingBase entity, float exhaustion) {
        if (!(entity instanceof EntityPlayer) || ((EntityPlayer) entity).capabilities.isCreativeMode || exhaustion <= 0.0F) {
            return;
        }
        ((EntityPlayer) entity).addExhaustion(exhaustion);
    }

    public static void explode(EntityLivingBase entity, float explosionYield) {
        if (entity.world.isRemote || explosionYield <= 0.0F) {
            return;
        }

        boolean mobGriefing = ForgeEventFactory.getMobGriefingEvent(entity.world, entity);
        entity.world.newExplosion(
            null,
            entity.posX,
            entity.posY,
            entity.posZ,
            (float) Math.sqrt(explosionYield),
            mobGriefing,
            mobGriefing
        );
        spawnEffectsCloud(entity);
    }

    public static void queueDragonBombs(EntityLivingBase entity, ChestCavityInstance chestCavity, int bombs) {
        addExhaustion(entity, bombs * 0.6F);
        for (int i = 0; i < bombs; i++) {
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnDragonBomb);
        }
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.DRAGON_BOMB_COOLDOWN, CCConfig.INSTANCE.DRAGON_BOMB_COOLDOWN, 0, false, false));
    }

    public static void queueForcefulSpit(EntityLivingBase entity, ChestCavityInstance chestCavity, int projectiles) {
        addExhaustion(entity, projectiles * 0.1F);
        for (int i = 0; i < projectiles; i++) {
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnSpit);
        }
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.FORCEFUL_SPIT_COOLDOWN, CCConfig.INSTANCE.FORCEFUL_SPIT_COOLDOWN, 0, false, false));
    }

    public static void queueGhastlyFireballs(EntityLivingBase entity, ChestCavityInstance chestCavity, int ghastly) {
        addExhaustion(entity, ghastly * 0.3F);
        for (int i = 0; i < ghastly; i++) {
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnGhastlyFireball);
        }
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.GHASTLY_COOLDOWN, CCConfig.INSTANCE.GHASTLY_COOLDOWN, 0, false, false));
    }

    public static void queuePyromancyFireballs(EntityLivingBase entity, ChestCavityInstance chestCavity, int pyromancy) {
        addExhaustion(entity, pyromancy * 0.1F);
        for (int i = 0; i < pyromancy; i++) {
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnPyromancyFireball);
        }
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.PYROMANCY_COOLDOWN, CCConfig.INSTANCE.PYROMANCY_COOLDOWN, 0, false, false));
    }

    public static void queueShulkerBullets(EntityLivingBase entity, ChestCavityInstance chestCavity, int shulkerBullets) {
        addExhaustion(entity, shulkerBullets * 0.3F);
        for (int i = 0; i < shulkerBullets; i++) {
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnShulkerBullet);
        }
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.SHULKER_BULLET_COOLDOWN, CCConfig.INSTANCE.SHULKER_BULLET_COOLDOWN, 0, false, false));
    }

    public static void spawnSilk(EntityLivingBase entity) {
        entity.entityDropItem(new ItemStack(Items.STRING), 0.0F);
    }

    public static void spawnSpit(EntityLivingBase entity) {
        Vec3d look = entity.getLookVec().normalize();
        EntityLlama fakeLlama = new EntityLlama(entity.world);
        fakeLlama.setPosition(entity.posX, entity.posY, entity.posZ);
        fakeLlama.rotationYaw = entity.rotationYaw;
        fakeLlama.rotationPitch = entity.rotationPitch;
        fakeLlama.renderYawOffset = entity.renderYawOffset;
        EntityLlamaSpit spit = new EntityLlamaSpit(entity.world, fakeLlama);
        spit.motionX = look.x * 2.0D;
        spit.motionY = look.y * 2.0D;
        spit.motionZ = look.z * 2.0D;
        registerProjectileOwner(spit, entity);
        entity.world.spawnEntity(spit);
        entity.addVelocity(-look.x * 0.1D, -look.y * 0.1D, -look.z * 0.1D);
        entity.velocityChanged = true;
    }

    public static void spawnDragonBomb(EntityLivingBase entity) {
        Vec3d look = entity.getLookVec().normalize();
        EntityDragonFireball fireball = new EntityDragonFireball(entity.world, entity, look.x, look.y, look.z);
        fireball.setPosition(fireball.posX, entity.posY + entity.getEyeHeight() * 0.5D + 0.3D, fireball.posZ);
        entity.world.spawnEntity(fireball);
        entity.addVelocity(-look.x * 0.2D, -look.y * 0.2D, -look.z * 0.2D);
        entity.velocityChanged = true;
    }

    public static void spawnDragonBreath(EntityLivingBase entity) {
        ChestCavityInstance chestCavity =
            com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess.getOrCreate(entity);

        float breath = chestCavity.getOrganScore(com.wurtzitane.vivisection.common.init.CCOrganScores.DRAGON_BREATH);
        double range = Math.sqrt(breath / 2.0D) * 5.0D;
        Vec3d eyePos = entity.getPositionEyes(1.0F);
        Vec3d look = entity.getLook(1.0F);
        Vec3d hitPos = new Vec3d(eyePos.x + (look.x * range), eyePos.y + (look.y * range), eyePos.z + (look.z * range));
        RayTraceResult result = entity.rayTrace(range, 1.0F);
        if (result != null && result.hitVec != null) {
            hitPos = result.hitVec;
        }

        double x = hitPos.x;
        double y = hitPos.y;
        double z = hitPos.z;
        BlockPos.MutableBlockPos cursor =
            new BlockPos.MutableBlockPos(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
        while (entity.world.isAirBlock(cursor)) {
            y--;
            if (y < 0.0D) {
                return;
            }
            cursor.setPos(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
        }

        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(entity.world, x, MathHelper.floor(y) + 1.0D, z);
        cloud.setOwner(entity);
        cloud.setParticle(EnumParticleTypes.DRAGON_BREATH);
        cloud.setRadius((float) Math.max(range / 2.0D, Math.min(range, hitPos.distanceTo(new Vec3d(entity.posX, entity.posY, entity.posZ)))));
        cloud.setDuration(200);
        cloud.addEffect(new PotionEffect(MobEffects.INSTANT_DAMAGE, 1, 0));
        entity.world.spawnEntity(cloud);
    }

    public static void spawnGhastlyFireball(EntityLivingBase entity) {
        Vec3d look = entity.getLookVec().normalize();
        EntityLargeFireball fireball = new EntityLargeFireball(entity.world, entity, look.x, look.y, look.z);
        fireball.explosionPower = 1;
        fireball.setPosition(fireball.posX, entity.posY + entity.getEyeHeight() * 0.5D + 0.3D, fireball.posZ);
        entity.world.spawnEntity(fireball);
        entity.addVelocity(-look.x * 0.8D, -look.y * 0.8D, -look.z * 0.8D);
        entity.velocityChanged = true;
    }

    public static void spawnPyromancyFireball(EntityLivingBase entity) {
        Vec3d look = entity.getLookVec().normalize();
        EntitySmallFireball fireball = new EntitySmallFireball(
            entity.world,
            entity,
            look.x + entity.getRNG().nextGaussian() * 0.1D,
            look.y,
            look.z + entity.getRNG().nextGaussian() * 0.1D
        );
        fireball.setPosition(fireball.posX, entity.posY + entity.getEyeHeight() * 0.5D + 0.3D, fireball.posZ);
        entity.world.spawnEntity(fireball);
        entity.addVelocity(-look.x * 0.2D, -look.y * 0.2D, -look.z * 0.2D);
        entity.velocityChanged = true;
    }

    public static void spawnShulkerBullet(EntityLivingBase entity) {
        double range = CCConfig.INSTANCE.SHULKER_BULLET_TARGETING_RANGE;
        AxisAlignedBB box = entity.getEntityBoundingBox().grow(range);
        EntityLivingBase target = null;
        double nearestDistance = Double.MAX_VALUE;
        for (EntityLivingBase candidate : entity.world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            if (candidate == entity || !candidate.isEntityAlive() || entity.isOnSameTeam(candidate)) {
                continue;
            }
            double distance = entity.getDistanceSq(candidate);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                target = candidate;
            }
        }

        if (target == null) {
            return;
        }

        EntityShulkerBullet bullet = new EntityShulkerBullet(entity.world, entity, target, EnumFacing.Axis.Y);
        bullet.setPosition(bullet.posX, entity.posY + entity.getEyeHeight() * 0.5D + 0.3D, bullet.posZ);
        entity.world.spawnEntity(bullet);
    }

    public static boolean spinWeb(EntityLivingBase entity, ChestCavityInstance chestCavity, float silkScore) {
        int hungerCost = 0;
        EntityPlayer player = entity instanceof EntityPlayer ? (EntityPlayer) entity : null;
        boolean creativePlayer = player != null && player.capabilities.isCreativeMode;
        if (player != null && !creativePlayer && player.getFoodStats().getFoodLevel() < 6) {
            return false;
        }

        if (silkScore >= 2.0F) {
            BlockPos placePos = entity.getPosition().offset(entity.getHorizontalFacing().getOpposite());
            if (entity.world.isAirBlock(placePos)) {
                if (silkScore >= 3.0F) {
                    hungerCost = 16;
                    silkScore -= 3.0F;
                    entity.world.setBlockState(placePos, Blocks.WOOL.getDefaultState(), 2);
                } else {
                    hungerCost = 8;
                    silkScore -= 2.0F;
                    entity.world.setBlockState(placePos, Blocks.WEB.getDefaultState(), 2);
                }
            }
        }

        while (silkScore >= 1.0F) {
            silkScore -= 1.0F;
            hungerCost += 4;
            chestCavity.getProjectileQueue().add(CCOrganUtil::spawnSilk);
        }

        if (player != null && !creativePlayer && hungerCost > 0) {
            player.getFoodStats().addExhaustion(hungerCost);
        }
        return hungerCost > 0;
    }

    public static void consumeHeldItem(EntityLivingBase entity, EnumHand hand) {
        if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode) {
            return;
        }

        ItemStack heldStack = entity.getHeldItem(hand);
        if (heldStack.isEmpty()) {
            return;
        }

        ItemStack originalStack = heldStack.copy();
        heldStack.shrink(1);
        if (!heldStack.isEmpty()) {
            return;
        }

        if (originalStack.getItem().hasContainerItem(originalStack)) {
            entity.setHeldItem(hand, originalStack.getItem().getContainerItem(originalStack));
        } else {
            entity.setHeldItem(hand, ItemStack.EMPTY);
        }
    }

    public static void registerProjectileOwner(Entity projectile, EntityLivingBase owner) {
        PROJECTILE_OWNERS.put(projectile, owner);
    }

    @Nullable
    public static EntityLivingBase resolveProjectileOwner(@Nullable Entity projectile) {
        return projectile == null ? null : PROJECTILE_OWNERS.get(projectile);
    }

    public static boolean teleportRandomly(EntityLivingBase entity, float range) {
        if (entity.world.isRemote || !entity.isEntityAlive()) {
            return false;
        }

        if (entity.isRiding()) {
            entity.dismountRidingEntity();
        }

        for (int i = 0; i < CCConfig.INSTANCE.MAX_TELEPORT_ATTEMPTS; i++) {
            double x = entity.posX + ((entity.getRNG().nextDouble() - 0.5D) * range);
            double y = Math.max(1.0D, entity.posY + ((entity.getRNG().nextDouble() - 0.5D) * range));
            double z = entity.posZ + ((entity.getRNG().nextDouble() - 0.5D) * range);
            if (entity.attemptTeleport(x, y, z)) {
                entity.world.playSound(
                    null,
                    entity.prevPosX,
                    entity.prevPosY,
                    entity.prevPosZ,
                    SoundEvents.ENTITY_ENDERMEN_TELEPORT,
                    entity.getSoundCategory(),
                    1.0F,
                    1.0F
                );
                entity.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
                return true;
            }
        }

        return false;
    }

    private static void spawnEffectsCloud(EntityLivingBase entity) {
        Collection<PotionEffect> activeEffects = entity.getActivePotionEffects();
        if (activeEffects.isEmpty()) {
            return;
        }

        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(entity.world, entity.posX, entity.posY, entity.posZ);
        cloud.setRadius(2.5F);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setWaitTime(10);
        cloud.setDuration(cloud.getDuration() / 2);
        cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
        for (PotionEffect effect : activeEffects) {
            cloud.addEffect(new PotionEffect(effect));
        }
        entity.world.spawnEntity(cloud);
    }
}
