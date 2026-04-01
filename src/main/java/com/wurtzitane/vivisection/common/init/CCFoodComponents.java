package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.item.CCFoodDefinition;

public final class CCFoodComponents {

    public static final CCFoodDefinition VANILLA_ROTTEN_FLESH = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.1F)
        .effect("minecraft:hunger", 600, 0, 0.8F)
        .build();

    public static final CCFoodDefinition ANIMAL_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.4F)
        .meat()
        .snack()
        .build();

    public static final CCFoodDefinition SMALL_ANIMAL_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.2F)
        .meat()
        .snack()
        .build();

    public static final CCFoodDefinition BURNT_MEAT_CHUNK_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.8F)
        .meat()
        .snack()
        .build();

    public static final CCFoodDefinition RAW_BUTCHERED_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.4F)
        .meat()
        .build();

    public static final CCFoodDefinition COOKED_BUTCHERED_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.8F)
        .meat()
        .build();

    public static final CCFoodDefinition RAW_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.6F)
        .meat()
        .snack()
        .build();

    public static final CCFoodDefinition COOKED_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(1.2F)
        .meat()
        .snack()
        .build();

    public static final CCFoodDefinition RAW_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.4F)
        .meat()
        .build();

    public static final CCFoodDefinition COOKED_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(0.8F)
        .meat()
        .build();

    public static final CCFoodDefinition RAW_RICH_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.6F)
        .meat()
        .build();

    public static final CCFoodDefinition COOKED_RICH_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(1.2F)
        .meat()
        .build();

    public static final CCFoodDefinition RAW_MINI_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.4F)
        .meat()
        .build();

    public static final CCFoodDefinition COOKED_MINI_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(6)
        .saturation(0.8F)
        .meat()
        .build();

    public static final CCFoodDefinition RAW_RICH_MINI_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.6F)
        .meat()
        .build();

    public static final CCFoodDefinition COOKED_RICH_MINI_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(6)
        .saturation(1.2F)
        .meat()
        .build();

    public static final CCFoodDefinition ROTTEN_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.1F)
        .meat()
        .effect("minecraft:hunger", 600, 0, 0.8F)
        .build();

    public static final CCFoodDefinition ROTTEN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(0.1F)
        .meat()
        .effect("minecraft:hunger", 600, 0, 0.8F)
        .build();

    public static final CCFoodDefinition INSECT_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.4F)
        .meat()
        .snack()
        .effect("minecraft:poison", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_TOXIC_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:poison", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_TOXIC_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:nausea", 160, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_TOXIC_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.6F)
        .meat()
        .snack()
        .effect("minecraft:poison", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_TOXIC_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(1.2F)
        .meat()
        .snack()
        .effect("minecraft:nausea", 160, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_TOXIC_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:poison", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_TOXIC_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:nausea", 160, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_RICH_TOXIC_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.6F)
        .meat()
        .effect("minecraft:poison", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_RICH_TOXIC_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(1.2F)
        .meat()
        .effect("minecraft:nausea", 160, 1, 1.0F)
        .build();

    public static final CCFoodDefinition ALIEN_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.4F)
        .meat()
        .snack()
        .effect("minecraft:levitation", 20, 0, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_ALIEN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:levitation", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_ALIEN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:slow_falling", 10, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_ALIEN_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.6F)
        .meat()
        .snack()
        .effect("minecraft:levitation", 40, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_ALIEN_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(1.2F)
        .meat()
        .snack()
        .effect("minecraft:slow_falling", 15, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_ALIEN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:levitation", 80, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_ALIEN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:slow_falling", 20, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_RICH_ALIEN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.6F)
        .meat()
        .effect("minecraft:levitation", 320, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_RICH_ALIEN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(1.2F)
        .meat()
        .effect("minecraft:slow_falling", 40, 1, 1.0F)
        .build();

    public static final CCFoodDefinition DRAGON_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.4F)
        .meat()
        .snack()
        .alwaysEdible()
        .effect("minecraft:strength", 300, 0, 1.0F)
        .effect("minecraft:haste", 300, 0, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_DRAGON_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.4F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 900, 0, 1.0F)
        .effect("minecraft:haste", 900, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_DRAGON_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.8F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 150, 1, 1.0F)
        .effect("minecraft:haste", 150, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_DRAGON_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.6F)
        .meat()
        .snack()
        .alwaysEdible()
        .effect("minecraft:strength", 90 * 20, 0, 1.0F)
        .effect("minecraft:haste", 90 * 20, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_DRAGON_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(1.2F)
        .meat()
        .snack()
        .alwaysEdible()
        .effect("minecraft:strength", 15 * 20, 1, 1.0F)
        .effect("minecraft:haste", 15 * 20, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_DRAGON_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.4F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 480 * 20, 0, 1.0F)
        .effect("minecraft:haste", 480 * 20, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_DRAGON_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(0.8F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 90 * 20, 1, 1.0F)
        .effect("minecraft:haste", 90 * 20, 1, 1.0F)
        .build();

    public static final CCFoodDefinition RAW_RICH_DRAGON_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.6F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 960 * 20, 0, 1.0F)
        .effect("minecraft:haste", 960 * 20, 0, 1.0F)
        .build();

    public static final CCFoodDefinition COOKED_RICH_DRAGON_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(8)
        .saturation(1.2F)
        .meat()
        .alwaysEdible()
        .effect("minecraft:strength", 180 * 20, 1, 1.0F)
        .effect("minecraft:haste", 180 * 20, 1, 1.0F)
        .build();

    public static final CCFoodDefinition DRAGON_HEART_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.4F)
        .meat()
        .snack()
        .alwaysEdible()
        .effect("minecraft:strength", 30 * 20, 3, 1.0F)
        .effect("minecraft:haste", 30 * 20, 3, 1.0F)
        .effect("minecraft:poison", 2, 3, 1.0F)
        .effect("minecraft:wither", 2, 3, 1.0F)
        .effect("minecraft:slowness", 2, 3, 1.0F)
        .effect("minecraft:hunger", 2, 3, 1.0F)
        .effect("minecraft:nausea", 2, 3, 1.0F)
        .effect("minecraft:blindness", 2, 3, 1.0F)
        .effect("minecraft:slow_falling", 2, 3, 1.0F)
        .effect("minecraft:levitation", 2, 3, 1.0F)
        .build();

    public static final CCFoodDefinition HUMAN_MUSCLE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(2)
        .saturation(0.4F)
        .meat()
        .snack()
        .effect("minecraft:slowness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition RAW_MAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:slowness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition COOKED_MAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:slowness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition RAW_HUMAN_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(3)
        .saturation(0.6F)
        .meat()
        .snack()
        .effect("minecraft:slowness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition COOKED_HUMAN_ORGAN_MEAT_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(4)
        .saturation(1.2F)
        .meat()
        .snack()
        .effect("minecraft:slowness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition RAW_HUMAN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(5)
        .saturation(0.4F)
        .meat()
        .effect("minecraft:slowness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition COOKED_HUMAN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(9)
        .saturation(0.8F)
        .meat()
        .effect("minecraft:slowness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition RAW_RICH_HUMAN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(5)
        .saturation(0.6F)
        .meat()
        .effect("minecraft:slowness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 1, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition COOKED_RICH_HUMAN_SAUSAGE_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(9)
        .saturation(1.2F)
        .meat()
        .effect("minecraft:slowness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:mining_fatigue", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .effect("minecraft:weakness", 24000, 0, () -> CCConfig.INSTANCE.RISK_OF_PRIONS)
        .build();

    public static final CCFoodDefinition CUD_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.1F)
        .build();

    public static final CCFoodDefinition FURNACE_POWER_FOOD_COMPONENT = CCFoodDefinition.builder()
        .hunger(1)
        .saturation(0.6F)
        .build();

    private CCFoodComponents() {
    }
}
