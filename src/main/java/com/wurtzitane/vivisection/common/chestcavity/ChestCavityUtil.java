package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.AbstractChestCavityType;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentDefinition;
import com.wurtzitane.vivisection.common.data.EquipmentAugmentManager;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;
import com.wurtzitane.vivisection.common.data.OrganPowerManager;
import com.wurtzitane.vivisection.common.data.OrganSynergyDefinition;
import com.wurtzitane.vivisection.common.data.OrganSynergyManager;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadDefinition;
import com.wurtzitane.vivisection.common.data.ProjectilePayloadManager;
import com.wurtzitane.vivisection.common.event.CCOrganOnHitCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganAddStatusEffectCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganTickCallbacks;
import com.wurtzitane.vivisection.common.event.CCOrganUpdateCallbacks;
import com.wurtzitane.vivisection.common.event.OrganOnHitContext;
import com.wurtzitane.vivisection.common.event.OrganOnHitListener;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.util.CCOrganUtil;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;

public final class ChestCavityUtil {

    public static final String COMPATIBILITY_TAG = "chestcavity:organ_compatibility";
    private static final int VANILLA_MAX_AIR = 300;

    private static final DecimalFormat SCORE_FORMAT =
        new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));

    private ChestCavityUtil() {
    }

    public static boolean isEffectivelyOpened(ChestCavityInstance chestCavity) {
        return chestCavity.isOpened() || !chestCavity.getChestCavityType().isPlayerChestCavity();
    }

    public static boolean isChestObstructed(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        ItemStack chestStack = getChestEquipmentSafely(entity);
        if (chestStack.isEmpty()) {
            return false;
        }
        EquipmentAugmentDefinition augment = EquipmentAugmentManager.resolve(chestStack, EntityEquipmentSlot.CHEST);
        return augment == null || augment.isObstructsOpening();
    }

    /**
     * Some 1.12 subclasses do not initialize their equipment containers until after
     * {@link net.minecraft.entity.EntityLivingBase} construction finishes. Vivisection
     * attaches the chest-cavity instance during that base-class constructor, so any
     * chest-slot lookup must gracefully treat partially constructed entities as having
     * no augment yet instead of crashing fake players or natural mob spawns.
     */
    public static ItemStack getChestEquipmentSafely(EntityLivingBase entity) {
        if (entity == null) {
            return ItemStack.EMPTY;
        }
        try {
            ItemStack stack = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            return stack == null ? ItemStack.EMPTY : stack;
        } catch (NullPointerException ignored) {
            return ItemStack.EMPTY;
        }
    }

    public static float applyBoneDefense(ChestCavityInstance chestCavity, float damage) {
        float boneDiff =
            (chestCavity.getOrganScore(CCOrganScores.DEFENSE)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.DEFENSE)) / 4.0F;
        return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.BONE_DEFENSE, boneDiff));
    }

    public static int applyBreathInWater(ChestCavityInstance chestCavity, int oldAir, int newAir) {
        if (chestCavity.getOwner() instanceof EntityPlayer && ((EntityPlayer) chestCavity.getOwner()).capabilities.disableDamage) {
            return newAir;
        }
        if (!isEffectivelyOpened(chestCavity)
            || (chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_CAPACITY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.WATERBREATH)
                    == chestCavity.getOrganScore(CCOrganScores.WATERBREATH))) {
            return newAir;
        }

        float airLoss = 1.0F;
        float waterBreath = chestCavity.getOrganScore(CCOrganScores.WATERBREATH);
        if (chestCavity.getOwner().isSprinting()) {
            waterBreath /= 4.0F;
        }
        if (waterBreath > 0.0F) {
            airLoss += (-2.0F * waterBreath);
        }

        if (airLoss > 0.0F) {
            if (oldAir == newAir) {
                airLoss = 0.0F;
            } else {
                float capacity = chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY);
                airLoss *= (oldAir - newAir);
                if (airLoss > 0.0F) {
                    float lungRatio = 20.0F;
                    if (capacity != 0.0F) {
                        lungRatio = Math.min(2.0F / capacity, 20.0F);
                    }
                    airLoss = (airLoss * lungRatio) + chestCavity.getLungRemainder();
                }
            }
        }

        chestCavity.setLungRemainder(airLoss % 1.0F);
        int airResult = Math.min(oldAir - ((int) airLoss), VANILLA_MAX_AIR);
        if (airResult <= -20) {
            airResult = 0;
            chestCavity.setLungRemainder(0.0F);
            if (!chestCavity.getOwner().world.isRemote) {
                chestCavity.getOwner().attackEntityFrom(DamageSource.DROWN, 2.0F);
            }
        }
        return airResult;
    }

    public static int applyBreathOnLand(ChestCavityInstance chestCavity, int oldAir, int airGain) {
        int vanillaAirResult = Math.min(oldAir + airGain, VANILLA_MAX_AIR);
        if (chestCavity.getOwner() instanceof EntityPlayer && ((EntityPlayer) chestCavity.getOwner()).capabilities.disableDamage) {
            return vanillaAirResult;
        }
        if (!isEffectivelyOpened(chestCavity)
            || (chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_RECOVERY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.BREATH_CAPACITY)
                    == chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY)
                && chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.WATERBREATH)
                    == chestCavity.getOrganScore(CCOrganScores.WATERBREATH))) {
            return vanillaAirResult;
        }

        float airLoss = chestCavity.getOwner().isPotionActive(net.minecraft.init.MobEffects.WATER_BREATHING) ? 0.0F : 1.0F;
        float breath = chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY);
        if (chestCavity.getOwner().isSprinting()) {
            breath /= 4.0F;
        }
        if (chestCavity.getOwner().isWet()) {
            breath += chestCavity.getOrganScore(CCOrganScores.WATERBREATH) / 4.0F;
        }
        if (breath > 0.0F) {
            airLoss += (-airGain * breath / 2.0F);
        }

        if (airLoss > 0.0F) {
            int respiration = EnchantmentHelper.getRespirationModifier(chestCavity.getOwner());
            if (chestCavity.getOwner().getRNG().nextInt(respiration + 1) != 0) {
                airLoss = 0.0F;
            } else {
                float capacity = chestCavity.getOrganScore(CCOrganScores.BREATH_CAPACITY);
                float breathRatio = 20.0F;
                if (capacity != 0.0F) {
                    breathRatio = Math.min(2.0F / capacity, 20.0F);
                }
                airLoss = (airLoss * breathRatio) + chestCavity.getLungRemainder();
            }
        } else if (vanillaAirResult == VANILLA_MAX_AIR) {
            return vanillaAirResult;
        }

        chestCavity.setLungRemainder(airLoss % 1.0F);
        int airResult = Math.min(oldAir + airGain - ((int) airLoss), VANILLA_MAX_AIR);
        if (airResult <= -20) {
            airResult = 0;
            chestCavity.setLungRemainder(0.0F);
            if (!chestCavity.getOwner().world.isRemote) {
                chestCavity.getOwner().attackEntityFrom(DamageSource.DROWN, 2.0F);
            }
        }
        return airResult;
    }

    public static float applyDefenses(ChestCavityInstance chestCavity, DamageSource source, float damage) {
        if (!isEffectivelyOpened(chestCavity)) {
            return damage;
        }
        if (attemptArrowDodging(chestCavity, source)) {
            return 0.0F;
        }
        if (!source.isUnblockable()) {
            damage = applyBoneDefense(chestCavity, damage);
        }
        if (source == DamageSource.FALL) {
            damage = applyLeapingToFallDamage(chestCavity, damage);
        }
        if (source == DamageSource.FALL || source == DamageSource.FLY_INTO_WALL) {
            damage = applyImpactResistant(chestCavity, damage);
        }
        if (source.isFireDamage()) {
            damage = applyFireResistant(chestCavity, damage);
        }
        return damage;
    }

    public static float applyFireResistant(ChestCavityInstance chestCavity, float damage) {
        float fireproof = chestCavity.getOrganScore(CCOrganScores.FIRE_RESISTANT);
        if (fireproof > 0.0F) {
            return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.FIREPROOF_DEFENSE, fireproof / 4.0F));
        }
        return damage;
    }

    public static int applyDigestion(ChestCavityInstance chestCavity, float digestion, int hunger) {
        if (digestion == 1.0F) {
            return hunger;
        }
        if (digestion < 0.0F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(net.minecraft.init.MobEffects.NAUSEA, Math.max(1, (int) (-hunger * digestion * 400.0F)))
            );
            return 0;
        }
        return Math.max((int) (hunger * digestion), 1);
    }

    public static float applyNutrition(ChestCavityInstance chestCavity, float nutrition, float saturationModifier) {
        if (nutrition == 4.0F) {
            return saturationModifier;
        }
        if (nutrition < 0.0F) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(
                    net.minecraft.init.MobEffects.HUNGER,
                    Math.max(1, (int) Math.abs(saturationModifier * nutrition * 800.0F))
                )
            );
            return 0.0F;
        }
        return saturationModifier * nutrition / 4.0F;
    }

    public static float applyImpactResistant(ChestCavityInstance chestCavity, float damage) {
        float impactResistant = chestCavity.getOrganScore(CCOrganScores.IMPACT_RESISTANT);
        if (impactResistant > 0.0F) {
            return (float) (damage * Math.pow(1.0F - CCConfig.INSTANCE.IMPACT_DEFENSE, impactResistant / 4.0F));
        }
        return damage;
    }

    public static float applyLeaping(ChestCavityInstance chestCavity, float velocity) {
        float leaping = chestCavity.getOrganScore(CCOrganScores.LEAPING);
        float defaultLeaping = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LEAPING);
        return velocity * Math.max(0.0F, 1.0F + ((leaping - defaultLeaping) * 0.25F));
    }

    public static float applyLeapingToFallDamage(ChestCavityInstance chestCavity, float damage) {
        float leapingDiff =
            chestCavity.getOrganScore(CCOrganScores.LEAPING)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.LEAPING);
        if (leapingDiff > 0.0F) {
            return Math.max(0.0F, damage - ((leapingDiff * leapingDiff) / 4.0F));
        }
        return damage;
    }

    public static float applyNervesToMining(ChestCavityInstance chestCavity, float miningProgress) {
        float defaultNerves = chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.NERVES);
        if (defaultNerves == 0.0F) {
            return miningProgress;
        }
        float nervesDiff = chestCavity.getOrganScore(CCOrganScores.NERVES) - defaultNerves;
        return miningProgress * (1.0F + (CCConfig.INSTANCE.NERVES_HASTE * nervesDiff));
    }

    public static float applyEnduranceToExhaustion(ChestCavityInstance chestCavity, float exhaustion) {
        float enduranceDiff =
            chestCavity.getOrganScore(CCOrganScores.ENDURANCE)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.ENDURANCE);
        if (enduranceDiff == 0.0F) {
            return exhaustion;
        }
        if (enduranceDiff > 0.0F) {
            return exhaustion / (1.0F + (enduranceDiff / 2.0F));
        }
        return exhaustion * (1.0F - (enduranceDiff / 2.0F));
    }

    public static int applySpleenMetabolism(ChestCavityInstance chestCavity, int foodTimer) {
        if (!isEffectivelyOpened(chestCavity)) {
            return foodTimer;
        }

        float metabolismDiff =
            chestCavity.getOrganScore(CCOrganScores.METABOLISM)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.METABOLISM);
        if (metabolismDiff == 0.0F) {
            return foodTimer;
        }

        float remainder = chestCavity.getMetabolismRemainder();
        if (metabolismDiff > 0.0F) {
            remainder += metabolismDiff;
            foodTimer += (int) remainder;
        } else {
            remainder += 1.0F - (1.0F / ((-metabolismDiff) + 1.0F));
            foodTimer -= (int) remainder;
        }
        chestCavity.setMetabolismRemainder(remainder % 1.0F);
        return foodTimer;
    }

    public static float applySwimSpeedMultiplier(ChestCavityInstance chestCavity) {
        if (!isEffectivelyOpened(chestCavity)) {
            return 1.0F;
        }
        float speedDiff =
            chestCavity.getOrganScore(CCOrganScores.SWIM_SPEED)
                - chestCavity.getChestCavityType().getDefaultOrganScore(CCOrganScores.SWIM_SPEED);
        if (speedDiff == 0.0F) {
            return 1.0F;
        }
        return Math.max(0.0F, 1.0F + ((speedDiff * CCConfig.INSTANCE.SWIMSPEED_FACTOR) / 8.0F));
    }

    public static boolean attemptArrowDodging(ChestCavityInstance chestCavity, DamageSource source) {
        float dodge = chestCavity.getOrganScore(CCOrganScores.ARROW_DODGING);
        if (dodge == 0.0F || chestCavity.getOwner().isPotionActive(CCStatusEffects.ARROW_DODGE_COOLDOWN) || !source.isProjectile()) {
            return false;
        }
        if (!CCOrganUtil.teleportRandomly(chestCavity.getOwner(), CCConfig.INSTANCE.ARROW_DODGE_DISTANCE / dodge)) {
            return false;
        }
        if (!chestCavity.getOwner().world.isRemote) {
            chestCavity.getOwner().addPotionEffect(
                new PotionEffect(
                    CCStatusEffects.ARROW_DODGE_COOLDOWN,
                    Math.max(1, (int) (CCConfig.INSTANCE.ARROW_DODGE_COOLDOWN / dodge)),
                    0,
                    false,
                    false
                )
            );
        }
        return true;
    }

    public static void evaluateChestCavity(ChestCavityInstance chestCavity) {
        chestCavity.reconcileEquipmentAugment();
        if (chestCavity.isOpened()) {
            ParasiteUtil.initializeInventoryHosts(chestCavity);
        }
        Map<ResourceLocation, Float> organScores = chestCavity.mutableOrganScores();
        Map<ResourceLocation, Float> organPowers = chestCavity.mutableOrganPowers();
        organScores.clear();
        organPowers.clear();
        chestCavity.mutableOnHitListeners().clear();
        chestCavity.mutableResolvedPowers().clear();
        chestCavity.mutableProjectilePayloads().clear();

        chestCavity.getChestCavityType().loadBaseOrganScores(organScores);
        accumulateInventoryScores(
            chestCavity,
            chestCavity.getChestCavityType(),
            chestCavity.isOpened() ? chestCavity.getInventory() : chestCavity.getChestCavityType().getDefaultChestCavity(),
            organScores,
            organPowers,
            true,
            chestCavity.isOpened()
        );
        applyOrganSynergies(
            chestCavity.getChestCavityType(),
            chestCavity.isOpened() ? chestCavity.getInventory() : chestCavity.getChestCavityType().getDefaultChestCavity(),
            organScores,
            organPowers
        );
        applyEquipmentAugmentSupportFloors(chestCavity, organScores);
        rebuildResolvedPowerCache(chestCavity);
        organUpdate(chestCavity);
        ChestCavityEntityAccess.persist(chestCavity);
    }

    public static void determineDefaultOrganScores(AbstractChestCavityType chestCavityType) {
        Map<ResourceLocation, Float> organScores = chestCavityType.getMutableDefaultOrganScores();
        Map<ResourceLocation, Float> organPowers = chestCavityType.getMutableDefaultOrganPowers();
        organScores.clear();
        organPowers.clear();
        chestCavityType.loadBaseOrganScores(organScores);
        accumulateInventoryScores(
            null,
            chestCavityType,
            chestCavityType.getDefaultChestCavity(),
            organScores,
            organPowers,
            false,
            false
        );
        applyOrganSynergies(chestCavityType, chestCavityType.getDefaultChestCavity(), organScores, organPowers);
    }

    public static OrganData lookupOrgan(ItemStack itemStack, ChestCavityType chestCavityType) {
        if (itemStack.isEmpty()) {
            return null;
        }

        OrganData organData = chestCavityType == null ? null : chestCavityType.catchExceptionalOrgan(itemStack);
        if (organData != null) {
            return organData;
        }

        return OrganManager.getEntry(itemStack);
    }

    public static int getCompatibilityLevel(ChestCavityInstance chestCavity, ItemStack itemStack) {
        return getCompatibilityLevel(chestCavity.getCompatibilityId(), itemStack);
    }

    public static int getCompatibilityLevel(UUID compatibilityId, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 1;
        }
        if (EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, itemStack) > 0) {
            return 0;
        }

        int oNegative = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, itemStack);
        int ownership = 0;
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag != null && tag.hasKey(COMPATIBILITY_TAG, 10)) {
            NBTTagCompound compatibilityTag = tag.getCompoundTag(COMPATIBILITY_TAG);
            if (compatibilityTag.hasUniqueId("owner")
                && compatibilityTag.getUniqueId("owner").equals(compatibilityId)) {
                ownership = 2;
            }
        } else {
            ownership = 1;
        }
        return Math.max(oNegative, ownership);
    }

    public static ChestCavityInventory openChestCavity(ChestCavityInstance chestCavity) {
        if (!chestCavity.isOpened()) {
            chestCavity.getInventory().runWithoutCallbacks(() -> {
                chestCavity.setOpenedInternal(true);
                generateChestCavityIfOpened(chestCavity);
            });
        } else {
            evaluateChestCavity(chestCavity);
        }
        return chestCavity.getInventory();
    }

    public static void generateChestCavityIfOpened(ChestCavityInstance chestCavity) {
        if (!chestCavity.isOpened()) {
            return;
        }
        chestCavity.getInventory().runWithoutCallbacks(() ->
            chestCavity.getInventory().copyFrom(chestCavity.getChestCavityType().getDefaultChestCavity())
        );
        chestCavity.getChestCavityType().setOrganCompatibility(chestCavity);
        evaluateChestCavity(chestCavity);
    }

    public static void resetToDefault(ChestCavityInstance chestCavity) {
        if (chestCavity.isOpened()) {
            generateChestCavityIfOpened(chestCavity);
        } else {
            chestCavity.getInventory().runWithoutCallbacks(() ->
                chestCavity.getInventory().copyFrom(chestCavity.getChestCavityType().getDefaultChestCavity())
            );
            evaluateChestCavity(chestCavity);
        }
    }

    public static void clearForbiddenSlots(ChestCavityInstance chestCavity) {
        List<ItemStack> removedStacks = new ArrayList<ItemStack>();
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                if (!chestCavity.getChestCavityType().isSlotForbidden(i)) {
                    continue;
                }
                ItemStack removedStack = chestCavity.getInventory().removeStack(i);
                if (!removedStack.isEmpty()) {
                    removedStacks.add(removedStack);
                }
            }
        });

        if (!removedStacks.isEmpty() && !chestCavity.getOwner().world.isRemote) {
            for (ItemStack removedStack : removedStacks) {
                chestCavity.getOwner().entityDropItem(removedStack, 0.0F);
            }
        }
        evaluateChestCavity(chestCavity);
    }

    public static void drawOrgansFromPile(
        List<ItemStack> organPile,
        int rolls,
        Random random,
        List<ItemStack> loot
    ) {
        for (int i = 0; i < rolls; i++) {
            if (organPile.isEmpty()) {
                return;
            }

            ItemStack rolledItem = organPile.remove(random.nextInt(organPile.size())).copy();
            int count = 1;
            if (rolledItem.getCount() > 1) {
                count += random.nextInt(rolledItem.getMaxStackSize());
            }
            rolledItem.setCount(count);
            loot.add(rolledItem);
        }
    }

    public static void dropUnboundOrgans(ChestCavityInstance chestCavity) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                ItemStack itemStack = chestCavity.getInventory().getStack(i);
                if (!itemStack.isEmpty() && getCompatibilityLevel(chestCavity, itemStack) < 2) {
                    ItemStack removedStack = chestCavity.getInventory().removeStack(i);
                    if (!removedStack.isEmpty() && !chestCavity.getOwner().world.isRemote) {
                        chestCavity.getOwner().entityDropItem(removedStack, 0.0F);
                    }
                }
            }
        });
        evaluateChestCavity(chestCavity);
    }

    public static void onDeath(ChestCavityInstance chestCavity) {
        chestCavity.getChestCavityType().onDeath(chestCavity);
        if (!(chestCavity.getOwner() instanceof EntityPlayer)) {
            return;
        }

        if (!CCConfig.INSTANCE.KEEP_CHEST_CAVITY) {
            Map<Integer, ItemStack> organsToKeep = new HashMap<Integer, ItemStack>();
            for (int i = 0; i < chestCavity.getInventory().size(); i++) {
                ItemStack organ = chestCavity.getInventory().getStack(i);
                if (EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, organ) >= 2) {
                    organsToKeep.put(Integer.valueOf(i), organ.copy());
                }
            }

            chestCavity.setCompatibilityId(UUID.randomUUID());
            generateChestCavityIfOpened(chestCavity);
            chestCavity.getInventory().runWithoutCallbacks(() -> {
                for (Map.Entry<Integer, ItemStack> entry : organsToKeep.entrySet()) {
                    chestCavity.getInventory().setStack(entry.getKey().intValue(), entry.getValue());
                }
            });
        }

        insertWelfareOrgans(chestCavity);
        evaluateChestCavity(chestCavity);
    }

    public static void destroyOrgansWithKey(ChestCavityInstance chestCavity, ResourceLocation scoreId) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
                ItemStack stack = chestCavity.getInventory().getStack(i);
                if (stack.isEmpty()) {
                    continue;
                }

                OrganData organData = lookupOrgan(stack, chestCavity.getChestCavityType());
                if (organData != null && organData.organScores.containsKey(scoreId)) {
                    chestCavity.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
        });
        chestCavity.getInventory().markDirty();
    }

    public static void insertWelfareOrgans(ChestCavityInstance chestCavity) {
        if (chestCavity.getOrganScore(CCOrganScores.HEALTH) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_HEART), 4);
        }
        if (chestCavity.getOrganScore(CCOrganScores.BREATH_RECOVERY) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_LUNG), 3);
        }
        if (chestCavity.getOrganScore(CCOrganScores.NERVES) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(CCItems.ROTTEN_SPINE), 13);
        }
        if (chestCavity.getOrganScore(CCOrganScores.STRENGTH) <= 0.0F) {
            forcefullyAddStack(chestCavity, new ItemStack(Items.ROTTEN_FLESH, 16), 0);
        }
    }

    public static float onHit(
        ChestCavityInstance chestCavity,
        DamageSource source,
        EntityLivingBase target,
        float damage
    ) {
        if (!isEffectivelyOpened(chestCavity)) {
            return damage;
        }

        float currentDamage = damage;
        for (OrganOnHitContext context : chestCavity.mutableOnHitListeners()) {
            currentDamage = context.getListener().onHit(
                source,
                chestCavity.getOwner(),
                target,
                chestCavity,
                context.getOrgan(),
                currentDamage
            );
        }
        currentDamage = CCOrganOnHitCallbacks.dispatch(
            source,
            chestCavity.getOwner(),
            target,
            chestCavity,
            currentDamage
        );
        CCOrganPowerRuntime.applyProjectilePayloads(source, chestCavity.getOwner(), target, chestCavity);
        organUpdate(chestCavity);
        return currentDamage;
    }

    public static void onTick(ChestCavityInstance chestCavity) {
        boolean augmentChanged = chestCavity.reconcileEquipmentAugment();
        if (augmentChanged) {
            evaluateChestCavity(chestCavity);
        }
        if (!isEffectivelyOpened(chestCavity)) {
            return;
        }

        CCOrganTickCallbacks.dispatch(chestCavity.getOwner(), chestCavity);
        CCOrganPowerRuntime.tickPassivePowers(chestCavity.getOwner(), chestCavity);
        if (ParasiteUtil.tickParasites(chestCavity.getOwner(), chestCavity)) {
            evaluateChestCavity(chestCavity);
        }
        organUpdate(chestCavity);
        ChestCavityEntityAccess.persist(chestCavity);
    }

    public static void organUpdate(ChestCavityInstance chestCavity) {
        if (chestCavity.mutableOldOrganScores().equals(chestCavity.mutableOrganScores())
            && chestCavity.mutableOldOrganPowers().equals(chestCavity.mutableOrganPowers())) {
            return;
        }

        CCOrganUpdateCallbacks.dispatch(chestCavity.getOwner(), chestCavity);
        chestCavity.mutableOldOrganScores().clear();
        chestCavity.mutableOldOrganScores().putAll(chestCavity.mutableOrganScores());
        chestCavity.mutableOldOrganPowers().clear();
        chestCavity.mutableOldOrganPowers().putAll(chestCavity.mutableOrganPowers());
    }

    public static void outputOrganScoresString(Consumer<String> output, ChestCavityInstance chestCavity) {
        output.accept(chestCavity.getOwner().getDisplayName().getUnformattedText() + " organ scores:");
        output.accept(
            "active_slots=" + chestCavity.getActiveSlotCount()
                + " dormant_overflow=" + chestCavity.getDormantOverflowCount()
                + " parasites=" + ParasiteUtil.countParasites(chestCavity.getInventory(), true)
                + " augment=" + (chestCavity.getEquipmentAugmentId() == null ? "<none>" : chestCavity.getEquipmentAugmentId())
        );
        for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganScores().entrySet()) {
            output.accept(entry.getKey().getPath() + ": " + SCORE_FORMAT.format(entry.getValue().floatValue()));
        }
        if (!chestCavity.getOrganPowers().isEmpty()) {
            output.accept(chestCavity.getOwner().getDisplayName().getUnformattedText() + " organ powers:");
            for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganPowers().entrySet()) {
                output.accept(entry.getKey().getPath() + ": " + SCORE_FORMAT.format(entry.getValue().floatValue()));
            }
        }
    }

    public static PotionEffect onAddStatusEffect(ChestCavityInstance chestCavity, PotionEffect effect) {
        if (effect == null) {
            return null;
        }
        return CCOrganAddStatusEffectCallbacks.dispatch(chestCavity.getOwner(), chestCavity, effect);
    }

    public static ChestCavityDisplaySnapshot buildDisplaySnapshot(
        ChestCavityType chestCavityType,
        UUID compatibilityId,
        List<ItemStack> stacks,
        int visibleSlotCount,
        ResourceLocation equipmentAugmentId
    ) {
        Map<ResourceLocation, Float> organScores = new LinkedHashMap<ResourceLocation, Float>();
        Map<ResourceLocation, Float> organPowers = new LinkedHashMap<ResourceLocation, Float>();
        chestCavityType.loadBaseOrganScores(organScores);

        ChestCavityInventory temporaryInventory = new ChestCavityInventory();
        temporaryInventory.setVisibleSlotCount(visibleSlotCount);
        for (int i = 0; i < temporaryInventory.physicalSize() && i < stacks.size(); i++) {
            temporaryInventory.setStack(i, stacks.get(i).copy());
        }
        accumulateInventoryScoresForDisplay(chestCavityType, compatibilityId, temporaryInventory, organScores, organPowers);
        applyOrganSynergies(chestCavityType, temporaryInventory, organScores, organPowers);
        applyEquipmentAugmentSupportFloors(equipmentAugmentId, organScores);

        List<ResolvedOrganPower> resolvedPowers = new ArrayList<ResolvedOrganPower>();
        for (Map.Entry<ResourceLocation, Float> entry : organPowers.entrySet()) {
            OrganPowerDefinition definition = OrganPowerManager.get(entry.getKey());
            if (definition == null) {
                continue;
            }
            if (!definition.isShowWhenZero() && Math.abs(entry.getValue().floatValue()) < definition.getMinDisplayValue()) {
                continue;
            }
            resolvedPowers.add(new ResolvedOrganPower(definition, entry.getValue().floatValue()));
        }
        resolvedPowers.sort((left, right) -> {
            int order = Integer.compare(left.getDefinition().getSortOrder(), right.getDefinition().getSortOrder());
            if (order != 0) {
                return order;
            }
            return left.getDefinition().getId().toString().compareTo(right.getDefinition().getId().toString());
        });
        return new ChestCavityDisplaySnapshot(
            Collections.unmodifiableMap(organScores),
            Collections.unmodifiableMap(organPowers),
            Collections.unmodifiableList(resolvedPowers),
            Collections.unmodifiableList(findActiveSynergies(chestCavityType, temporaryInventory)),
            Collections.unmodifiableList(ParasiteUtil.summarizeParasites(temporaryInventory, false))
        );
    }

    private static void accumulateInventoryScores(
        ChestCavityInstance chestCavity,
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers,
        boolean collectLiveEffects,
        boolean applyCompatibility
    ) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack itemStack = inventory.getStack(i);
            OrganData data = lookupOrgan(itemStack, chestCavityType);
            if (data == null) {
                continue;
            }

            float stackScale = Math.min(((float) itemStack.getCount()) / ((float) itemStack.getMaxStackSize()), 1.0F);
            for (Map.Entry<ResourceLocation, Float> entry : data.organScores.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : data.powers.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organPowers);
            }
            ParasiteUtil.applyParasiteModifiers(data, itemStack, organScores, organPowers, stackScale);

            if (collectLiveEffects && chestCavity != null && itemStack.getItem() instanceof OrganOnHitListener) {
                chestCavity.mutableOnHitListeners().add(
                    new OrganOnHitContext(itemStack, (OrganOnHitListener) itemStack.getItem())
                );
            }
            if (collectLiveEffects && chestCavity != null && !data.projectilePayloadIds.isEmpty()) {
                for (ResourceLocation payloadId : data.projectilePayloadIds) {
                    ProjectilePayloadDefinition payload = ProjectilePayloadManager.get(payloadId);
                    if (payload != null) {
                        chestCavity.mutableProjectilePayloads().add(payload);
                    }
                }
            }

            if (applyCompatibility && !data.pseudoOrgan && chestCavity != null && getCompatibilityLevel(chestCavity, itemStack) < 1) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, 1.0F, organScores);
            }
        }
    }

    private static void forcefullyAddStack(ChestCavityInstance chestCavity, ItemStack stack, int slot) {
        chestCavity.getInventory().runWithoutCallbacks(() -> {
            ItemStack replacedStack = chestCavity.getInventory().getStack(slot);
            if (!replacedStack.isEmpty() && !chestCavity.getOwner().world.isRemote) {
                if (chestCavity.getOwner() instanceof EntityPlayer
                    && chestCavity.getOwner().world.getGameRules().getBoolean("keepInventory")
                    && !((EntityPlayer) chestCavity.getOwner()).inventory.addItemStackToInventory(replacedStack.copy())) {
                    chestCavity.getOwner().entityDropItem(replacedStack, 0.0F);
                } else if (!(chestCavity.getOwner() instanceof EntityPlayer)
                    || !chestCavity.getOwner().world.getGameRules().getBoolean("keepInventory")) {
                    chestCavity.getOwner().entityDropItem(replacedStack, 0.0F);
                }
            }
            chestCavity.getInventory().setStack(slot, stack);
        });
        evaluateChestCavity(chestCavity);
    }

    private static void addOrganScore(ResourceLocation scoreId, float value, Map<ResourceLocation, Float> organScores) {
        Float current = organScores.get(scoreId);
        organScores.put(scoreId, Float.valueOf((current == null ? 0.0F : current.floatValue()) + value));
    }

    private static void applyOrganSynergies(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers
    ) {
        Map<ResourceLocation, Integer> organTagCounts = countOrganTags(chestCavityType, inventory);
        for (OrganSynergyDefinition definition : OrganSynergyManager.getAll().values()) {
            int matchedCount = Integer.MAX_VALUE;
            for (ResourceLocation requiredTag : definition.getRequiredTags()) {
                matchedCount = Math.min(matchedCount, organTagCounts.getOrDefault(requiredTag, Integer.valueOf(0)).intValue());
            }
            if (matchedCount == Integer.MAX_VALUE || matchedCount < definition.getMinCount()) {
                continue;
            }

            int instances = 1 + Math.max(0, Math.min(matchedCount, definition.getMaxCount()) - definition.getMinCount());
            for (Map.Entry<ResourceLocation, Float> entry : definition.getScoreBonuses().entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * instances, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : definition.getPowerBonuses().entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * instances, organPowers);
            }
        }
    }

    private static Map<ResourceLocation, Integer> countOrganTags(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory
    ) {
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<ResourceLocation, Integer>();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            OrganData organData = lookupOrgan(stack, chestCavityType);
            if (organData == null) {
                continue;
            }
            for (ResourceLocation organTag : organData.getOrganTags()) {
                counts.put(organTag, Integer.valueOf(counts.getOrDefault(organTag, Integer.valueOf(0)).intValue() + 1));
            }
        }
        return counts;
    }

    private static List<ResourceLocation> findActiveSynergies(
        ChestCavityType chestCavityType,
        ChestCavityInventory inventory
    ) {
        Map<ResourceLocation, Integer> organTagCounts = countOrganTags(chestCavityType, inventory);
        List<ResourceLocation> activeSynergies = new ArrayList<ResourceLocation>();
        for (OrganSynergyDefinition definition : OrganSynergyManager.getAll().values()) {
            int matchedCount = Integer.MAX_VALUE;
            for (ResourceLocation requiredTag : definition.getRequiredTags()) {
                matchedCount = Math.min(matchedCount, organTagCounts.getOrDefault(requiredTag, Integer.valueOf(0)).intValue());
            }
            if (matchedCount != Integer.MAX_VALUE && matchedCount >= definition.getMinCount()) {
                activeSynergies.add(definition.getId());
            }
        }
        return activeSynergies;
    }

    private static void applyEquipmentAugmentSupportFloors(
        ChestCavityInstance chestCavity,
        Map<ResourceLocation, Float> organScores
    ) {
        if (chestCavity == null) {
            return;
        }
        EquipmentAugmentDefinition augment = EquipmentAugmentManager.resolve(
            getChestEquipmentSafely(chestCavity.getOwner()),
            EntityEquipmentSlot.CHEST
        );
        applyEquipmentAugmentSupportFloors(augment, organScores);
    }

    private static void applyEquipmentAugmentSupportFloors(
        ResourceLocation equipmentAugmentId,
        Map<ResourceLocation, Float> organScores
    ) {
        applyEquipmentAugmentSupportFloors(
            equipmentAugmentId == null ? null : EquipmentAugmentManager.getAll().get(equipmentAugmentId),
            organScores
        );
    }

    private static void applyEquipmentAugmentSupportFloors(
        EquipmentAugmentDefinition augment,
        Map<ResourceLocation, Float> organScores
    ) {
        if (augment == null) {
            return;
        }
        for (Map.Entry<ResourceLocation, Float> entry : augment.getSupportFloors().entrySet()) {
            Float current = organScores.get(entry.getKey());
            if (current == null || current.floatValue() < entry.getValue().floatValue()) {
                organScores.put(entry.getKey(), Float.valueOf(entry.getValue().floatValue()));
            }
        }
    }

    private static void accumulateInventoryScoresForDisplay(
        ChestCavityType chestCavityType,
        UUID compatibilityId,
        ChestCavityInventory inventory,
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers
    ) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack itemStack = inventory.getStack(i);
            OrganData data = lookupOrgan(itemStack, chestCavityType);
            if (data == null) {
                continue;
            }

            float stackScale = Math.min(((float) itemStack.getCount()) / ((float) itemStack.getMaxStackSize()), 1.0F);
            for (Map.Entry<ResourceLocation, Float> entry : data.organScores.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organScores);
            }
            for (Map.Entry<ResourceLocation, Float> entry : data.powers.entrySet()) {
                addOrganScore(entry.getKey(), entry.getValue().floatValue() * stackScale, organPowers);
            }
            ParasiteUtil.applyParasiteModifiers(data, itemStack, organScores, organPowers, stackScale);
            if (!data.pseudoOrgan && getCompatibilityLevel(compatibilityId, itemStack) < 1) {
                addOrganScore(CCOrganScores.INCOMPATIBILITY, 1.0F, organScores);
            }
        }
    }

    private static void rebuildResolvedPowerCache(ChestCavityInstance chestCavity) {
        List<ResolvedOrganPower> resolvedPowers = chestCavity.mutableResolvedPowers();
        resolvedPowers.clear();
        for (Map.Entry<ResourceLocation, Float> entry : chestCavity.getOrganPowers().entrySet()) {
            OrganPowerDefinition definition = OrganPowerManager.get(entry.getKey());
            if (definition == null) {
                continue;
            }
            if (!definition.isShowWhenZero() && Math.abs(entry.getValue().floatValue()) < definition.getMinDisplayValue()) {
                continue;
            }
            resolvedPowers.add(new ResolvedOrganPower(definition, entry.getValue().floatValue()));
        }
        resolvedPowers.sort((left, right) -> {
            int order = Integer.compare(left.getDefinition().getSortOrder(), right.getDefinition().getSortOrder());
            if (order != 0) {
                return order;
            }
            return left.getDefinition().getId().toString().compareTo(right.getDefinition().getId().toString());
        });
    }

    public static void applyPersonalCompatibility(ChestCavityInstance chestCavity) {
        for (int i = 0; i < chestCavity.getInventory().physicalSize(); i++) {
            ItemStack itemStack = chestCavity.getInventory().getStack(i);
            if (itemStack.isEmpty()) {
                continue;
            }
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("owner", chestCavity.getCompatibilityId());
            tag.setString("name", chestCavity.getOwner().getDisplayName().getUnformattedText());
            itemStack.setTagInfo(COMPATIBILITY_TAG, tag);
        }
    }

    public static void applyGeneratedCompatibility(ChestCavityInstance chestCavity) {
        applyPersonalCompatibility(chestCavity);
        if (chestCavity.getChestCavityType().isPlayerChestCavity()) {
            return;
        }

        int universalOrgans = 0;
        Random random = chestCavity.getOwner().getRNG();
        if (chestCavity.getChestCavityType().isBossChestCavity()) {
            universalOrgans = 3 + random.nextInt(2) + random.nextInt(2);
        } else if (random.nextFloat() < CCConfig.INSTANCE.UNIVERSAL_DONOR_RATE) {
            universalOrgans = 1 + random.nextInt(3) + random.nextInt(3);
        }

        while (universalOrgans > 0) {
            int index = random.nextInt(chestCavity.getInventory().physicalSize());
            ItemStack itemStack = chestCavity.getInventory().getStack(index);
            if (!itemStack.isEmpty() && OrganManager.isTrueOrgan(itemStack)) {
                NBTTagCompound tag = itemStack.getTagCompound();
                if (tag != null) {
                    tag.removeTag(COMPATIBILITY_TAG);
                    if (tag.isEmpty()) {
                        itemStack.setTagCompound(null);
                    }
                }
            }
            universalOrgans--;
        }
    }
}
