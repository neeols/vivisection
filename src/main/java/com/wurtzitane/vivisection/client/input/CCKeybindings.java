package com.wurtzitane.vivisection.client.input;

import com.wurtzitane.vivisection.common.init.CCOrganScores;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CCKeybindings {

    private static final String CATEGORY = "category.vivisection.organ_abilities";

    public static final List<ResourceLocation> UTILITY_ABILITY_LIST = new ArrayList<ResourceLocation>();
    public static final List<ResourceLocation> ATTACK_ABILITY_LIST = new ArrayList<ResourceLocation>();
    public static final Map<KeyBinding, ResourceLocation> INDIVIDUAL_BINDINGS =
        new LinkedHashMap<KeyBinding, ResourceLocation>();

    public static KeyBinding UTILITY_ABILITIES;
    public static KeyBinding ATTACK_ABILITIES;

    private static boolean registered;

    private CCKeybindings() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        UTILITY_ABILITIES = registerKey("utility_abilities", Keyboard.KEY_V);
        ATTACK_ABILITIES = registerKey("attack_abilities", Keyboard.KEY_R);

        registerAbility(CCOrganScores.CREEPY, true);
        registerAbility(CCOrganScores.DRAGON_BREATH, true);
        registerAbility(CCOrganScores.DRAGON_BOMBS, true);
        registerAbility(CCOrganScores.FORCEFUL_SPIT, true);
        registerAbility(CCOrganScores.FURNACE_POWERED, false);
        registerAbility(CCOrganScores.IRON_REPAIR, false);
        registerAbility(CCOrganScores.PYROMANCY, true);
        registerAbility(CCOrganScores.GHASTLY, true);
        registerAbility(CCOrganScores.GRAZING, false);
        registerAbility(CCOrganScores.SHULKER_BULLETS, true);
        registerAbility(CCOrganScores.SILK, false);
    }

    public static List<ResourceLocation> getUtilityAbilities() {
        return Collections.unmodifiableList(UTILITY_ABILITY_LIST);
    }

    public static List<ResourceLocation> getAttackAbilities() {
        return Collections.unmodifiableList(ATTACK_ABILITY_LIST);
    }

    private static void registerAbility(ResourceLocation abilityId, boolean attackAbility) {
        if (attackAbility) {
            ATTACK_ABILITY_LIST.add(abilityId);
        } else {
            UTILITY_ABILITY_LIST.add(abilityId);
        }
        KeyBinding keyBinding = registerKey(abilityId.getPath(), Keyboard.KEY_DECIMAL);
        INDIVIDUAL_BINDINGS.put(keyBinding, abilityId);
    }

    private static KeyBinding registerKey(String path, int defaultKey) {
        KeyBinding keyBinding = new KeyBinding("key.vivisection." + path, defaultKey, CATEGORY);
        ClientRegistry.registerKeyBinding(keyBinding);
        return keyBinding;
    }
}
