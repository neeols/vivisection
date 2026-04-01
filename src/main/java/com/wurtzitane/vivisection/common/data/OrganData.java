package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OrganData {

    public boolean pseudoOrgan;
    public boolean artificial;
    public boolean parasiteHost = true;
    public int parasiteCapacity = 1;
    public Map<ResourceLocation, Float> organScores = new LinkedHashMap<ResourceLocation, Float>();
    public Map<ResourceLocation, Float> powers = new LinkedHashMap<ResourceLocation, Float>();
    public List<ResourceLocation> projectilePayloadIds = new ArrayList<ResourceLocation>();
    public List<ResourceLocation> organTags = new ArrayList<ResourceLocation>();
    public ResourceLocation preservationProfileId;
    public ResourceLocation decayTargetItemId;
    public int decayTargetMeta;
    public long decayTicks = -1L;

    public List<ResourceLocation> getOrganTags() {
        return Collections.unmodifiableList(organTags);
    }

    public boolean hasOrganTag(ResourceLocation tagId) {
        return tagId != null && organTags.contains(tagId);
    }
}
