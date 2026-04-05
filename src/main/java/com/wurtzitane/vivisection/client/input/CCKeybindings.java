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

    private static final String ABILITY_CATEGORY = "category.vivisection.organ_abilities";
    private static final String TOOL_CATEGORY = "category.vivisection.tools";
    private static final int MIDDLE_MOUSE_KEY_CODE = -98;

    public static final List<ResourceLocation> UTILITY_ABILITY_LIST = new ArrayList<ResourceLocation>();
    public static final List<ResourceLocation> ATTACK_ABILITY_LIST = new ArrayList<ResourceLocation>();
    public static final Map<KeyBinding, ResourceLocation> INDIVIDUAL_BINDINGS =
        new LinkedHashMap<KeyBinding, ResourceLocation>();

    public static KeyBinding UTILITY_ABILITIES;
    public static KeyBinding ATTACK_ABILITIES;
    public static KeyBinding CHEST_KEY_STATUS;

    private static boolean registered;

    private CCKeybindings() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        UTILITY_ABILITIES = registerAbilityKey("utility_abilities", Keyboard.KEY_V);
        ATTACK_ABILITIES = registerAbilityKey("attack_abilities", Keyboard.KEY_R);
        CHEST_KEY_STATUS = registerToolKey("chest_key_status", MIDDLE_MOUSE_KEY_CODE);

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
        KeyBinding keyBinding = registerAbilityKey(abilityId.getPath(), Keyboard.KEY_DECIMAL);
        INDIVIDUAL_BINDINGS.put(keyBinding, abilityId);
    }

    private static KeyBinding registerAbilityKey(String path, int defaultKey) {
        KeyBinding keyBinding = new KeyBinding("key.vivisection." + path, defaultKey, ABILITY_CATEGORY);
        ClientRegistry.registerKeyBinding(keyBinding);
        return keyBinding;
    }

    private static KeyBinding registerToolKey(String path, int defaultKey) {
        KeyBinding keyBinding = new KeyBinding("key.vivisection." + path, defaultKey, TOOL_CATEGORY);
        ClientRegistry.registerKeyBinding(keyBinding);
        return keyBinding;
    }
}
