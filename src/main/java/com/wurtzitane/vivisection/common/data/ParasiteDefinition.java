package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ParasiteDefinition {

    private final ResourceLocation id;
    private final List<ResourceLocation> hostTags;
    private final List<ResourceLocation> infectionSourceTags;
    private final int moveInterval;
    private final int perHostLimit;
    private final Map<ResourceLocation, Float> scoreModifiers;
    private final Map<ResourceLocation, Float> powerModifiers;

    public ParasiteDefinition(
        ResourceLocation id,
        List<ResourceLocation> hostTags,
        List<ResourceLocation> infectionSourceTags,
        int moveInterval,
        int perHostLimit,
        Map<ResourceLocation, Float> scoreModifiers,
        Map<ResourceLocation, Float> powerModifiers
    ) {
        this.id = id;
        this.hostTags = hostTags;
        this.infectionSourceTags = infectionSourceTags;
        this.moveInterval = moveInterval;
        this.perHostLimit = perHostLimit;
        this.scoreModifiers = scoreModifiers;
        this.powerModifiers = powerModifiers;
    }

    public ResourceLocation getId() {
        return id;
    }

    public List<ResourceLocation> getHostTags() {
        return Collections.unmodifiableList(hostTags);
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

    public Map<ResourceLocation, Float> getScoreModifiers() {
        return Collections.unmodifiableMap(scoreModifiers);
    }

    public Map<ResourceLocation, Float> getPowerModifiers() {
        return Collections.unmodifiableMap(powerModifiers);
    }
}
