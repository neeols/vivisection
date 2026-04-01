package com.wurtzitane.vivisection.common.data;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ChestCavityTypes {

    private static final Map<ResourceLocation, ChestCavityType> ALL_TYPES =
        new LinkedHashMap<ResourceLocation, ChestCavityType>();

    private ChestCavityTypes() {
    }

    static void rebuild(
        DefaultChestCavityTypeManager defaultManager,
        GeneratedChestCavityTypeManager generatedManager
    ) {
        ALL_TYPES.clear();
        ALL_TYPES.putAll(defaultManager.getAll());
        ALL_TYPES.putAll(generatedManager.getAll());
    }

    public static boolean hasType(ResourceLocation typeId) {
        return ALL_TYPES.containsKey(typeId);
    }

    public static ChestCavityType getType(ResourceLocation typeId) {
        return ALL_TYPES.get(typeId);
    }

    public static Map<ResourceLocation, ChestCavityType> getAll() {
        return Collections.unmodifiableMap(ALL_TYPES);
    }

    public static int size() {
        return ALL_TYPES.size();
    }
}
