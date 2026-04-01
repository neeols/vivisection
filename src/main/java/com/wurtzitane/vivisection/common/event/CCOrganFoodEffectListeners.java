package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.Iterator;
import java.util.List;

public final class CCOrganFoodEffectListeners {

    private static final ResourceLocation ROTTEN_FOOD = new ResourceLocation("chestcavity", "rotten_food");

    private static boolean registered;

    private CCOrganFoodEffectListeners() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CCOrganFoodEffectCallbacks.register(CCOrganFoodEffectListeners::applyRotgut);
    }

    private static List<PotionEffect> applyRotgut(
        List<PotionEffect> effects,
        ItemStack itemStack,
        World world,
        EntityLivingBase entity,
        ChestCavityInstance chestCavity
    ) {
        float rotten = chestCavity.getOrganScore(CCOrganScores.ROTGUT) + chestCavity.getOrganScore(CCOrganScores.ROT_DIGESTION);
        if (rotten <= 0.0F || !CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, itemStack)) {
            return effects;
        }

        for (Iterator<PotionEffect> iterator = effects.iterator(); iterator.hasNext();) {
            PotionEffect effect = iterator.next();
            if (effect.getPotion() == MobEffects.HUNGER) {
                iterator.remove();
            }
        }
        return effects;
    }
}
