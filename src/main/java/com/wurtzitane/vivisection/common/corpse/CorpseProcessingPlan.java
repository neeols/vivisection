package com.wurtzitane.vivisection.common.corpse;

import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CorpseProcessingPlan {

    private final List<ItemStack> chestCavityOutputs;
    private final List<ItemStack> auxiliaryOutputs;
    private final CorpseProcessorProfile processorProfile;

    public CorpseProcessingPlan(
        List<ItemStack> chestCavityOutputs,
        List<ItemStack> auxiliaryOutputs,
        CorpseProcessorProfile processorProfile
    ) {
        this.chestCavityOutputs = copyStacks(chestCavityOutputs);
        this.auxiliaryOutputs = copyStacks(auxiliaryOutputs);
        this.processorProfile = processorProfile;
    }

    public List<ItemStack> getChestCavityOutputs() {
        return copyStacks(chestCavityOutputs);
    }

    public List<ItemStack> getAuxiliaryOutputs() {
        return copyStacks(auxiliaryOutputs);
    }

    public CorpseProcessorProfile getProcessorProfile() {
        return processorProfile;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        if (stacks == null || stacks.isEmpty()) {
            return Collections.emptyList();
        }
        List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return Collections.unmodifiableList(copies);
    }
}
