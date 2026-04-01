package com.wurtzitane.vivisection.common.data;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.Map;

public final class EquipmentAugmentDefinition {

    private final ResourceLocation id;
    private final ResourceLocation itemId;
    private final int itemMeta;
    private final EntityEquipmentSlot equipmentSlot;
    private final int extraActiveSlots;
    private final boolean obstructsOpening;
    private final Map<ResourceLocation, Float> supportFloors;

    public EquipmentAugmentDefinition(
        ResourceLocation id,
        ResourceLocation itemId,
        int itemMeta,
        EntityEquipmentSlot equipmentSlot,
        int extraActiveSlots,
        boolean obstructsOpening,
        Map<ResourceLocation, Float> supportFloors
    ) {
        this.id = id;
        this.itemId = itemId;
        this.itemMeta = itemMeta;
        this.equipmentSlot = equipmentSlot;
        this.extraActiveSlots = extraActiveSlots;
        this.obstructsOpening = obstructsOpening;
        this.supportFloors = supportFloors;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceLocation getItemId() {
        return itemId;
    }

    public int getItemMeta() {
        return itemMeta;
    }

    public EntityEquipmentSlot getEquipmentSlot() {
        return equipmentSlot;
    }

    public int getExtraActiveSlots() {
        return extraActiveSlots;
    }

    public boolean isObstructsOpening() {
        return obstructsOpening;
    }

    public Map<ResourceLocation, Float> getSupportFloors() {
        return Collections.unmodifiableMap(supportFloors);
    }
}
