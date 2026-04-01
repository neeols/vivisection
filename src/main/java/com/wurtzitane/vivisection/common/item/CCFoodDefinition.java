package com.wurtzitane.vivisection.common.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class CCFoodDefinition {

    private final int hunger;
    private final float saturation;
    private final boolean meat;
    private final boolean snack;
    private final boolean alwaysEdible;
    private final List<CCFoodEffect> effects;

    private CCFoodDefinition(Builder builder) {
        this.hunger = builder.hunger;
        this.saturation = builder.saturation;
        this.meat = builder.meat;
        this.snack = builder.snack;
        this.alwaysEdible = builder.alwaysEdible;
        this.effects = Collections.unmodifiableList(new ArrayList<CCFoodEffect>(builder.effects));
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getHunger() {
        return this.hunger;
    }

    public float getSaturation() {
        return this.saturation;
    }

    public boolean isMeat() {
        return this.meat;
    }

    public boolean isSnack() {
        return this.snack;
    }

    public boolean isAlwaysEdible() {
        return this.alwaysEdible;
    }

    public List<CCFoodEffect> getEffects() {
        return this.effects;
    }

    public static final class Builder {

        private final List<CCFoodEffect> effects = new ArrayList<CCFoodEffect>();
        private int hunger;
        private float saturation;
        private boolean meat;
        private boolean snack;
        private boolean alwaysEdible;

        private Builder() {
        }

        public Builder hunger(int hunger) {
            this.hunger = hunger;
            return this;
        }

        public Builder saturation(float saturation) {
            this.saturation = saturation;
            return this;
        }

        public Builder meat() {
            this.meat = true;
            return this;
        }

        public Builder snack() {
            this.snack = true;
            return this;
        }

        public Builder alwaysEdible() {
            this.alwaysEdible = true;
            return this;
        }

        public Builder effect(String potionId, int duration, int amplifier, float chance) {
            this.effects.add(new CCFoodEffect(potionId, duration, amplifier, () -> Float.valueOf(chance)));
            return this;
        }

        public Builder effect(String potionId, int duration, int amplifier, Supplier<Float> chanceSupplier) {
            this.effects.add(new CCFoodEffect(potionId, duration, amplifier, chanceSupplier));
            return this;
        }

        public CCFoodDefinition build() {
            return new CCFoodDefinition(this);
        }
    }
}
