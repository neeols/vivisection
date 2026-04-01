package com.wurtzitane.vivisection.common.item;

import net.minecraft.util.ResourceLocation;

import java.util.function.Supplier;

public final class CCFoodEffect {

    private final ResourceLocation potionId;
    private final int duration;
    private final int amplifier;
    private final Supplier<Float> chanceSupplier;

    public CCFoodEffect(String potionId, int duration, int amplifier, Supplier<Float> chanceSupplier) {
        this.potionId = new ResourceLocation(potionId);
        this.duration = duration;
        this.amplifier = amplifier;
        this.chanceSupplier = chanceSupplier;
    }

    public ResourceLocation getPotionId() {
        return this.potionId;
    }

    public int getDuration() {
        return this.duration;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    public float getChance() {
        return this.chanceSupplier.get().floatValue();
    }
}
