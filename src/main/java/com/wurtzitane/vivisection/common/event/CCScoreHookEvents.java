package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.CCOrganPowerRuntime;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCScoreHookEvents {

    private CCScoreHookEvents() {
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());
        if (ChestCavityUtil.attemptArrowDodging(chestCavity, event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        applyImmunosuppressedBacklash(event);

        Entity attackerEntity = event.getSource().getTrueSource();
        EntityLivingBase attacker = attackerEntity instanceof EntityLivingBase
            ? (EntityLivingBase) attackerEntity
            : CCOrganUtil.resolveProjectileOwner(event.getSource().getImmediateSource());
        if (attacker == null || attacker == event.getEntityLiving()) {
            return;
        }

        ChestCavityInstance attackerChestCavity = ChestCavityEntityAccess.getOrCreate(attacker);

        event.setAmount(
            ChestCavityUtil.onHit(
                attackerChestCavity,
                event.getSource(),
                event.getEntityLiving(),
                event.getAmount()
            )
        );
        if (!event.getSource().isProjectile() && event.getSource().getImmediateSource() == attacker) {
            CCEnchantmentUtil.tryApplyTomophobiaOnHit(attacker, event.getEntityLiving(), attacker.getHeldItemMainhand());
        }
    }

    private static void applyImmunosuppressedBacklash(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (!target.isPotionActive(CCStatusEffects.IMMUNOSUPPRESSED)
            || target.getRNG().nextFloat() > CCConfig.INSTANCE.IMMUNOSUPPRESSANT_WITHER_CHANCE) {
            return;
        }

        int duration = Math.max(
            20,
            CCConfig.INSTANCE.IMMUNOSUPPRESSANT_WITHER_DURATION + Math.round(event.getAmount() * 15.0F)
        );
        target.addPotionEffect(new PotionEffect(MobEffects.WITHER, duration, 0, false, true));
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());

        float amount = ChestCavityUtil.applyDefenses(chestCavity, event.getSource(), event.getAmount());
        if (amount <= 0.0F) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(amount);
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntityLiving().world.isRemote || event.getAmount() <= 0.0F) {
            return;
        }
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());
        float amount = ParasiteUtil.applyHealingInterference(event.getEntityLiving(), chestCavity, event.getAmount());
        event.setAmount(CCEnchantmentUtil.applyTomophobiaHealingSuppression(event.getEntityLiving(), amount));
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());

        event.getEntityLiving().motionY = ChestCavityUtil.applyLeaping(chestCavity, (float) event.getEntityLiving().motionY);
        event.getEntityLiving().velocityChanged = true;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityPlayer());

        float adjustedSpeed = ChestCavityUtil.applyNervesToMining(chestCavity, event.getNewSpeed());
        adjustedSpeed = CCOrganPowerRuntime.applyBreakSpeed(event.getEntityPlayer(), chestCavity, adjustedSpeed);
        adjustedSpeed = CCEnchantmentUtil.applyTomophobiaMiningPenalty(event.getEntityPlayer(), adjustedSpeed);
        event.setNewSpeed(adjustedSpeed);
    }
}
