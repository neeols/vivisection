package com.wurtzitane.vivisection.common.enchantment;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.item.ChestOpenerItem;
import com.wurtzitane.vivisection.common.item.OrganBoxItem;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class CCEnchantmentUtil {

    private static final Potion[] ABILITY_COOLDOWNS = new Potion[]{
        CCStatusEffects.DRAGON_BOMB_COOLDOWN,
        CCStatusEffects.DRAGON_BREATH_COOLDOWN,
        CCStatusEffects.EXPLOSION_COOLDOWN,
        CCStatusEffects.FORCEFUL_SPIT_COOLDOWN,
        CCStatusEffects.GHASTLY_COOLDOWN,
        CCStatusEffects.IRON_REPAIR_COOLDOWN,
        CCStatusEffects.PYROMANCY_COOLDOWN,
        CCStatusEffects.SHULKER_BULLET_COOLDOWN,
        CCStatusEffects.SILK_COOLDOWN,
        CCStatusEffects.VENOM_COOLDOWN
    };

    private CCEnchantmentUtil() {
    }

    public static boolean isBiologicallyRelevant(@Nullable EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(entity);
        return chestCavity.getResolution().isAssigned();
    }

    public static boolean tryApplyTomophobiaOnHit(EntityLivingBase attacker, EntityLivingBase target, ItemStack weapon) {
        if (!CCConfig.INSTANCE.ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS
            || attacker == null
            || target == null
            || target.world.isRemote
            || weapon.isEmpty()
            || !isBiologicallyRelevant(target)
            || EnchantmentHelper.getEnchantmentLevel(CCEnchantments.TOMOPHOBIA, weapon) <= 0) {
            return false;
        }

        int duration = CCConfig.INSTANCE.TOMOPHOBIA_DURATION_TICKS;
        PotionEffect current = target.getActivePotionEffect(CCStatusEffects.TOMOPHOBIC_SHOCK);
        if (current != null) {
            duration = Math.max(duration, current.getDuration());
        }
        target.addPotionEffect(new PotionEffect(CCStatusEffects.TOMOPHOBIC_SHOCK, duration, 0, false, true));
        return true;
    }

    public static float applyTomophobiaHealingSuppression(EntityLivingBase target, float amount) {
        if (!CCConfig.INSTANCE.ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS
            || target == null
            || amount <= 0.0F
            || !target.isPotionActive(CCStatusEffects.TOMOPHOBIC_SHOCK)) {
            return amount;
        }
        return Math.max(0.0F, amount * Math.max(0.0F, CCConfig.INSTANCE.TOMOPHOBIA_HEALING_MULTIPLIER));
    }

    public static float applyTomophobiaMiningPenalty(EntityLivingBase entity, float speed) {
        if (!CCConfig.INSTANCE.ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS
            || entity == null
            || speed <= 0.0F
            || !entity.isPotionActive(CCStatusEffects.TOMOPHOBIC_SHOCK)) {
            return speed;
        }
        return speed * 0.85F;
    }

    public static AbilityActivationSnapshot beforeAbilityActivation(ChestCavityInstance chestCavity) {
        if (!CCConfig.INSTANCE.ENABLE_TOMOPHOBIA_DISRUPTION_EFFECTS
            || chestCavity == null
            || chestCavity.getOwner() == null
            || !chestCavity.getOwner().isPotionActive(CCStatusEffects.TOMOPHOBIC_SHOCK)) {
            return AbilityActivationSnapshot.passThrough();
        }

        if (chestCavity.getOwner().getRNG().nextFloat() < CCConfig.INSTANCE.TOMOPHOBIA_JAM_CHANCE) {
            if (chestCavity.getOwner() instanceof EntityPlayerMP) {
                ((EntityPlayerMP) chestCavity.getOwner()).sendStatusMessage(
                    new TextComponentTranslation("message.vivisection.tomophobia.jammed"),
                    true
                );
            }
            return AbilityActivationSnapshot.blocked();
        }

        Map<Potion, Integer> durations = new LinkedHashMap<Potion, Integer>();
        for (Potion potion : ABILITY_COOLDOWNS) {
            PotionEffect effect = chestCavity.getOwner().getActivePotionEffect(potion);
            durations.put(potion, Integer.valueOf(effect == null ? 0 : effect.getDuration()));
        }
        return AbilityActivationSnapshot.adjusting(durations);
    }

    public static void afterAbilityActivation(EntityLivingBase entity, AbilityActivationSnapshot snapshot) {
        if (entity == null || snapshot == null || !snapshot.shouldAdjustCooldowns()) {
            return;
        }

        float multiplier = CCConfig.INSTANCE.TOMOPHOBIA_COOLDOWN_MULTIPLIER;
        if (multiplier <= 1.0F) {
            return;
        }

        for (Map.Entry<Potion, Integer> entry : snapshot.getDurations().entrySet()) {
            Potion potion = entry.getKey();
            PotionEffect effect = entity.getActivePotionEffect(potion);
            if (effect == null) {
                continue;
            }
            int before = entry.getValue().intValue();
            int gained = effect.getDuration() - before;
            if (gained <= 0) {
                continue;
            }

            int boostedDuration = before + Math.max(1, Math.round(gained * multiplier));
            entity.removePotionEffect(potion);
            entity.addPotionEffect(
                new PotionEffect(
                    potion,
                    boostedDuration,
                    effect.getAmplifier(),
                    effect.getIsAmbient(),
                    effect.doesShowParticles()
                )
            );
        }
    }

    public static List<ItemStack> applyRecoveryOutcome(
        BiologicalOutcomeContext context,
        List<ItemStack> stacks,
        World world,
        Random random
    ) {
        if (stacks == null || stacks.isEmpty()) {
            return stacks;
        }
        List<ItemStack> adjusted = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            adjusted.add(applyRecoveryOutcome(context, stack, world, random));
        }
        return adjusted;
    }

    public static ItemStack applyRecoveryOutcome(
        BiologicalOutcomeContext context,
        ItemStack stack,
        World world,
        Random random
    ) {
        if (context == null || context.isEmpty() || stack.isEmpty() || world == null || world.isRemote) {
            return stack;
        }
        if (!OrganManager.hasEntry(stack)) {
            return stack;
        }

        ItemStack adjusted = stack;
        if (context.hasMalpractice() && CCConfig.INSTANCE.ENABLE_MALPRACTICE_DEGRADATION_EFFECTS) {
            adjusted = applyMalpracticeOutcome(adjusted, world, random);
        }
        if (context.getSurgicalLevel() > 0 && CCConfig.INSTANCE.ENABLE_SURGICAL_RECOVERY_EFFECTS) {
            adjusted = applySurgicalOutcome(adjusted, world, random, context.getSurgicalLevel());
        }
        if (context.getONegativeLevel() > 0 && CCConfig.INSTANCE.ENABLE_O_NEGATIVE_COMPATIBILITY_EFFECTS) {
            adjusted = applyONegativeOutcome(adjusted, world, random, context.getONegativeLevel());
        }
        return adjusted;
    }

    @Nullable
    public static ItemStack createGrossYieldBonus(
        BiologicalOutcomeContext context,
        ResourceLocation entityId,
        Random random
    ) {
        if (context == null
            || !context.hasMalpractice()
            || !CCConfig.INSTANCE.ENABLE_MALPRACTICE_DEGRADATION_EFFECTS
            || random.nextFloat() >= CCConfig.INSTANCE.MALPRACTICE_GROSS_YIELD_CHANCE) {
            return null;
        }
        return new ItemStack(
            entityId != null && "minecraft:player".equals(entityId.toString())
                ? CCItems.RAW_HUMAN_ORGAN_MEAT
                : CCItems.RAW_ORGAN_MEAT
        );
    }

    public static float getOrganBoxDecayRateModifier(ItemStack organBoxStack) {
        if (!CCConfig.INSTANCE.ENABLE_O_NEGATIVE_STORAGE_EFFECTS) {
            return 1.0F;
        }
        int level = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, organBoxStack);
        if (level <= 0) {
            return 1.0F;
        }
        return Math.max(
            0.0F,
            1.0F - (CCConfig.INSTANCE.O_NEGATIVE_ORGAN_BOX_DECAY_REDUCTION_PER_LEVEL * level)
        );
    }

    public static ItemStack stabilizeOrganBoxStack(ItemStack organBoxStack, ItemStack storedStack, Random random) {
        if (!CCConfig.INSTANCE.ENABLE_O_NEGATIVE_STORAGE_EFFECTS || storedStack.isEmpty()) {
            return storedStack;
        }
        int level = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, organBoxStack);
        if (level <= 0 || !OrganManager.hasEntry(storedStack)) {
            return storedStack;
        }
        if (PreservationReconciler.isContaminated(storedStack)
            && random.nextFloat() < Math.min(0.9F, CCConfig.INSTANCE.O_NEGATIVE_CONTAMINATION_REDUCTION_PER_LEVEL * level)) {
            PreservationReconciler.setContaminated(storedStack, false);
        }
        return storedStack;
    }

    public static boolean isONegativeApplicable(ItemStack stack) {
        return !stack.isEmpty()
            && (stack.getItem() instanceof ChestOpenerItem
            || stack.getItem() instanceof OrganBoxItem
            || OrganManager.hasEntry(stack)
            || net.minecraft.enchantment.EnumEnchantmentType.WEAPON.canEnchantItem(stack.getItem()));
    }

    public static boolean isMalpracticeApplicable(ItemStack stack) {
        return !stack.isEmpty()
            && (OrganManager.hasEntry(stack)
            || net.minecraft.enchantment.EnumEnchantmentType.WEAPON.canEnchantItem(stack.getItem()));
    }

    private static ItemStack applySurgicalOutcome(ItemStack stack, World world, Random random, int level) {
        float contaminationReduction =
            Math.min(0.9F, CCConfig.INSTANCE.SURGICAL_CONTAMINATION_REDUCTION_PER_LEVEL * level);
        float degradationReduction =
            Math.min(0.9F, CCConfig.INSTANCE.SURGICAL_DEGRADATION_REDUCTION_PER_LEVEL * level);
        ItemStack adjusted = PreservationReconciler.shiftAgeFraction(
            stack,
            world,
            -CCConfig.INSTANCE.SURGICAL_FRESHNESS_REDUCTION_PER_LEVEL * level
        );
        if (PreservationReconciler.isContaminated(adjusted) && random.nextFloat() < contaminationReduction) {
            PreservationReconciler.setContaminated(adjusted, false);
        }
        ParasiteUtil.sanitizeRecoveredOrgan(adjusted, random, contaminationReduction * 0.5F, 1.0F - degradationReduction);
        return adjusted;
    }

    private static ItemStack applyMalpracticeOutcome(ItemStack stack, World world, Random random) {
        ItemStack adjusted = PreservationReconciler.shiftAgeFraction(
            stack,
            world,
            CCConfig.INSTANCE.MALPRACTICE_DEGRADATION_FRACTION
        );
        adjusted.addEnchantment(CCEnchantments.MALPRACTICE, 1);
        if (random.nextFloat() < CCConfig.INSTANCE.MALPRACTICE_CONTAMINATION_BONUS) {
            PreservationReconciler.setContaminated(adjusted, true);
        }
        ParasiteUtil.foulRecoveredOrgan(
            adjusted,
            random,
            0.18F,
            CCConfig.INSTANCE.MALPRACTICE_PARASITE_TRANSFER_BONUS
        );
        return adjusted;
    }

    private static ItemStack applyONegativeOutcome(ItemStack stack, World world, Random random, int level) {
        ItemStack adjusted = PreservationReconciler.shiftAgeFraction(
            stack,
            world,
            -CCConfig.INSTANCE.O_NEGATIVE_FRESHNESS_REDUCTION_PER_LEVEL * level
        );
        if (EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, adjusted) < level) {
            adjusted.addEnchantment(CCEnchantments.O_NEGATIVE, level);
        }
        if (PreservationReconciler.isContaminated(adjusted)
            && random.nextFloat() < Math.min(0.9F, CCConfig.INSTANCE.O_NEGATIVE_CONTAMINATION_REDUCTION_PER_LEVEL * level)) {
            PreservationReconciler.setContaminated(adjusted, false);
        }
        return adjusted;
    }

    public static final class AbilityActivationSnapshot {

        private static final AbilityActivationSnapshot PASS_THROUGH =
            new AbilityActivationSnapshot(false, false, new LinkedHashMap<Potion, Integer>());
        private static final AbilityActivationSnapshot BLOCKED =
            new AbilityActivationSnapshot(true, false, new LinkedHashMap<Potion, Integer>());

        private final boolean blocked;
        private final boolean adjustCooldowns;
        private final Map<Potion, Integer> durations;

        private AbilityActivationSnapshot(boolean blocked, boolean adjustCooldowns, Map<Potion, Integer> durations) {
            this.blocked = blocked;
            this.adjustCooldowns = adjustCooldowns;
            this.durations = durations;
        }

        public static AbilityActivationSnapshot passThrough() {
            return PASS_THROUGH;
        }

        public static AbilityActivationSnapshot blocked() {
            return BLOCKED;
        }

        public static AbilityActivationSnapshot adjusting(Map<Potion, Integer> durations) {
            return new AbilityActivationSnapshot(false, true, durations);
        }

        public boolean isBlocked() {
            return blocked;
        }

        public boolean shouldAdjustCooldowns() {
            return adjustCooldowns;
        }

        public Map<Potion, Integer> getDurations() {
            return durations;
        }
    }
}
