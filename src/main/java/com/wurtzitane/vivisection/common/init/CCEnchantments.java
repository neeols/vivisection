package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.enchantment.MalpracticeCurseEnchantment;
import com.wurtzitane.vivisection.common.enchantment.ONegativeEnchantment;
import com.wurtzitane.vivisection.common.enchantment.SurgicalEnchantment;
import com.wurtzitane.vivisection.common.enchantment.TomophobiaEnchantment;
import net.minecraft.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CCEnchantments {

    private static final List<Enchantment> ALL_ENCHANTMENTS = new ArrayList<Enchantment>();

    public static final Enchantment O_NEGATIVE = register("o_negative", new ONegativeEnchantment());
    public static final Enchantment SURGICAL = register("surgical", new SurgicalEnchantment());
    public static final Enchantment MALPRACTICE = register("malpractice", new MalpracticeCurseEnchantment());
    public static final Enchantment TOMOPHOBIA = register("tomophobia", new TomophobiaEnchantment());

    private CCEnchantments() {
    }

    public static List<Enchantment> getAll() {
        return Collections.unmodifiableList(ALL_ENCHANTMENTS);
    }

    private static <T extends Enchantment> T register(String name, T enchantment) {
        enchantment.setRegistryName(Tags.MOD_ID, name);
        enchantment.setName(Tags.MOD_ID + "." + name);
        ALL_ENCHANTMENTS.add(enchantment);
        return enchantment;
    }
}
