package com.wurtzitane.vivisection.common.potion;

import net.minecraft.potion.Potion;

public class CCStatusEffect extends Potion {

    public CCStatusEffect(boolean badEffect, int color) {
        this(badEffect, color, false);
    }

    public CCStatusEffect(boolean badEffect, int color, boolean beneficial) {
        super(badEffect, color);
        if (beneficial) {
            this.setBeneficial();
        }
    }
}
