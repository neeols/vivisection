package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.init.CCStatusEffects;
import com.wurtzitane.vivisection.common.item.CCFoodItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

public final class CCOrganFoodListeners {

    private static final ResourceLocation CARNIVORE_FOOD = new ResourceLocation("chestcavity", "carnivore_food");
    private static final ResourceLocation ROTTEN_FOOD = new ResourceLocation("chestcavity", "rotten_food");

    private static boolean registered;

    private CCOrganFoodListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganFoodCallbacks.register(CCOrganFoodListeners::applyHerbivorousCarnivorous);
        CCOrganFoodCallbacks.register(CCOrganFoodListeners::applyRot);
        CCOrganFoodCallbacks.register(CCOrganFoodListeners::applyFurnacePower);
    }

    private static EffectiveFoodScores applyHerbivorousCarnivorous(
        ItemStack stack,
        ItemFood foodItem,
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        EffectiveFoodScores effectiveFoodScores
    ) {
        if (isMeatFood(stack, foodItem)) {
            effectiveFoodScores.setDigestion(
                effectiveFoodScores.getDigestion() + chestCavity.getOrganScore(CCOrganScores.CARNIVOROUS_DIGESTION)
            );
            effectiveFoodScores.setNutrition(
                effectiveFoodScores.getNutrition() + chestCavity.getOrganScore(CCOrganScores.CARNIVOROUS_NUTRITION)
            );
        } else {
            effectiveFoodScores.setDigestion(
                effectiveFoodScores.getDigestion() + chestCavity.getOrganScore(CCOrganScores.HERBIVOROUS_DIGESTION)
            );
            effectiveFoodScores.setNutrition(
                effectiveFoodScores.getNutrition() + chestCavity.getOrganScore(CCOrganScores.HERBIVOROUS_NUTRITION)
            );
        }
        return effectiveFoodScores;
    }

    private static EffectiveFoodScores applyRot(
        ItemStack stack,
        ItemFood foodItem,
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        EffectiveFoodScores effectiveFoodScores
    ) {
        if (CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, stack)) {
            effectiveFoodScores.setDigestion(
                effectiveFoodScores.getDigestion() + chestCavity.getOrganScore(CCOrganScores.ROT_DIGESTION)
            );
            effectiveFoodScores.setNutrition(
                effectiveFoodScores.getNutrition() + chestCavity.getOrganScore(CCOrganScores.ROTGUT)
            );
        }
        return effectiveFoodScores;
    }

    private static EffectiveFoodScores applyFurnacePower(
        ItemStack stack,
        ItemFood foodItem,
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        EffectiveFoodScores effectiveFoodScores
    ) {
        if (stack.getItem() != CCItems.FURNACE_POWER) {
            return effectiveFoodScores;
        }

        int power = 0;
        PotionEffect effect = player.getActivePotionEffect(CCStatusEffects.FURNACE_POWER);
        if (effect != null) {
            power = effect.getAmplifier() + 1;
        }

        effectiveFoodScores.setDigestion(
            effectiveFoodScores.getDigestion() - chestCavity.getOrganScore(CCOrganScores.HERBIVOROUS_DIGESTION)
        );
        effectiveFoodScores.setNutrition(
            effectiveFoodScores.getNutrition()
                - chestCavity.getOrganScore(CCOrganScores.HERBIVOROUS_NUTRITION)
                + power
        );
        return effectiveFoodScores;
    }

    private static boolean isMeatFood(ItemStack stack, ItemFood foodItem) {
        return foodItem.isWolfsFavoriteMeat()
            || (stack.getItem() instanceof CCFoodItem && ((CCFoodItem) stack.getItem()).getFoodDefinition().isMeat())
            || CCStaticData.getItemTagManager().matches(CARNIVORE_FOOD, stack);
    }
}
