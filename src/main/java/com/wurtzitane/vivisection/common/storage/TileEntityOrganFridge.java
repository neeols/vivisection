package com.wurtzitane.vivisection.common.storage;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;

public final class TileEntityOrganFridge extends TileEntityMedicalStorage {

    public TileEntityOrganFridge() {
        super(CCConfig.INSTANCE.ORGAN_FRIDGE_SLOTS, MedicalStorageTier.FRIDGE, "container.vivisection.organ_fridge");
    }
}
