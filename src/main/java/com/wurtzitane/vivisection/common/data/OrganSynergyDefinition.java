package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class OrganSynergyDefinition {

    private final ResourceLocation id;
    private final List<ResourceLocation> requiredTags;
    private final int minCount;
    private final int maxCount;
    private final Map<ResourceLocation, Float> scoreBonuses;
    private final Map<ResourceLocation, Float> powerBonuses;

    public OrganSynergyDefinition(
        ResourceLocation id,
        List<ResourceLocation> requiredTags,
        int minCount,
        int maxCount,
        Map<ResourceLocation, Float> scoreBonuses,
        Map<ResourceLocation, Float> powerBonuses
    ) {
        this.id = id;
        this.requiredTags = requiredTags;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.scoreBonuses = scoreBonuses;
        this.powerBonuses = powerBonuses;
    }

    public ResourceLocation getId() {
        return id;
    }

    public List<ResourceLocation> getRequiredTags() {
        return Collections.unmodifiableList(requiredTags);
    }

    public int getMinCount() {
        return minCount;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public Map<ResourceLocation, Float> getScoreBonuses() {
        return Collections.unmodifiableMap(scoreBonuses);
    }

    public Map<ResourceLocation, Float> getPowerBonuses() {
        return Collections.unmodifiableMap(powerBonuses);
    }
}
