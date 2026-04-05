package com.wurtzitane.vivisection.common.preservation;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.PreservationProfileManager;
import com.wurtzitane.vivisection.common.event.CCPreservationCallbacks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

public final class PreservationReconciler {

    public static final String ROOT_TAG = "VivisectionPreservation";
    public static final String PROFILE_TAG = "Profile";
    public static final String AGE_TAG = "Age";
    public static final String LAST_TIME_TAG = "LastTime";
    public static final String DECAY_TARGET_TAG = "DecayTarget";
    public static final String DECAY_META_TAG = "DecayMeta";
    public static final String DECAY_TICKS_TAG = "DecayTicks";
    public static final String CONTAMINATED_TAG = "Contaminated";
    public static final String BIOLOGY_SUSPENDED_TAG = "BiologySuspended";
    public static final String LAST_FROZEN_TAG = "LastFrozen";
    public static final String LAST_FROZEN_TIER_TAG = "LastFrozenTier";
    public static final String FREEZE_CYCLES_TAG = "FreezeCycles";
    public static final String INTEGRITY_LOSS_TAG = "IntegrityLoss";
    private static final String SCHEMA_TAG = "Schema";
    private static final int SCHEMA_VERSION = 2;

    private PreservationReconciler() {
    }

    public static ItemStack reconcile(ItemStack originalStack, World world, MedicalStorageTier storageTier) {
        return reconcile(originalStack, world, storageTier, 1.0F);
    }

    public static ItemStack reconcile(ItemStack originalStack, World world, MedicalStorageTier storageTier, float rateMultiplier) {
        if (!CCConfig.INSTANCE.PRESERVATION_ENABLED || originalStack.isEmpty() || world == null || world.isRemote) {
            return originalStack;
        }

        OrganData organData = OrganManager.getEntry(originalStack);
        if (organData == null) {
            return originalStack;
        }

        ItemStack workingStack = originalStack;
        NBTTagCompound rootTag = getOrCreateRoot(workingStack);
        initializeTrackingData(workingStack, organData, rootTag, world.getTotalWorldTime());
        updateStorageMetadata(rootTag, storageTier);

        PreservationProfile profile = PreservationProfileManager.resolveFor(workingStack, organData);
        if (profile == null) {
            return CCPreservationCallbacks.dispatch(originalStack, workingStack, world, storageTier);
        }

        if (profile.isStable()) {
            rootTag.setDouble(AGE_TAG, isLegacyRuinedOrgan(workingStack) ? rootTag.getLong(DECAY_TICKS_TAG) : 0.0D);
            rootTag.setLong(LAST_TIME_TAG, world.getTotalWorldTime());
            return CCPreservationCallbacks.dispatch(originalStack, workingStack, world, storageTier);
        }

        long lastTime = rootTag.getLong(LAST_TIME_TAG);
        long now = world.getTotalWorldTime();
        long delta = Math.max(0L, now - lastTime);
        double age = rootTag.getDouble(AGE_TAG);
        age += delta * MedicalStorageRules.getPreservationRate(storageTier) * Math.max(0.0F, rateMultiplier);

        long decayTicks = rootTag.hasKey(DECAY_TICKS_TAG) ? rootTag.getLong(DECAY_TICKS_TAG) : profile.getDecayTicks();
        rootTag.setDouble(AGE_TAG, age);
        rootTag.setLong(LAST_TIME_TAG, now);

        ItemStack resolvedStack = workingStack;
        if (determineBand(profile, age, decayTicks) == FreshnessBand.RUINED) {
            resolvedStack = createRuinedStack(workingStack, profile, rootTag);
            if (CCConfig.INSTANCE.getData().debug.logPreservationReconciliation && resolvedStack != workingStack) {
                Vivisection.LOGGER.info("Ruined organ {} -> {}", workingStack, resolvedStack);
            }
        }
        return CCPreservationCallbacks.dispatch(originalStack, resolvedStack, world, storageTier);
    }

    public static void reconcileInventory(NonNullList<ItemStack> stacks, World world, MedicalStorageTier storageTier) {
        if (stacks == null) {
            return;
        }
        for (int i = 0; i < stacks.size(); i++) {
            stacks.set(i, reconcile(stacks.get(i), world, storageTier));
        }
    }

    public static void reconcileHandler(IItemHandler handler, World world, MedicalStorageTier storageTier) {
        if (handler == null) {
            return;
        }
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            ItemStack reconciled = reconcile(stack, world, storageTier);
            if (reconciled != stack && handler instanceof net.minecraftforge.items.IItemHandlerModifiable) {
                ((net.minecraftforge.items.IItemHandlerModifiable) handler).setStackInSlot(i, reconciled);
            }
        }
    }

    public static void reconcilePlayerInventory(EntityPlayer player) {
        if (player == null || player.world == null || player.world.isRemote || !CCConfig.INSTANCE.RECONCILE_PLAYER_INVENTORIES) {
            return;
        }
        reconcileInventory(player.inventory.mainInventory, player.world, MedicalStorageTier.NONE);
        reconcileInventory(player.inventory.armorInventory, player.world, MedicalStorageTier.NONE);
        reconcileInventory(player.inventory.offHandInventory, player.world, MedicalStorageTier.NONE);
    }

    public static PreservationState getState(ItemStack stack) {
        if (!CCConfig.INSTANCE.PRESERVATION_ENABLED || stack.isEmpty() || !OrganManager.hasEntry(stack)) {
            return new PreservationState(false, null, 0.0D, 0L, FreshnessBand.STABLE, true, false, false, false, 0, 0.0F);
        }
        NBTTagCompound rootTag = getRoot(stack);
        OrganData organData = OrganManager.getEntry(stack);
        PreservationProfile profile = PreservationProfileManager.resolveFor(stack, organData);
        if (profile == null && !isLegacyRuinedOrgan(stack)) {
            return new PreservationState(false, null, 0.0D, 0L, FreshnessBand.STABLE, true, false, false, false, 0, 0.0F);
        }

        double age = rootTag == null ? 0.0D : rootTag.getDouble(AGE_TAG);
        long decayTicks = rootTag != null && rootTag.hasKey(DECAY_TICKS_TAG)
            ? rootTag.getLong(DECAY_TICKS_TAG)
            : (profile == null ? 0L : profile.getDecayTicks());
        FreshnessBand band = isLegacyRuinedOrgan(stack)
            ? FreshnessBand.RUINED
            : determineBand(profile, age, decayTicks);
        boolean preserved = rootTag != null && rootTag.getLong(LAST_TIME_TAG) > 0L;
        boolean contaminated = rootTag != null && rootTag.getBoolean(CONTAMINATED_TAG);
        boolean suspended = rootTag != null && rootTag.getBoolean(BIOLOGY_SUSPENDED_TAG);
        int freezeCycles = rootTag == null ? 0 : rootTag.getInteger(FREEZE_CYCLES_TAG);
        float integrityLoss = rootTag == null ? 0.0F : rootTag.getFloat(INTEGRITY_LOSS_TAG);
        return new PreservationState(
            true,
            profile == null ? null : profile.getId(),
            age,
            decayTicks,
            band,
            profile != null && profile.isStable() && !isLegacyRuinedOrgan(stack),
            preserved,
            contaminated,
            suspended,
            freezeCycles,
            integrityLoss
        );
    }

    public static boolean isContaminated(ItemStack stack) {
        NBTTagCompound root = getRoot(stack);
        return root != null && root.getBoolean(CONTAMINATED_TAG);
    }

    public static void setContaminated(ItemStack stack, boolean contaminated) {
        if (stack.isEmpty()) {
            return;
        }
        getOrCreateRoot(stack).setBoolean(CONTAMINATED_TAG, contaminated);
    }

    public static boolean isBiologySuspended(ItemStack stack) {
        NBTTagCompound root = getRoot(stack);
        return root != null && root.getBoolean(BIOLOGY_SUSPENDED_TAG);
    }

    public static ItemStack shiftAgeFraction(ItemStack stack, World world, float fractionDelta) {
        if (stack.isEmpty() || world == null || world.isRemote || fractionDelta == 0.0F) {
            return stack;
        }
        OrganData organData = OrganManager.getEntry(stack);
        if (organData == null) {
            return stack;
        }

        NBTTagCompound rootTag = getOrCreateRoot(stack);
        initializeTrackingData(stack, organData, rootTag, world.getTotalWorldTime());
        PreservationProfile profile = PreservationProfileManager.resolveFor(stack, organData);
        if (profile == null || profile.isStable()) {
            return stack;
        }

        long decayTicks = rootTag.hasKey(DECAY_TICKS_TAG) ? rootTag.getLong(DECAY_TICKS_TAG) : profile.getDecayTicks();
        if (decayTicks <= 0L) {
            return stack;
        }

        double adjustedAge = rootTag.getDouble(AGE_TAG) + (fractionDelta * (double) decayTicks);
        if (adjustedAge < 0.0D) {
            adjustedAge = 0.0D;
        }
        rootTag.setDouble(AGE_TAG, adjustedAge);
        rootTag.setLong(LAST_TIME_TAG, world.getTotalWorldTime());

        if (determineBand(profile, adjustedAge, decayTicks) == FreshnessBand.RUINED) {
            return createRuinedStack(stack, profile, rootTag);
        }
        return stack;
    }

    public static float getIntegrityLoss(ItemStack stack) {
        NBTTagCompound root = getRoot(stack);
        return root == null ? 0.0F : root.getFloat(INTEGRITY_LOSS_TAG);
    }

    public static void applyIntegrityLoss(ItemStack stack, float amount) {
        if (stack.isEmpty() || amount <= 0.0F) {
            return;
        }
        NBTTagCompound root = getOrCreateRoot(stack);
        root.setFloat(INTEGRITY_LOSS_TAG, clampIntegrity(root.getFloat(INTEGRITY_LOSS_TAG) + amount));
    }

    public static String describeStorage(MedicalStorageTier tier) {
        switch (tier) {
            case ORGAN_BOX:
                return "organ_box";
            case FRIDGE:
                return "fridge";
            case FREEZER:
                return "freezer";
            case GT_SUPER_FREEZER:
                return "gt_super_freezer";
            case GT_QUANTUM_FREEZER:
                return "gt_quantum_freezer";
            case NONE:
            default:
                return "ambient";
        }
    }

    public static boolean isLegacyRuinedOrgan(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }
        String path = stack.getItem().getRegistryName().getPath();
        return path.startsWith("rotten_") || path.startsWith("withered_");
    }

    private static FreshnessBand determineBand(PreservationProfile profile, double age, long decayTicks) {
        if (profile == null || profile.isStable()) {
            return FreshnessBand.STABLE;
        }
        if (decayTicks <= 0L) {
            return FreshnessBand.STABLE;
        }
        double fraction = age / (double) decayTicks;
        if (fraction >= 1.0D) {
            return FreshnessBand.RUINED;
        }
        if (fraction >= 0.70D) {
            return FreshnessBand.NECROTIC;
        }
        if (fraction >= 0.45D) {
            return FreshnessBand.SPOILING;
        }
        if (fraction >= 0.20D) {
            return FreshnessBand.AGING;
        }
        return FreshnessBand.FRESH;
    }

    private static void initializeTrackingData(ItemStack stack, OrganData organData, NBTTagCompound rootTag, long worldTime) {
        if (!rootTag.hasKey(SCHEMA_TAG)) {
            rootTag.setInteger(SCHEMA_TAG, SCHEMA_VERSION);
        }
        if (!rootTag.hasKey(LAST_TIME_TAG)) {
            rootTag.setLong(LAST_TIME_TAG, worldTime);
        }

        PreservationProfile profile = PreservationProfileManager.resolveFor(stack, organData);
        if (profile == null) {
            return;
        }

        if (!rootTag.hasKey(PROFILE_TAG)) {
            rootTag.setString(PROFILE_TAG, profile.getId().toString());
        }
        if (!rootTag.hasKey(DECAY_TICKS_TAG)) {
            rootTag.setLong(DECAY_TICKS_TAG, profile.getDecayTicks());
        }
        if (profile.getDecayTargetItemId() != null && !rootTag.hasKey(DECAY_TARGET_TAG)) {
            rootTag.setString(DECAY_TARGET_TAG, profile.getDecayTargetItemId().toString());
            rootTag.setInteger(DECAY_META_TAG, profile.getDecayTargetMeta());
        }
        if (!rootTag.hasKey(AGE_TAG)) {
            rootTag.setDouble(AGE_TAG, isLegacyRuinedOrgan(stack) ? profile.getDecayTicks() : 0.0D);
        }
        if (!rootTag.hasKey(FREEZE_CYCLES_TAG)) {
            rootTag.setInteger(FREEZE_CYCLES_TAG, 0);
        }
        if (!rootTag.hasKey(INTEGRITY_LOSS_TAG)) {
            rootTag.setFloat(INTEGRITY_LOSS_TAG, 0.0F);
        }
        if (!rootTag.hasKey(CONTAMINATED_TAG)) {
            rootTag.setBoolean(CONTAMINATED_TAG, false);
        }
    }

    private static void updateStorageMetadata(NBTTagCompound rootTag, MedicalStorageTier storageTier) {
        boolean freezing = storageTier == MedicalStorageTier.FREEZER
            || storageTier == MedicalStorageTier.GT_SUPER_FREEZER
            || storageTier == MedicalStorageTier.GT_QUANTUM_FREEZER;
        boolean wasFrozen = rootTag.getBoolean(LAST_FROZEN_TAG);
        String lastFrozenTier = rootTag.getString(LAST_FROZEN_TIER_TAG);

        if (wasFrozen && !freezing) {
            rootTag.setInteger(FREEZE_CYCLES_TAG, rootTag.getInteger(FREEZE_CYCLES_TAG) + 1);
            rootTag.setFloat(
                INTEGRITY_LOSS_TAG,
                clampIntegrity(rootTag.getFloat(INTEGRITY_LOSS_TAG) + getFreezeLoss(lastFrozenTier))
            );
        }

        rootTag.setBoolean(LAST_FROZEN_TAG, freezing);
        rootTag.setBoolean(BIOLOGY_SUSPENDED_TAG, freezing && CCConfig.INSTANCE.FREEZER_SUSPENDS_PARASITES);
        if (freezing) {
            rootTag.setString(LAST_FROZEN_TIER_TAG, storageTier.name());
        }
    }

    private static float getFreezeLoss(String tierName) {
        if (MedicalStorageTier.GT_QUANTUM_FREEZER.name().equals(tierName)) {
            return 0.0F;
        }
        if (MedicalStorageTier.GT_SUPER_FREEZER.name().equals(tierName)) {
            return CCConfig.INSTANCE.THAW_INTEGRITY_LOSS * 0.5F;
        }
        return CCConfig.INSTANCE.THAW_INTEGRITY_LOSS;
    }

    private static float clampIntegrity(float integrityLoss) {
        if (integrityLoss < 0.0F) {
            return 0.0F;
        }
        if (integrityLoss > 0.85F) {
            return 0.85F;
        }
        return integrityLoss;
    }

    private static ItemStack createRuinedStack(ItemStack sourceStack, PreservationProfile profile, NBTTagCompound rootTag) {
        ResourceLocation targetId = profile.getDecayTargetItemId();
        if (targetId == null) {
            rootTag.setDouble(AGE_TAG, Math.max(rootTag.getDouble(AGE_TAG), profile.getDecayTicks()));
            return sourceStack;
        }
        Item targetItem = Item.REGISTRY.getObject(targetId);
        if (targetItem == null) {
            rootTag.setDouble(AGE_TAG, Math.max(rootTag.getDouble(AGE_TAG), profile.getDecayTicks()));
            return sourceStack;
        }

        ItemStack ruined = new ItemStack(targetItem, sourceStack.getCount(), profile.getDecayTargetMeta());
        NBTTagCompound sourceTag = sourceStack.getTagCompound();
        if (sourceTag != null) {
            ruined.setTagCompound(sourceTag.copy());
        }
        NBTTagCompound ruinedRoot = getOrCreateRoot(ruined);
        ruinedRoot.setInteger(SCHEMA_TAG, SCHEMA_VERSION);
        ruinedRoot.setDouble(AGE_TAG, profile.getDecayTicks());
        ruinedRoot.setLong(LAST_TIME_TAG, rootTag.getLong(LAST_TIME_TAG));
        ruinedRoot.setString(PROFILE_TAG, profile.getId().toString());
        ruinedRoot.setLong(DECAY_TICKS_TAG, profile.getDecayTicks());
        ruinedRoot.setBoolean(CONTAMINATED_TAG, rootTag.getBoolean(CONTAMINATED_TAG));
        ruinedRoot.setBoolean(BIOLOGY_SUSPENDED_TAG, rootTag.getBoolean(BIOLOGY_SUSPENDED_TAG));
        ruinedRoot.setBoolean(LAST_FROZEN_TAG, rootTag.getBoolean(LAST_FROZEN_TAG));
        ruinedRoot.setString(LAST_FROZEN_TIER_TAG, rootTag.getString(LAST_FROZEN_TIER_TAG));
        ruinedRoot.setInteger(FREEZE_CYCLES_TAG, rootTag.getInteger(FREEZE_CYCLES_TAG));
        ruinedRoot.setFloat(INTEGRITY_LOSS_TAG, rootTag.getFloat(INTEGRITY_LOSS_TAG));
        if (profile.getDecayTargetItemId() != null) {
            ruinedRoot.setString(DECAY_TARGET_TAG, profile.getDecayTargetItemId().toString());
            ruinedRoot.setInteger(DECAY_META_TAG, profile.getDecayTargetMeta());
        }
        return ruined;
    }

    private static NBTTagCompound getRoot(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(ROOT_TAG, 10)) {
            return null;
        }
        return tag.getCompoundTag(ROOT_TAG);
    }

    private static NBTTagCompound getOrCreateRoot(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if (!tag.hasKey(ROOT_TAG, 10)) {
            tag.setTag(ROOT_TAG, new NBTTagCompound());
        }
        return tag.getCompoundTag(ROOT_TAG);
    }
}
