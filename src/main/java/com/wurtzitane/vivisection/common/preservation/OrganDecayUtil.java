package com.wurtzitane.vivisection.common.preservation;

import net.minecraft.item.ItemStack;

public final class OrganDecayUtil {

    private OrganDecayUtil() {
    }

    public static float getEffectivenessMultiplier(ItemStack stack) {
        return getEffectivenessMultiplier(PreservationReconciler.getState(stack));
    }

    public static float getEffectivenessMultiplier(PreservationState state) {
        if (state == null || !state.isTracked()) {
            return 1.0F;
        }
        float base;
        switch (state.getFreshnessBand()) {
            case FRESH:
                base = 1.0F;
                break;
            case AGING:
                base = 0.88F;
                break;
            case SPOILING:
                base = 0.65F;
                break;
            case NECROTIC:
                base = 0.35F;
                break;
            case RUINED:
                base = 0.08F;
                break;
            case STABLE:
            default:
                base = 1.0F;
                break;
        }
        base *= 1.0F - state.getIntegrityLoss();
        return Math.max(0.02F, Math.min(1.0F, base));
    }

    public static float getIncompatibilityPenalty(PreservationState state) {
        if (state == null || !state.isTracked()) {
            return 0.0F;
        }
        float penalty;
        switch (state.getFreshnessBand()) {
            case SPOILING:
                penalty = 0.5F;
                break;
            case NECROTIC:
                penalty = 1.25F;
                break;
            case RUINED:
                penalty = 2.5F;
                break;
            case AGING:
                penalty = 0.15F;
                break;
            case FRESH:
            case STABLE:
            default:
                penalty = 0.0F;
                break;
        }
        if (state.isContaminated()) {
            penalty += 0.5F;
        }
        return penalty;
    }

    public static float getComplicationPressure(PreservationState state) {
        if (state == null || !state.isTracked()) {
            return 0.0F;
        }
        float pressure;
        switch (state.getFreshnessBand()) {
            case SPOILING:
                pressure = 0.25F;
                break;
            case NECROTIC:
                pressure = 0.75F;
                break;
            case RUINED:
                pressure = 1.5F;
                break;
            default:
                pressure = 0.0F;
                break;
        }
        if (state.isContaminated()) {
            pressure += 0.35F;
        }
        return pressure;
    }

    public static int getStageColor(FreshnessBand band) {
        switch (band) {
            case AGING:
                return 0xB36A4B;
            case SPOILING:
                return 0x5E7E3F;
            case NECROTIC:
                return 0x454545;
            case RUINED:
                return 0x1D1D1D;
            case FRESH:
            case STABLE:
            default:
                return 0xFFFFFF;
        }
    }
}
