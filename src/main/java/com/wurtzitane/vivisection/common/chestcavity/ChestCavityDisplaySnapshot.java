package com.wurtzitane.vivisection.common.chestcavity;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ChestCavityDisplaySnapshot {

    private final Map<ResourceLocation, Float> organScores;
    private final Map<ResourceLocation, Float> organPowers;
    private final List<ResolvedOrganPower> resolvedPowers;
    private final List<ResourceLocation> activeSynergies;
    private final List<String> parasiteSummary;

    public ChestCavityDisplaySnapshot(
        Map<ResourceLocation, Float> organScores,
        Map<ResourceLocation, Float> organPowers,
        List<ResolvedOrganPower> resolvedPowers,
        List<ResourceLocation> activeSynergies,
        List<String> parasiteSummary
    ) {
        this.organScores = organScores;
        this.organPowers = organPowers;
        this.resolvedPowers = resolvedPowers;
        this.activeSynergies = activeSynergies;
        this.parasiteSummary = parasiteSummary;
    }

    public Map<ResourceLocation, Float> getOrganScores() {
        return Collections.unmodifiableMap(organScores);
    }

    public Map<ResourceLocation, Float> getOrganPowers() {
        return Collections.unmodifiableMap(organPowers);
    }

    public List<ResolvedOrganPower> getResolvedPowers() {
        return Collections.unmodifiableList(resolvedPowers);
    }

    public List<ResourceLocation> getActiveSynergies() {
        return Collections.unmodifiableList(activeSynergies);
    }

    public List<String> getParasiteSummary() {
        return Collections.unmodifiableList(parasiteSummary);
    }
}
