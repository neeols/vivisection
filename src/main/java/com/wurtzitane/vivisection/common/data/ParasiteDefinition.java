package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ParasiteDefinition {

    private final ResourceLocation id;
    private final ParasiteBehavior behavior;
    private final List<ResourceLocation> hostTags;
    private final List<ResourceLocation> preferredHostTags;
    private final List<ResourceLocation> infectionSourceTags;
    private final int moveInterval;
    private final int perHostLimit;
    private final int hiddenUntilStage;
    private final boolean storageBorne;
    private final boolean suspendInFreezer;
    private final float baseGrowth;
    private final float stageOneProgress;
    private final float stageTwoProgress;
    private final float stageThreeProgress;
    private final float terminalProgress;
    private final float needleReduction;
    private final float detoxReduction;
    private final int detoxSuppressionTicks;
    private final int immunosuppressantSuppressionTicks;
    private final float immunosuppressantGrowth;
    private final float needleCureThreshold;
    private final Map<String, Float> behaviorValues;
    private final Map<ResourceLocation, Float> scoreModifiers;
    private final Map<ResourceLocation, Float> powerModifiers;

    public ParasiteDefinition(
        ResourceLocation id,
        ParasiteBehavior behavior,
        List<ResourceLocation> hostTags,
        List<ResourceLocation> preferredHostTags,
        List<ResourceLocation> infectionSourceTags,
        int moveInterval,
        int perHostLimit,
        int hiddenUntilStage,
        boolean storageBorne,
        boolean suspendInFreezer,
        float baseGrowth,
        float stageOneProgress,
        float stageTwoProgress,
        float stageThreeProgress,
        float terminalProgress,
        float needleReduction,
        float detoxReduction,
        int detoxSuppressionTicks,
        int immunosuppressantSuppressionTicks,
        float immunosuppressantGrowth,
        float needleCureThreshold,
        Map<String, Float> behaviorValues,
        Map<ResourceLocation, Float> scoreModifiers,
        Map<ResourceLocation, Float> powerModifiers
    ) {
        this.id = id;
        this.behavior = behavior;
        this.hostTags = hostTags;
        this.preferredHostTags = preferredHostTags;
        this.infectionSourceTags = infectionSourceTags;
        this.moveInterval = moveInterval;
        this.perHostLimit = perHostLimit;
        this.hiddenUntilStage = hiddenUntilStage;
        this.storageBorne = storageBorne;
        this.suspendInFreezer = suspendInFreezer;
        this.baseGrowth = baseGrowth;
        this.stageOneProgress = stageOneProgress;
        this.stageTwoProgress = stageTwoProgress;
        this.stageThreeProgress = stageThreeProgress;
        this.terminalProgress = terminalProgress;
        this.needleReduction = needleReduction;
        this.detoxReduction = detoxReduction;
        this.detoxSuppressionTicks = detoxSuppressionTicks;
        this.immunosuppressantSuppressionTicks = immunosuppressantSuppressionTicks;
        this.immunosuppressantGrowth = immunosuppressantGrowth;
        this.needleCureThreshold = needleCureThreshold;
        this.behaviorValues = behaviorValues;
        this.scoreModifiers = scoreModifiers;
        this.powerModifiers = powerModifiers;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ParasiteBehavior getBehavior() {
        return behavior;
    }

    public List<ResourceLocation> getHostTags() {
        return Collections.unmodifiableList(hostTags);
    }

    public List<ResourceLocation> getPreferredHostTags() {
        return Collections.unmodifiableList(preferredHostTags);
    }

    public List<ResourceLocation> getInfectionSourceTags() {
        return Collections.unmodifiableList(infectionSourceTags);
    }

    public int getMoveInterval() {
        return moveInterval;
    }

    public int getPerHostLimit() {
        return perHostLimit;
    }

    public int getHiddenUntilStage() {
        return hiddenUntilStage;
    }

    public boolean isStorageBorne() {
        return storageBorne;
    }

    public boolean isSuspendInFreezer() {
        return suspendInFreezer;
    }

    public float getBaseGrowth() {
        return baseGrowth;
    }

    public float getStageOneProgress() {
        return stageOneProgress;
    }

    public float getStageTwoProgress() {
        return stageTwoProgress;
    }

    public float getStageThreeProgress() {
        return stageThreeProgress;
    }

    public float getTerminalProgress() {
        return terminalProgress;
    }

    public float getNeedleReduction() {
        return needleReduction;
    }

    public float getDetoxReduction() {
        return detoxReduction;
    }

    public int getDetoxSuppressionTicks() {
        return detoxSuppressionTicks;
    }

    public int getImmunosuppressantSuppressionTicks() {
        return immunosuppressantSuppressionTicks;
    }

    public float getImmunosuppressantGrowth() {
        return immunosuppressantGrowth;
    }

    public float getNeedleCureThreshold() {
        return needleCureThreshold;
    }

    public float getBehaviorValue(String key, float fallbackValue) {
        Float value = behaviorValues.get(key);
        return value == null ? fallbackValue : value.floatValue();
    }

    public Map<String, Float> getBehaviorValues() {
        return Collections.unmodifiableMap(behaviorValues);
    }

    public Map<ResourceLocation, Float> getScoreModifiers() {
        return Collections.unmodifiableMap(scoreModifiers);
    }

    public Map<ResourceLocation, Float> getPowerModifiers() {
        return Collections.unmodifiableMap(powerModifiers);
    }

    public int resolveStage(float progress) {
        if (progress >= stageThreeProgress) {
            return 3;
        }
        if (progress >= stageTwoProgress) {
            return 2;
        }
        if (progress >= stageOneProgress) {
            return 1;
        }
        return 0;
    }

    public float clampProgress(float progress) {
        return Math.max(0.0F, Math.min(progress, terminalProgress));
    }
}
