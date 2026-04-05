package com.wurtzitane.vivisection.common.data;

import java.util.Locale;

public enum ParasiteBehavior {
    LEGACY,
    THREADWORM,
    HOOKLUNG,
    LEECHHEART,
    NERVE_MITE,
    BROOD_CYST,
    GALL_TICKER,
    FROST_MOLD,
    CROWN_PARASITE;

    public static ParasiteBehavior fromString(String rawBehavior) {
        if (rawBehavior == null || rawBehavior.trim().isEmpty()) {
            return LEGACY;
        }
        try {
            return valueOf(rawBehavior.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return LEGACY;
        }
    }
}
