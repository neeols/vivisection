package com.wurtzitane.vivisection.common.preservation;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Set;

public final class ScriptedStorageAcceptance {

    private static final Set<ResourceLocation> FRIDGE_ITEMS = new LinkedHashSet<ResourceLocation>();
    private static final Set<ResourceLocation> FREEZER_ITEMS = new LinkedHashSet<ResourceLocation>();

    private ScriptedStorageAcceptance() {
    }

    public static void allowFridgeItem(ResourceLocation itemId) {
        if (itemId != null) {
            FRIDGE_ITEMS.add(itemId);
        }
    }

    public static void allowFreezerItem(ResourceLocation itemId) {
        if (itemId != null) {
            FREEZER_ITEMS.add(itemId);
        }
    }

    public static void clear() {
        FRIDGE_ITEMS.clear();
        FREEZER_ITEMS.clear();
    }

    public static boolean allows(ItemStack stack, MedicalStorageTier tier) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }
        ResourceLocation itemId = stack.getItem().getRegistryName();
        switch (tier) {
            case FRIDGE:
                return FRIDGE_ITEMS.contains(itemId);
            case FREEZER:
            case GT_SUPER_FREEZER:
            case GT_QUANTUM_FREEZER:
                return FREEZER_ITEMS.contains(itemId) || FRIDGE_ITEMS.contains(itemId);
            case ORGAN_BOX:
            case NONE:
            default:
                return false;
        }
    }
}
