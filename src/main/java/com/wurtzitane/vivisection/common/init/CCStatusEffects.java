package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.potion.CCStatusEffect;
import com.wurtzitane.vivisection.common.potion.CooldownStatusEffect;
import com.wurtzitane.vivisection.common.potion.FurnacePowerStatusEffect;
import com.wurtzitane.vivisection.common.potion.ImmunosuppressedStatusEffect;
import com.wurtzitane.vivisection.common.potion.AnesthetizedStatusEffect;
import com.wurtzitane.vivisection.common.potion.OrganRejectionStatusEffect;
import com.wurtzitane.vivisection.common.potion.RuminatingStatusEffect;
import com.wurtzitane.vivisection.common.potion.TomophobicShockStatusEffect;
import com.wurtzitane.vivisection.common.potion.WaterVulnerabilityStatusEffect;
import net.minecraft.potion.Potion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CCStatusEffects {

    private static final List<Potion> ALL_EFFECTS = new ArrayList<Potion>();

    public static final Potion ORGAN_REJECTION = register("organ_rejection", new OrganRejectionStatusEffect());
    public static final Potion ARROW_DODGE_COOLDOWN = register("arrow_dodge_cooldown", new CooldownStatusEffect());
    public static final Potion ANESTHETIZED = register("anesthetized", new AnesthetizedStatusEffect());
    public static final Potion DRAGON_BOMB_COOLDOWN = register("dragon_bomb_cooldown", new CooldownStatusEffect());
    public static final Potion DRAGON_BREATH_COOLDOWN = register("dragon_breath_cooldown", new CooldownStatusEffect());
    public static final Potion EXPLOSION_COOLDOWN = register("explosion_cooldown", new CooldownStatusEffect());
    public static final Potion FORCEFUL_SPIT_COOLDOWN = register("forceful_spit_cooldown", new CooldownStatusEffect());
    public static final Potion FURNACE_POWER = register("furnace_power", new FurnacePowerStatusEffect());
    public static final Potion GHASTLY_COOLDOWN = register("ghastly_cooldown", new CooldownStatusEffect());
    public static final Potion IMMUNOSUPPRESSED = register("immunosuppressed", new ImmunosuppressedStatusEffect());
    public static final Potion IRON_REPAIR_COOLDOWN = register("iron_repair_cooldown", new CooldownStatusEffect());
    public static final Potion PYROMANCY_COOLDOWN = register("pyromancy_cooldown", new CooldownStatusEffect());
    public static final Potion RUMINATING = register("ruminating", new RuminatingStatusEffect());
    public static final Potion SHULKER_BULLET_COOLDOWN = register("shulker_bullet_cooldown", new CooldownStatusEffect());
    public static final Potion SILK_COOLDOWN = register("silk_cooldown", new CooldownStatusEffect());
    public static final Potion TOMOPHOBIC_SHOCK = register("tomophobic_shock", new TomophobicShockStatusEffect());
    public static final Potion VENOM_COOLDOWN = register("venom_cooldown", new CooldownStatusEffect());
    public static final Potion WATER_VULNERABILITY = register("water_vulnerability", new WaterVulnerabilityStatusEffect());

    private CCStatusEffects() {
    }

    public static List<Potion> getAll() {
        return Collections.unmodifiableList(ALL_EFFECTS);
    }

    private static <T extends Potion> T register(String name, T potion) {
        potion.setRegistryName(Tags.MOD_ID, name);
        potion.setPotionName("effect." + Tags.MOD_ID + "." + name);
        ALL_EFFECTS.add(potion);
        return potion;
    }
}
