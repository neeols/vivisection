package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;

public final class GeneratedChestCavityType extends AbstractChestCavityType {

    @Override
    public void setOrganCompatibility(ChestCavityInstance instance) {
        ChestCavityUtil.applyGeneratedCompatibility(instance);
    }
}
