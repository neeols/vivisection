package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.data.DoctorTradeDefinition;

public interface DoctorTradeListener {

    DoctorTradeDefinition onFinalizeDoctorTrade(DoctorTradeDefinition definition);
}
