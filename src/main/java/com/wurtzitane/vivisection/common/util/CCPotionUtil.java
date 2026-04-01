package com.wurtzitane.vivisection.common.util;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.item.CCFoodDefinition;
import com.wurtzitane.vivisection.common.item.CCFoodEffect;
import com.wurtzitane.vivisection.common.item.CCFoodItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CCPotionUtil {

    private static final ResourceLocation SLOW_FALLING = new ResourceLocation("minecraft", "slow_falling");
    private static final Set<String> WARNED_UNSUPPORTED_EFFECTS = new HashSet<String>();

    private CCPotionUtil() {
    }

    public static boolean isBeneficial(Potion potion) {
        return potion != null && potion.isBeneficial();
    }

    public static boolean isHarmful(Potion potion) {
        return potion != null && potion.isBadEffect();
    }

    public static PotionEffect withDuration(PotionEffect effect, int duration) {
        PotionEffect mutated = new PotionEffect(
            effect.getPotion(),
            duration,
            effect.getAmplifier(),
            effect.getIsAmbient(),
            effect.doesShowParticles()
        );
        mutated.setCurativeItems(effect.getCurativeItems());
        return mutated;
    }

    public static int reduceHarmfulEffects(EntityLivingBase entity, float durationFactor, int flatTicks) {
        List<PotionEffect> replacements = new ArrayList<PotionEffect>();
        List<Potion> removals = new ArrayList<Potion>();
        int touched = 0;

        for (PotionEffect activeEffect : new ArrayList<PotionEffect>(entity.getActivePotionEffects())) {
            if (!isHarmful(activeEffect.getPotion())) {
                continue;
            }
            touched++;
            int reducedDuration = Math.max(0, Math.round(activeEffect.getDuration() * durationFactor) - flatTicks);
            removals.add(activeEffect.getPotion());
            if (reducedDuration > 0) {
                replacements.add(withDuration(activeEffect, reducedDuration));
            }
        }

        for (Potion potion : removals) {
            entity.removePotionEffect(potion);
        }
        for (PotionEffect replacement : replacements) {
            entity.addPotionEffect(replacement);
        }
        return touched;
    }

    @Nullable
    public static Potion resolvePotion(ResourceLocation potionId, String sourceDescription) {
        if (SLOW_FALLING.equals(potionId)) {
            warnUnsupportedEffect(potionId, sourceDescription);
            return null;
        }

        Potion potion = Potion.getPotionFromResourceLocation(potionId.toString());
        if (potion == null) {
            warnUnsupportedEffect(potionId, sourceDescription);
        }
        return potion;
    }

    public static void auditRegisteredFoodDefinitions() {
        for (Item item : ForgeRegistries.ITEMS.getValuesCollection()) {
            if (!(item instanceof CCFoodItem)) {
                continue;
            }

            ResourceLocation registryName = item.getRegistryName();
            CCFoodDefinition definition = ((CCFoodItem) item).getFoodDefinition();
            for (CCFoodEffect effect : definition.getEffects()) {
                resolvePotion(effect.getPotionId(), registryName == null ? "unknown_food" : registryName.toString());
            }
        }
    }

    private static void warnUnsupportedEffect(ResourceLocation potionId, String sourceDescription) {
        String key = potionId.toString() + "@" + sourceDescription;
        if (WARNED_UNSUPPORTED_EFFECTS.add(key)) {
            Vivisection.LOGGER.warn("Skipping unsupported retained food effect {} on {}", potionId, sourceDescription);
        }
    }
}
