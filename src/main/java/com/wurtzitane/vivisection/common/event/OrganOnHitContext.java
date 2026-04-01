package com.wurtzitane.vivisection.common.event;

import net.minecraft.item.ItemStack;

public final class OrganOnHitContext {

    private final ItemStack organ;
    private final OrganOnHitListener listener;

    public OrganOnHitContext(ItemStack organ, OrganOnHitListener listener) {
        this.organ = organ;
        this.listener = listener;
    }

    public ItemStack getOrgan() {
        return organ;
    }

    public OrganOnHitListener getListener() {
        return listener;
    }
}
