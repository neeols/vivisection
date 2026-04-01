package com.wurtzitane.vivisection.common.preservation;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.PreservationProfileManager;
import com.wurtzitane.vivisection.common.event.CCPreservationCallbacks;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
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
    private static final String PROFILE_TAG = "Profile";
    private static final String AGE_TAG = "Age";
    private static final String LAST_TIME_TAG = "LastTime";
    private static final String DECAY_TARGET_TAG = "DecayTarget";
    private static final String DECAY_META_TAG = "DecayMeta";
    private static final String DECAY_TICKS_TAG = "DecayTicks";
    private static final String SCHEMA_TAG = "Schema";
    private static final int SCHEMA_VERSION = 1;

    private PreservationReconciler() {
    }

    public static ItemStack reconcile(ItemStack originalStack, World world, MedicalStorageTier storageTier) {
        if (!CCConfig.INSTANCE.PRESERVATION_ENABLED || originalStack.isEmpty() || world == null || world.isRemote) {
            return originalStack;
        }

        OrganData organData = OrganManager.getEntry(originalStack);
        if (organData == null) {
            return originalStack;
        }

        ItemStack workingStack = originalStack;
        ItemStack resolvedStack = workingStack;
        NBTTagCompound rootTag = getOrCreateRoot(workingStack);
        initializeTrackingData(workingStack, organData, rootTag, world.getTotalWorldTime());

        PreservationProfile profile = PreservationProfileManager.resolveFor(workingStack, organData);
        if (profile == null) {
            return CCPreservationCallbacks.dispatch(originalStack, workingStack, world, storageTier);
        }
        if (profile.isStable()) {
            rootTag.setDouble(AGE_TAG, 0.0D);
            rootTag.setLong(LAST_TIME_TAG, world.getTotalWorldTime());
            return CCPreservationCallbacks.dispatch(originalStack, workingStack, world, storageTier);
        }

        long lastTime = rootTag.getLong(LAST_TIME_TAG);
        long now = world.getTotalWorldTime();
        long delta = Math.max(0L, now - lastTime);
        double age = rootTag.getDouble(AGE_TAG);
        age += delta * MedicalStorageRules.getPreservationRate(storageTier);

        long decayTicks = rootTag.hasKey(DECAY_TICKS_TAG) ? rootTag.getLong(DECAY_TICKS_TAG) : profile.getDecayTicks();
        rootTag.setDouble(AGE_TAG, age);
        rootTag.setLong(LAST_TIME_TAG, now);

        if (decayTicks > 0L && age >= decayTicks) {
            ItemStack decayed = createDecayedStack(workingStack, profile, rootTag);
            ParasiteUtil.onDecayConversion(decayed, world);
            if (CCConfig.INSTANCE.getData().debug.logPreservationReconciliation) {
                Vivisection.LOGGER.info("Decayed organ {} -> {}", workingStack, decayed);
            }
            resolvedStack = decayed;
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
            return new PreservationState(false, null, 0.0D, 0L, FreshnessBand.STABLE, true, false);
        }
        NBTTagCompound rootTag = getRoot(stack);
        OrganData organData = OrganManager.getEntry(stack);
        PreservationProfile profile = PreservationProfileManager.resolveFor(stack, organData);
        if (profile == null) {
            return new PreservationState(false, null, 0.0D, 0L, FreshnessBand.STABLE, true, false);
        }
        double age = rootTag == null ? 0.0D : rootTag.getDouble(AGE_TAG);
        long decayTicks = rootTag != null && rootTag.hasKey(DECAY_TICKS_TAG) ? rootTag.getLong(DECAY_TICKS_TAG) : profile.getDecayTicks();
        FreshnessBand band = determineBand(profile, age, decayTicks);
        boolean preserved = rootTag != null && rootTag.getLong(LAST_TIME_TAG) > 0L;
        return new PreservationState(true, profile.getId(), age, decayTicks, band, profile.isStable(), preserved);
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

    private static FreshnessBand determineBand(PreservationProfile profile, double age, long decayTicks) {
        if (profile.isStable()) {
            return FreshnessBand.STABLE;
        }
        if (decayTicks <= 0L) {
            return FreshnessBand.STABLE;
        }
        double remaining = 1.0D - (age / (double) decayTicks);
        if (remaining <= 0.0D) {
            return FreshnessBand.DECAYED;
        }
        if (remaining <= 0.33D) {
            return FreshnessBand.SPOILING;
        }
        if (remaining <= 0.66D) {
            return FreshnessBand.AGEING;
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
            rootTag.setDouble(AGE_TAG, CCConfig.INSTANCE.INITIALIZE_LEGACY_ORGANS_AS_FRESH ? 0.0D : 0.0D);
        }
    }

    private static ItemStack createDecayedStack(ItemStack sourceStack, PreservationProfile profile, NBTTagCompound rootTag) {
        ResourceLocation targetId = profile.getDecayTargetItemId();
        if (targetId == null) {
            rootTag.setDouble(AGE_TAG, 0.0D);
            return sourceStack;
        }
        Item targetItem = Item.REGISTRY.getObject(targetId);
        if (targetItem == null) {
            rootTag.setDouble(AGE_TAG, 0.0D);
            return sourceStack;
        }

        ItemStack decayed = new ItemStack(targetItem, sourceStack.getCount(), profile.getDecayTargetMeta());
        NBTTagCompound sourceTag = sourceStack.getTagCompound();
        if (sourceTag != null) {
            decayed.setTagCompound(sourceTag.copy());
        }
        NBTTagCompound decayedRoot = getOrCreateRoot(decayed);
        decayedRoot.setInteger(SCHEMA_TAG, SCHEMA_VERSION);
        decayedRoot.setDouble(AGE_TAG, 0.0D);
        decayedRoot.setLong(LAST_TIME_TAG, rootTag.getLong(LAST_TIME_TAG));
        decayedRoot.setString(PROFILE_TAG, profile.getId().toString());
        decayedRoot.setLong(DECAY_TICKS_TAG, profile.getDecayTicks());
        if (profile.getDecayTargetItemId() != null) {
            decayedRoot.setString(DECAY_TARGET_TAG, profile.getDecayTargetItemId().toString());
            decayedRoot.setInteger(DECAY_META_TAG, profile.getDecayTargetMeta());
        }
        return decayed;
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
