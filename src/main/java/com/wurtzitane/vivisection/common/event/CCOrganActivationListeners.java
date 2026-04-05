package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class CCOrganActivationListeners {

    private static final ResourceLocation IRON_REPAIR_MATERIAL =
        new ResourceLocation("chestcavity", "iron_repair_material");

    private static final Map<ResourceLocation, BiConsumer<EntityLivingBase, ChestCavityInstance>> ABILITIES =
        new LinkedHashMap<ResourceLocation, BiConsumer<EntityLivingBase, ChestCavityInstance>>();

    private static boolean registered;

    private CCOrganActivationListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        register(CCOrganScores.CREEPY, CCOrganActivationListeners::activateCreepy);
        register(CCOrganScores.DRAGON_BREATH, CCOrganActivationListeners::activateDragonBreath);
        register(CCOrganScores.DRAGON_BOMBS, CCOrganActivationListeners::activateDragonBombs);
        register(CCOrganScores.FORCEFUL_SPIT, CCOrganActivationListeners::activateForcefulSpit);
        register(CCOrganScores.FURNACE_POWERED, CCOrganActivationListeners::activateFurnacePowered);
        register(CCOrganScores.IRON_REPAIR, CCOrganActivationListeners::activateIronRepair);
        register(CCOrganScores.PYROMANCY, CCOrganActivationListeners::activatePyromancy);
        register(CCOrganScores.GHASTLY, CCOrganActivationListeners::activateGhastly);
        register(CCOrganScores.GRAZING, CCOrganActivationListeners::activateGrazing);
        register(CCOrganScores.SHULKER_BULLETS, CCOrganActivationListeners::activateShulkerBullets);
        register(CCOrganScores.SILK, CCOrganActivationListeners::activateSilk);
    }

    public static boolean activate(ResourceLocation scoreId, ChestCavityInstance chestCavity) {
        if (chestCavity == null || chestCavity.getOwner().world.isRemote) {
            return false;
        }

        BiConsumer<EntityLivingBase, ChestCavityInstance> activation = ABILITIES.get(scoreId);
        if (activation == null) {
            return false;
        }
        if (!ParasiteUtil.beforeAbilityActivation(scoreId, chestCavity)) {
            return false;
        }
        CCEnchantmentUtil.AbilityActivationSnapshot enchantSnapshot = CCEnchantmentUtil.beforeAbilityActivation(chestCavity);
        if (enchantSnapshot.isBlocked()) {
            return false;
        }

        activation.accept(chestCavity.getOwner(), chestCavity);
        CCEnchantmentUtil.afterAbilityActivation(chestCavity.getOwner(), enchantSnapshot);
        return true;
    }

    private static void register(
        ResourceLocation scoreId,
        BiConsumer<EntityLivingBase, ChestCavityInstance> activation
    ) {
        ABILITIES.put(scoreId, activation);
    }

    public static void registerScripted(
        ResourceLocation scoreId,
        BiConsumer<EntityLivingBase, ChestCavityInstance> activation
    ) {
        if (scoreId != null && activation != null) {
            ABILITIES.put(scoreId, activation);
        }
    }

    private static void activateCreepy(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        if (chestCavity.getOrganScore(CCOrganScores.CREEPY) < 1.0F
            || entity.isPotionActive(CCStatusEffects.EXPLOSION_COOLDOWN)) {
            return;
        }

        float explosionYield = chestCavity.getOrganScore(CCOrganScores.EXPLOSIVE);
        ChestCavityUtil.destroyOrgansWithKey(chestCavity, CCOrganScores.EXPLOSIVE);
        CCOrganUtil.explode(entity, explosionYield);
        awardAbility(entity);
        if (entity.isEntityAlive()) {
            entity.addPotionEffect(
                new PotionEffect(CCStatusEffects.EXPLOSION_COOLDOWN, CCConfig.INSTANCE.EXPLOSION_COOLDOWN, 0, false, false)
            );
        }
    }

    private static void activateDragonBreath(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float breath = chestCavity.getOrganScore(CCOrganScores.DRAGON_BREATH);
        CCOrganUtil.addExhaustion(entity, breath * 0.6F);
        if (breath <= 0.0F || entity.isPotionActive(CCStatusEffects.DRAGON_BREATH_COOLDOWN)) {
            return;
        }

        entity.addPotionEffect(
            new PotionEffect(CCStatusEffects.DRAGON_BREATH_COOLDOWN, CCConfig.INSTANCE.DRAGON_BREATH_COOLDOWN, 0, false, false)
        );
        chestCavity.getProjectileQueue().add(CCOrganUtil::spawnDragonBreath);
        awardAbility(entity);
    }

    private static void activateDragonBombs(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int projectiles = (int) chestCavity.getOrganScore(CCOrganScores.DRAGON_BOMBS);
        if (projectiles < 1 || entity.isPotionActive(CCStatusEffects.DRAGON_BOMB_COOLDOWN)) {
            return;
        }
        CCOrganUtil.queueDragonBombs(entity, chestCavity, projectiles);
        awardAbility(entity);
    }

    private static void activateForcefulSpit(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int projectiles = (int) chestCavity.getOrganScore(CCOrganScores.FORCEFUL_SPIT);
        if (projectiles < 1 || entity.isPotionActive(CCStatusEffects.FORCEFUL_SPIT_COOLDOWN)) {
            return;
        }
        CCOrganUtil.queueForcefulSpit(entity, chestCavity, projectiles);
        awardAbility(entity);
    }

    private static void activateFurnacePowered(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int furnacePowered = Math.round(chestCavity.getOrganScore(CCOrganScores.FURNACE_POWERED));
        if (furnacePowered < 1) {
            return;
        }

        HeldItemContext fuel = findFuel(entity);
        if (fuel == null || fuel.burnTime <= 0) {
            return;
        }

        PotionEffect current = entity.getActivePotionEffect(CCStatusEffects.FURNACE_POWER);
        int maxAmplifier = furnacePowered - 1;
        if (current != null && current.getAmplifier() >= maxAmplifier) {
            return;
        }

        int amplifier = current == null ? 0 : Math.min(maxAmplifier, current.getAmplifier() + 1);
        int duration = current == null ? fuel.burnTime : Math.max(current.getDuration(), fuel.burnTime);
        entity.removePotionEffect(CCStatusEffects.FURNACE_POWER);
        entity.addPotionEffect(new PotionEffect(CCStatusEffects.FURNACE_POWER, duration, amplifier, false, false));
        CCOrganUtil.consumeHeldItem(entity, fuel.hand);
        awardAbility(entity);
    }

    private static void activateIronRepair(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float ironRepair =
            chestCavity.getOrganScore(CCOrganScores.IRON_REPAIR)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.IRON_REPAIR);
        if (ironRepair <= 0.0F
            || entity.isPotionActive(CCStatusEffects.IRON_REPAIR_COOLDOWN)
            || entity.getHealth() >= entity.getMaxHealth()) {
            return;
        }

        HeldItemContext material = findIronRepairMaterial(entity);
        if (material == null) {
            return;
        }

        entity.heal(entity.getMaxHealth() * CCConfig.INSTANCE.IRON_REPAIR_PERCENT);
        entity.playSound(net.minecraft.init.SoundEvents.ENTITY_IRONGOLEM_ATTACK, 0.75F, 1.4F);
        entity.addPotionEffect(
            new PotionEffect(
                CCStatusEffects.IRON_REPAIR_COOLDOWN,
                Math.max(1, (int) (CCConfig.INSTANCE.IRON_REPAIR_COOLDOWN / ironRepair)),
                0,
                false,
                false
            )
        );
        CCOrganUtil.consumeHeldItem(entity, material.hand);
        awardAbility(entity);
    }

    private static void activateGhastly(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int ghastly = (int) chestCavity.getOrganScore(CCOrganScores.GHASTLY);
        if (ghastly < 1 || entity.isPotionActive(CCStatusEffects.GHASTLY_COOLDOWN)) {
            return;
        }
        CCOrganUtil.queueGhastlyFireballs(entity, chestCavity, ghastly);
        awardAbility(entity);
    }

    private static void activateGrazing(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float grazing = chestCavity.getOrganScore(CCOrganScores.GRAZING);
        if (grazing <= 0.0F) {
            return;
        }

        net.minecraft.util.math.BlockPos blockPos = entity.getPosition().down();
        boolean ateGrass = false;
        if (entity.world.getBlockState(blockPos).getBlock() == Blocks.GRASS
            || entity.world.getBlockState(blockPos).getBlock() == Blocks.MYCELIUM) {
            entity.world.setBlockState(blockPos, Blocks.DIRT.getDefaultState(), 2);
            ateGrass = true;
        }

        if (!ateGrass) {
            return;
        }

        int duration;
        PotionEffect ruminating = entity.getActivePotionEffect(CCStatusEffects.RUMINATING);
        if (ruminating != null) {
            duration = (int) Math.min(
                CCConfig.INSTANCE.RUMINATION_TIME
                    * CCConfig.INSTANCE.RUMINATION_GRASS_PER_SQUARE
                    * CCConfig.INSTANCE.RUMINATION_SQUARES_PER_STOMACH
                    * grazing,
                ruminating.getDuration()
                    + (CCConfig.INSTANCE.RUMINATION_TIME * CCConfig.INSTANCE.RUMINATION_GRASS_PER_SQUARE)
            );
        } else {
            duration = CCConfig.INSTANCE.RUMINATION_TIME * CCConfig.INSTANCE.RUMINATION_GRASS_PER_SQUARE;
        }

        entity.addPotionEffect(new PotionEffect(CCStatusEffects.RUMINATING, duration, 0, false, false));
        awardAbility(entity);
    }

    private static void activatePyromancy(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int pyromancy = (int) chestCavity.getOrganScore(CCOrganScores.PYROMANCY);
        if (pyromancy < 1 || entity.isPotionActive(CCStatusEffects.PYROMANCY_COOLDOWN)) {
            return;
        }
        CCOrganUtil.queuePyromancyFireballs(entity, chestCavity, pyromancy);
        awardAbility(entity);
    }

    private static void activateShulkerBullets(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        int shulkerBullets = (int) chestCavity.getOrganScore(CCOrganScores.SHULKER_BULLETS);
        if (shulkerBullets < 1 || entity.isPotionActive(CCStatusEffects.SHULKER_BULLET_COOLDOWN)) {
            return;
        }
        CCOrganUtil.queueShulkerBullets(entity, chestCavity, shulkerBullets);
        awardAbility(entity);
    }

    private static void activateSilk(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        float silk = chestCavity.getOrganScore(CCOrganScores.SILK);
        if (silk <= 0.0F || entity.isPotionActive(CCStatusEffects.SILK_COOLDOWN)) {
            return;
        }

        if (CCOrganUtil.spinWeb(entity, chestCavity, silk)) {
            entity.addPotionEffect(new PotionEffect(CCStatusEffects.SILK_COOLDOWN, CCConfig.INSTANCE.SILK_COOLDOWN, 0, false, false));
            awardAbility(entity);
        }
    }

    private static void awardAbility(EntityLivingBase entity) {
        CCAdvancements.triggerAction(entity, CCAdvancements.ACTION_ABILITY_ACTIVATED);
    }

    private static HeldItemContext findFuel(EntityLivingBase entity) {
        HeldItemContext mainHand = heldItemContext(entity, EnumHand.MAIN_HAND);
        if (mainHand.burnTime > 0) {
            return mainHand;
        }

        HeldItemContext offHand = heldItemContext(entity, EnumHand.OFF_HAND);
        return offHand.burnTime > 0 ? offHand : null;
    }

    private static HeldItemContext findIronRepairMaterial(EntityLivingBase entity) {
        HeldItemContext mainHand = heldItemContext(entity, EnumHand.MAIN_HAND);
        if (matchesTag(mainHand.stack, IRON_REPAIR_MATERIAL)) {
            return mainHand;
        }

        HeldItemContext offHand = heldItemContext(entity, EnumHand.OFF_HAND);
        return matchesTag(offHand.stack, IRON_REPAIR_MATERIAL) ? offHand : null;
    }

    private static HeldItemContext heldItemContext(EntityLivingBase entity, EnumHand hand) {
        ItemStack stack = entity.getHeldItem(hand);
        return new HeldItemContext(hand, stack, TileEntityFurnace.getItemBurnTime(stack));
    }

    private static boolean matchesTag(ItemStack stack, ResourceLocation tagId) {
        return !stack.isEmpty() && CCStaticData.getItemTagManager().matches(tagId, stack);
    }

    private static final class HeldItemContext {

        private final EnumHand hand;
        private final ItemStack stack;
        private final int burnTime;

        private HeldItemContext(EnumHand hand, ItemStack stack, int burnTime) {
            this.hand = hand;
            this.stack = stack;
            this.burnTime = burnTime;
        }
    }
}
