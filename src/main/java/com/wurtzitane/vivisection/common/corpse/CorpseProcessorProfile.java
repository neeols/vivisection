package com.wurtzitane.vivisection.common.corpse;

import com.wurtzitane.vivisection.common.config.CCConfig;

public final class CorpseProcessorProfile {

    private final int tableProcessTicks;
    private final int gtFreezerProcessTicks;
    private final int gtDissectionProcessTicks;
    private final int gtFreezerEuT;
    private final int gtDissectionEuT;

    public CorpseProcessorProfile(
        int tableProcessTicks,
        int gtFreezerProcessTicks,
        int gtDissectionProcessTicks,
        int gtFreezerEuT,
        int gtDissectionEuT
    ) {
        this.tableProcessTicks = Math.max(1, tableProcessTicks);
        this.gtFreezerProcessTicks = Math.max(1, gtFreezerProcessTicks);
        this.gtDissectionProcessTicks = Math.max(1, gtDissectionProcessTicks);
        this.gtFreezerEuT = Math.max(1, gtFreezerEuT);
        this.gtDissectionEuT = Math.max(1, gtDissectionEuT);
    }

    public static CorpseProcessorProfile defaults() {
        return new CorpseProcessorProfile(
            CCConfig.INSTANCE.DISSECTING_TABLE_PROCESS_TICKS,
            CCConfig.INSTANCE.GT_CORPSE_FREEZER_PROCESS_TICKS,
            CCConfig.INSTANCE.GT_CORPSE_DISSECTION_PROCESS_TICKS,
            CCConfig.INSTANCE.GT_CORPSE_FREEZER_EUT,
            CCConfig.INSTANCE.GT_CORPSE_DISSECTION_EUT
        );
    }

    public int getTableProcessTicks() {
        return tableProcessTicks;
    }

    public int getGtFreezerProcessTicks() {
        return gtFreezerProcessTicks;
    }

    public int getGtDissectionProcessTicks() {
        return gtDissectionProcessTicks;
    }

    public int getGtFreezerEuT() {
        return gtFreezerEuT;
    }

    public int getGtDissectionEuT() {
        return gtDissectionEuT;
    }

    public int getTicks(CorpseProcessorKind processorKind) {
        switch (processorKind) {
            case GT_FREEZER:
                return gtFreezerProcessTicks;
            case GT_DISSECTION:
                return gtDissectionProcessTicks;
            case TABLE:
            default:
                return tableProcessTicks;
        }
    }

    public int getEuT(CorpseProcessorKind processorKind) {
        switch (processorKind) {
            case GT_FREEZER:
                return gtFreezerEuT;
            case GT_DISSECTION:
                return gtDissectionEuT;
            case TABLE:
            default:
                return 0;
        }
    }
}
