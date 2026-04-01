package com.wurtzitane.vivisection.common.storage;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;

public final class TileEntityOrganFreezer extends TileEntityMedicalStorage {

    public TileEntityOrganFreezer() {
        super(CCConfig.INSTANCE.ORGAN_FREEZER_SLOTS, MedicalStorageTier.FREEZER, "container.vivisection.organ_freezer");
    }
}
