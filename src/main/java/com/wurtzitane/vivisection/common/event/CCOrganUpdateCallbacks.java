package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganUpdateCallbacks {

    private static final List<OrganUpdateListener> LISTENERS = new ArrayList<OrganUpdateListener>();

    private CCOrganUpdateCallbacks() {
    }

    public static void register(OrganUpdateListener listener) {
        LISTENERS.add(listener);
    }

    public static void dispatch(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        for (OrganUpdateListener listener : LISTENERS) {
            listener.onOrganUpdate(entity, chestCavity);
        }
    }
}
