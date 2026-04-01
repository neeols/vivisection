package com.wurtzitane.vivisection.common.event;

public final class EffectiveFoodScores {

    private float digestion;
    private float nutrition;

    public EffectiveFoodScores(float digestion, float nutrition) {
        this.digestion = digestion;
        this.nutrition = nutrition;
    }

    public float getDigestion() {
        return digestion;
    }

    public void setDigestion(float digestion) {
        this.digestion = digestion;
    }

    public float getNutrition() {
        return nutrition;
    }

    public void setNutrition(float nutrition) {
        this.nutrition = nutrition;
    }
}
