package com.wurtzitane.vivisection.common.chestcavity;

import net.minecraft.entity.Entity;

import java.util.Optional;

public interface IChestCavityEntity {

    static Optional<IChestCavityEntity> of(Entity entity) {
        if (entity instanceof IChestCavityEntity) {
            return Optional.of((IChestCavityEntity) entity);
        }
        return Optional.empty();
    }

    ChestCavityInstance getChestCavityInstance();

    void setChestCavityInstance(ChestCavityInstance chestCavityInstance);
}
