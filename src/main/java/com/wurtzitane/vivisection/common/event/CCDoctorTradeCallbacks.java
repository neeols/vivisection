package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.data.DoctorTradeDefinition;

import java.util.ArrayList;
import java.util.List;

public final class CCDoctorTradeCallbacks {

    private static final List<DoctorTradeListener> LISTENERS = new ArrayList<DoctorTradeListener>();

    private CCDoctorTradeCallbacks() {
    }

    public static void register(DoctorTradeListener listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static DoctorTradeDefinition dispatch(DoctorTradeDefinition definition) {
        DoctorTradeDefinition current = definition;
        for (DoctorTradeListener listener : LISTENERS) {
            if (current == null) {
                return null;
            }
            current = listener.onFinalizeDoctorTrade(current);
        }
        return current;
    }
}
