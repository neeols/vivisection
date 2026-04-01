package com.wurtzitane.vivisection.common.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;

final class CCItemInitUtil {

    private CCItemInitUtil() {
    }

    static <T extends Item> T applyMaxStackSize(T item, int maxStackSize) {
        item.setMaxStackSize(maxStackSize);
        return item;
    }

    static <T extends ItemFood> T applyAlwaysEdible(T item) {
        item.setAlwaysEdible();
        return item;
    }

    static <T extends Item> T applyMaxDamage(T item, int maxDamage) {
        item.setMaxDamage(maxDamage);
        return item;
    }
}
