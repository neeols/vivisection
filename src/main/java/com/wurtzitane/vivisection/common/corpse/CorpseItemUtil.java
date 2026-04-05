package com.wurtzitane.vivisection.common.corpse;

import com.wurtzitane.vivisection.common.init.CCItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;

import java.util.LinkedHashSet;
import java.util.Set;

public final class CorpseItemUtil {

    private static final String SNAPSHOT_TAG = "CorpseSnapshot";
    private static final String CLAIMED_CAVITY_SLOTS_TAG = "ClaimedCavitySlots";
    private static final String CLAIMED_AUXILIARY_SLOTS_TAG = "ClaimedAuxiliarySlots";

    private CorpseItemUtil() {
    }

    public static ItemStack createCorpseStack(CorpseSnapshot snapshot) {
        ItemStack stack = new ItemStack(CCItems.CORPSE);
        setSnapshot(stack, snapshot);
        return stack;
    }

    public static boolean isCorpse(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == CCItems.CORPSE && stack.hasTagCompound() && stack.getTagCompound().hasKey(SNAPSHOT_TAG, 10);
    }

    public static void setSnapshot(ItemStack stack, CorpseSnapshot snapshot) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setTag(SNAPSHOT_TAG, snapshot.writeToNBT());
    }

    public static CorpseSnapshot getSnapshot(ItemStack stack) {
        if (!isCorpse(stack)) {
            return null;
        }
        return CorpseSnapshot.readFromNBT(stack.getTagCompound().getCompoundTag(SNAPSHOT_TAG));
    }

    public static boolean isClaimedCavitySlot(ItemStack stack, int slot) {
        return readClaimedSlots(stack, CLAIMED_CAVITY_SLOTS_TAG).contains(Integer.valueOf(slot));
    }

    public static boolean isClaimedAuxiliarySlot(ItemStack stack, int slot) {
        return readClaimedSlots(stack, CLAIMED_AUXILIARY_SLOTS_TAG).contains(Integer.valueOf(slot));
    }

    public static boolean claimCavitySlot(ItemStack stack, int slot) {
        return claimSlot(stack, CLAIMED_CAVITY_SLOTS_TAG, slot);
    }

    public static boolean claimAuxiliarySlot(ItemStack stack, int slot) {
        return claimSlot(stack, CLAIMED_AUXILIARY_SLOTS_TAG, slot);
    }

    public static boolean isFullyClaimed(ItemStack stack) {
        CorpseSnapshot snapshot = getSnapshot(stack);
        if (snapshot == null) {
            return false;
        }
        CorpseProcessingPlan plan = CorpseProcessingService.buildPlan(snapshot, CorpseProcessorKind.TABLE);
        for (int i = 0; i < plan.getChestCavityOutputs().size(); i++) {
            ItemStack output = plan.getChestCavityOutputs().get(i);
            if (!output.isEmpty() && !isClaimedCavitySlot(stack, i)) {
                return false;
            }
        }
        for (int i = 0; i < plan.getAuxiliaryOutputs().size(); i++) {
            ItemStack output = plan.getAuxiliaryOutputs().get(i);
            if (!output.isEmpty() && !isClaimedAuxiliarySlot(stack, i)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasAnyClaims(ItemStack stack) {
        return !readClaimedSlots(stack, CLAIMED_CAVITY_SLOTS_TAG).isEmpty()
            || !readClaimedSlots(stack, CLAIMED_AUXILIARY_SLOTS_TAG).isEmpty();
    }

    private static boolean claimSlot(ItemStack stack, String key, int slot) {
        if (slot < 0) {
            return false;
        }
        Set<Integer> claimed = readClaimedSlots(stack, key);
        if (!claimed.add(Integer.valueOf(slot))) {
            return false;
        }
        writeClaimedSlots(stack, key, claimed);
        return true;
    }

    private static Set<Integer> readClaimedSlots(ItemStack stack, String key) {
        Set<Integer> claimed = new LinkedHashSet<Integer>();
        if (stack.isEmpty() || !stack.hasTagCompound() || !stack.getTagCompound().hasKey(key, 11)) {
            return claimed;
        }
        int[] raw = stack.getTagCompound().getIntArray(key);
        for (int value : raw) {
            claimed.add(Integer.valueOf(value));
        }
        return claimed;
    }

    private static void writeClaimedSlots(ItemStack stack, String key, Set<Integer> claimed) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        int[] values = new int[claimed.size()];
        int index = 0;
        for (Integer claimedSlot : claimed) {
            values[index++] = claimedSlot.intValue();
        }
        tag.setIntArray(key, values);
    }
}
