package com.wurtzitane.vivisection.common.preservation;

import net.minecraft.util.ResourceLocation;

public final class PreservationProfile {

    private final ResourceLocation id;
    private final long decayTicks;
    private final ResourceLocation decayTargetItemId;
    private final int decayTargetMeta;
    private final boolean stable;
    private final boolean preserveCompatibilityTag;
    private final boolean preserveOwnerData;

    public PreservationProfile(
        ResourceLocation id,
        long decayTicks,
        ResourceLocation decayTargetItemId,
        int decayTargetMeta,
        boolean stable,
        boolean preserveCompatibilityTag,
        boolean preserveOwnerData
    ) {
        this.id = id;
        this.decayTicks = decayTicks;
        this.decayTargetItemId = decayTargetItemId;
        this.decayTargetMeta = decayTargetMeta;
        this.stable = stable;
        this.preserveCompatibilityTag = preserveCompatibilityTag;
        this.preserveOwnerData = preserveOwnerData;
    }

    public ResourceLocation getId() {
        return id;
    }

    public long getDecayTicks() {
        return decayTicks;
    }

    public ResourceLocation getDecayTargetItemId() {
        return decayTargetItemId;
    }

    public int getDecayTargetMeta() {
        return decayTargetMeta;
    }

    public boolean isStable() {
        return stable;
    }

    public boolean isPreserveCompatibilityTag() {
        return preserveCompatibilityTag;
    }

    public boolean isPreserveOwnerData() {
        return preserveOwnerData;
    }
}
