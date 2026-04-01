package com.wurtzitane.vivisection.common.item;

import net.minecraft.item.Item;

public class CCBaseItem extends Item {

    public CCBaseItem(int maxStackSize) {
        CCItemInitUtil.applyMaxStackSize(this, maxStackSize);
    }
}
