package com.wurtzitane.vivisection.client.input;

import com.wurtzitane.vivisection.common.network.ActivateAbilityMessage;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;

import java.util.Map;

public final class CCKeyInputHandler {

    private static final CCKeyInputHandler INSTANCE = new CCKeyInputHandler();

    private static boolean registered;

    private CCKeyInputHandler() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (Minecraft.getMinecraft().player == null) {
            return;
        }

        while (CCKeybindings.UTILITY_ABILITIES.isPressed()) {
            sendAll(CCKeybindings.getUtilityAbilities());
        }

        while (CCKeybindings.ATTACK_ABILITIES.isPressed()) {
            sendAll(CCKeybindings.getAttackAbilities());
        }

        for (Map.Entry<KeyBinding, ResourceLocation> entry : CCKeybindings.INDIVIDUAL_BINDINGS.entrySet()) {
            while (entry.getKey().isPressed()) {
                send(entry.getValue());
            }
        }
    }

    private static void sendAll(Iterable<ResourceLocation> scoreIds) {
        for (ResourceLocation scoreId : scoreIds) {
            send(scoreId);
        }
    }

    private static void send(ResourceLocation scoreId) {
        CCNetwork.CHANNEL.sendToServer(new ActivateAbilityMessage(scoreId));
    }
}
