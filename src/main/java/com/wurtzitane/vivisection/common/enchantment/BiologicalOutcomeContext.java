package com.wurtzitane.vivisection.common.enchantment;

import com.wurtzitane.vivisection.common.init.CCEnchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;

public final class BiologicalOutcomeContext {

    private static final String SURGICAL_TAG = "Surgical";
    private static final String O_NEGATIVE_TAG = "ONegative";
    private static final String MALPRACTICE_TAG = "Malpractice";
    private static final String TOMOPHOBIA_TAG = "Tomophobia";

    public static final BiologicalOutcomeContext EMPTY = new BiologicalOutcomeContext(0, 0, false, false);

    private final int surgicalLevel;
    private final int oNegativeLevel;
    private final boolean malpractice;
    private final boolean tomophobia;

    private BiologicalOutcomeContext(int surgicalLevel, int oNegativeLevel, boolean malpractice, boolean tomophobia) {
        this.surgicalLevel = surgicalLevel;
        this.oNegativeLevel = oNegativeLevel;
        this.malpractice = malpractice;
        this.tomophobia = tomophobia;
    }

    public static BiologicalOutcomeContext fromStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        int surgical = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.SURGICAL, stack);
        int oNegative = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, stack);
        boolean malpractice = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, stack) > 0;
        boolean tomophobia = EnchantmentHelper.getEnchantmentLevel(CCEnchantments.TOMOPHOBIA, stack) > 0;
        if (surgical <= 0 && oNegative <= 0 && !malpractice && !tomophobia) {
            return EMPTY;
        }
        return new BiologicalOutcomeContext(surgical, oNegative, malpractice, tomophobia);
    }

    public static BiologicalOutcomeContext fromAttacker(@Nullable EntityLivingBase attacker) {
        return attacker == null ? EMPTY : fromStack(attacker.getHeldItemMainhand());
    }

    public static BiologicalOutcomeContext fromDamageSource(@Nullable DamageSource source) {
        if (source == null || source.isProjectile()) {
            return EMPTY;
        }
        Entity trueSource = source.getTrueSource();
        Entity immediateSource = source.getImmediateSource();
        if (!(trueSource instanceof EntityLivingBase) || trueSource != immediateSource) {
            return EMPTY;
        }
        return fromAttacker((EntityLivingBase) trueSource);
    }

    public static BiologicalOutcomeContext read(@Nullable NBTTagCompound tag) {
        if (tag == null || tag.isEmpty()) {
            return EMPTY;
        }
        return new BiologicalOutcomeContext(
            Math.max(0, tag.getInteger(SURGICAL_TAG)),
            Math.max(0, tag.getInteger(O_NEGATIVE_TAG)),
            tag.getBoolean(MALPRACTICE_TAG),
            tag.getBoolean(TOMOPHOBIA_TAG)
        );
    }

    public int getSurgicalLevel() {
        return surgicalLevel;
    }

    public int getONegativeLevel() {
        return oNegativeLevel;
    }

    public boolean hasMalpractice() {
        return malpractice;
    }

    public boolean hasTomophobia() {
        return tomophobia;
    }

    public boolean isEmpty() {
        return surgicalLevel <= 0 && oNegativeLevel <= 0 && !malpractice && !tomophobia;
    }

    public boolean hasRecoveryEffects() {
        return surgicalLevel > 0 || oNegativeLevel > 0 || malpractice;
    }

    @Nullable
    public NBTTagCompound write() {
        if (isEmpty()) {
            return null;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger(SURGICAL_TAG, surgicalLevel);
        tag.setInteger(O_NEGATIVE_TAG, oNegativeLevel);
        tag.setBoolean(MALPRACTICE_TAG, malpractice);
        tag.setBoolean(TOMOPHOBIA_TAG, tomophobia);
        return tag;
    }
}
