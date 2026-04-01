package com.wurtzitane.vivisection.common.chestcavity;

import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;

public final class ResolvedOrganPower {

    private final OrganPowerDefinition definition;
    private final float value;

    public ResolvedOrganPower(OrganPowerDefinition definition, float value) {
        this.definition = definition;
        this.value = value;
    }

    public OrganPowerDefinition getDefinition() {
        return definition;
    }

    public float getValue() {
        return value;
    }
}
