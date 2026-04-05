package com.wurtzitane.vivisection.common.corpse;

import net.minecraft.item.ItemStack;

public final class CorpseOutputEntry {

    private final ItemStack stack;
    private final int numerator;
    private final int denominator;
    private final CorpseOutputTier tier;

    public CorpseOutputEntry(ItemStack stack, int numerator, int denominator, CorpseOutputTier tier) {
        this.stack = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        this.numerator = Math.max(0, numerator);
        this.denominator = Math.max(1, denominator);
        this.tier = tier == null ? CorpseOutputTier.RARE : tier;
    }

    public ItemStack getStack() {
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
    }

    public int getNumerator() {
        return numerator;
    }

    public int getDenominator() {
        return denominator;
    }

    public CorpseOutputTier getTier() {
        return tier;
    }

    public boolean isGuaranteed() {
        return numerator >= denominator;
    }
}
