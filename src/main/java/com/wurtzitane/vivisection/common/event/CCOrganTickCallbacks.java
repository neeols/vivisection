package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import net.minecraft.entity.EntityLivingBase;

import java.util.ArrayList;
import java.util.List;

public final class CCOrganTickCallbacks {

    private static final List<OrganTickListener> LISTENERS = new ArrayList<OrganTickListener>();

    private CCOrganTickCallbacks() {
    }

    public static void register(OrganTickListener listener) {
        LISTENERS.add(listener);
    }

    public static void dispatch(EntityLivingBase entity, ChestCavityInstance chestCavity) {
        for (OrganTickListener listener : LISTENERS) {
            listener.onOrganTick(entity, chestCavity);
        }
    }
}
