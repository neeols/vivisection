package com.wurtzitane.vivisection.common.chestcavity;

public enum ChestCavityLockState {
    UNLOCKED,
    KEYED,
    ADMIN;

    public boolean isLocked() {
        return this != UNLOCKED;
    }
}
