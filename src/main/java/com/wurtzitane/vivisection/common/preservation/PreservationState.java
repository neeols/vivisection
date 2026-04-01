package com.wurtzitane.vivisection.common.preservation;

import net.minecraft.util.ResourceLocation;

public final class PreservationState {

    private final boolean tracked;
    private final ResourceLocation profileId;
    private final double ageTicks;
    private final long totalDecayTicks;
    private final FreshnessBand freshnessBand;
    private final boolean stable;
    private final boolean preserved;

    public PreservationState(
        boolean tracked,
        ResourceLocation profileId,
        double ageTicks,
        long totalDecayTicks,
        FreshnessBand freshnessBand,
        boolean stable,
        boolean preserved
    ) {
        this.tracked = tracked;
        this.profileId = profileId;
        this.ageTicks = ageTicks;
        this.totalDecayTicks = totalDecayTicks;
        this.freshnessBand = freshnessBand;
        this.stable = stable;
        this.preserved = preserved;
    }

    public boolean isTracked() {
        return tracked;
    }

    public ResourceLocation getProfileId() {
        return profileId;
    }

    public double getAgeTicks() {
        return ageTicks;
    }

    public long getTotalDecayTicks() {
        return totalDecayTicks;
    }

    public FreshnessBand getFreshnessBand() {
        return freshnessBand;
    }

    public boolean isStable() {
        return stable;
    }

    public boolean isPreserved() {
        return preserved;
    }

    public double getRemainingFraction() {
        if (stable || totalDecayTicks <= 0L) {
            return 1.0D;
        }
        double remaining = 1.0D - (ageTicks / (double) totalDecayTicks);
        if (remaining < 0.0D) {
            return 0.0D;
        }
        if (remaining > 1.0D) {
            return 1.0D;
        }
        return remaining;
    }
}
