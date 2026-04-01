package com.wurtzitane.vivisection.common.data;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;

public final class DoctorTradeDefinition {

    public enum Kind {
        BUY,
        SELL,
        SELL_ENCHANTED_BOOK
    }

    private final String career;
    private final int level;
    private final Kind kind;
    private final ItemStack primaryItem;
    private final int emeralds;
    private final int maxUses;
    private final int experience;
    private final Enchantment enchantment;
    private final int enchantmentLevel;

    public DoctorTradeDefinition(
        String career,
        int level,
        Kind kind,
        ItemStack primaryItem,
        int emeralds,
        int maxUses,
        int experience,
        Enchantment enchantment,
        int enchantmentLevel
    ) {
        this.career = career;
        this.level = level;
        this.kind = kind;
        this.primaryItem = primaryItem;
        this.emeralds = emeralds;
        this.maxUses = maxUses;
        this.experience = experience;
        this.enchantment = enchantment;
        this.enchantmentLevel = enchantmentLevel;
    }

    public String getCareer() {
        return career;
    }

    public int getLevel() {
        return level;
    }

    public Kind getKind() {
        return kind;
    }

    public ItemStack getPrimaryItem() {
        return primaryItem.copy();
    }

    public int getEmeralds() {
        return emeralds;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public int getExperience() {
        return experience;
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }

    public int getEnchantmentLevel() {
        return enchantmentLevel;
    }
}
