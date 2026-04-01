package com.wurtzitane.vivisection.common.item;

import net.minecraft.item.ItemFood;

public class CCFoodItem extends ItemFood {

    private final CCFoodDefinition foodDefinition;

    public CCFoodItem(CCFoodDefinition foodDefinition, int maxStackSize) {
        super(foodDefinition.getHunger(), foodDefinition.getSaturation(), foodDefinition.isMeat());
        this.foodDefinition = foodDefinition;
        this.setMaxStackSize(maxStackSize);
        if (foodDefinition.isAlwaysEdible()) {
            this.setAlwaysEdible();
        }
    }

    public CCFoodDefinition getFoodDefinition() {
        return this.foodDefinition;
    }
}
