package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

public final class OrganPowerDefinition {

    private final ResourceLocation id;
    private final ResourceLocation handlerId;
    private final int sortOrder;
    private final float minDisplayValue;
    private final float displayScale;
    private final boolean showWhenZero;

    public OrganPowerDefinition(
        ResourceLocation id,
        ResourceLocation handlerId,
        int sortOrder,
        float minDisplayValue,
        float displayScale,
        boolean showWhenZero
    ) {
        this.id = id;
        this.handlerId = handlerId;
        this.sortOrder = sortOrder;
        this.minDisplayValue = minDisplayValue;
        this.displayScale = displayScale;
        this.showWhenZero = showWhenZero;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceLocation getHandlerId() {
        return handlerId;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public float getMinDisplayValue() {
        return minDisplayValue;
    }

    public float getDisplayScale() {
        return displayScale;
    }

    public boolean isShowWhenZero() {
        return showWhenZero;
    }
}
