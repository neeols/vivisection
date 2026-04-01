package com.wurtzitane.vivisection.common.item;

import net.minecraft.item.ItemFood;

public class CCFoodItem extends ItemFood {

    private final CCFoodDefinition foodDefinition;

    public CCFoodItem(CCFoodDefinition foodDefinition, int maxStackSize) {
        super(foodDefinition.getHunger(), foodDefinition.getSaturation(), foodDefinition.isMeat());
        this.foodDefinition = foodDefinition;
        CCItemInitUtil.applyMaxStackSize(this, maxStackSize);
        if (foodDefinition.isAlwaysEdible()) {
            CCItemInitUtil.applyAlwaysEdible(this);
        }
    }

    public CCFoodDefinition getFoodDefinition() {
        return this.foodDefinition;
    }
}
