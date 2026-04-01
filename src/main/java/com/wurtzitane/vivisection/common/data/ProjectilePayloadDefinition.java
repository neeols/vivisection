package com.wurtzitane.vivisection.common.data;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

public final class ProjectilePayloadDefinition {

    public enum Kind {
        STATUS_EFFECT
    }

    private final ResourceLocation id;
    private final Kind kind;
    private final Potion potion;
    private final int duration;
    private final int amplifier;
    private final float chance;
    private final boolean allowInstant;
    private final boolean ambient;
    private final boolean showParticles;

    public ProjectilePayloadDefinition(
        ResourceLocation id,
        Kind kind,
        Potion potion,
        int duration,
        int amplifier,
        float chance,
        boolean allowInstant,
        boolean ambient,
        boolean showParticles
    ) {
        this.id = id;
        this.kind = kind;
        this.potion = potion;
        this.duration = duration;
        this.amplifier = amplifier;
        this.chance = chance;
        this.allowInstant = allowInstant;
        this.ambient = ambient;
        this.showParticles = showParticles;
    }

    public ResourceLocation getId() {
        return id;
    }

    public Kind getKind() {
        return kind;
    }

    public Potion getPotion() {
        return potion;
    }

    public float getChance() {
        return chance;
    }

    public boolean canApplyInstant() {
        return allowInstant;
    }

    public void apply(EntityLivingBase target, Random random) {
        if (target == null || potion == null || random.nextFloat() > chance) {
            return;
        }
        target.addPotionEffect(new PotionEffect(potion, duration, amplifier, ambient, showParticles));
    }
}
