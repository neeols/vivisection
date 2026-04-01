package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class CCPreservationCallbacks {

    private static final List<PreservationListener> LISTENERS = new ArrayList<PreservationListener>();

    private CCPreservationCallbacks() {
    }

    public static void register(PreservationListener listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static ItemStack dispatch(
        ItemStack originalStack,
        ItemStack reconciledStack,
        World world,
        MedicalStorageTier storageTier
    ) {
        ItemStack current = reconciledStack;
        for (PreservationListener listener : LISTENERS) {
            current = listener.onReconcile(originalStack, current, world, storageTier);
            if (current == null) {
                return ItemStack.EMPTY;
            }
        }
        return current;
    }
}
