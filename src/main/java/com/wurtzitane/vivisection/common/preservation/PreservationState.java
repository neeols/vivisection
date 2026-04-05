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
    private final boolean contaminated;
    private final boolean biologySuspended;
    private final int freezeCycles;
    private final float integrityLoss;

    public PreservationState(
        boolean tracked,
        ResourceLocation profileId,
        double ageTicks,
        long totalDecayTicks,
        FreshnessBand freshnessBand,
        boolean stable,
        boolean preserved,
        boolean contaminated,
        boolean biologySuspended,
        int freezeCycles,
        float integrityLoss
    ) {
        this.tracked = tracked;
        this.profileId = profileId;
        this.ageTicks = ageTicks;
        this.totalDecayTicks = totalDecayTicks;
        this.freshnessBand = freshnessBand;
        this.stable = stable;
        this.preserved = preserved;
        this.contaminated = contaminated;
        this.biologySuspended = biologySuspended;
        this.freezeCycles = freezeCycles;
        this.integrityLoss = integrityLoss;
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

    public boolean isContaminated() {
        return contaminated;
    }

    public boolean isBiologySuspended() {
        return biologySuspended;
    }

    public int getFreezeCycles() {
        return freezeCycles;
    }

    public float getIntegrityLoss() {
        return integrityLoss;
    }

    public double getAgeFraction() {
        if (stable || totalDecayTicks <= 0L) {
            return freshnessBand == FreshnessBand.RUINED ? 1.0D : 0.0D;
        }
        double fraction = ageTicks / (double) totalDecayTicks;
        if (fraction < 0.0D) {
            return 0.0D;
        }
        if (fraction > 1.0D) {
            return 1.0D;
        }
        return fraction;
    }

    public double getRemainingFraction() {
        return 1.0D - getAgeFraction();
    }

    public boolean isSpoilingOrWorse() {
        return freshnessBand == FreshnessBand.SPOILING
            || freshnessBand == FreshnessBand.NECROTIC
            || freshnessBand == FreshnessBand.RUINED;
    }
}
