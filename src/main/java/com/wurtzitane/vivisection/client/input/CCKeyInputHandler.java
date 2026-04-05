package com.wurtzitane.vivisection.client.input;

import com.wurtzitane.vivisection.common.item.ChestKeyUtil;
import com.wurtzitane.vivisection.common.network.ActivateAbilityMessage;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.network.ChestKeyStatusQueryMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;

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
        drainInputs(false);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        boolean handledMiddleMouse = handleChestKeyMiddleMouse();
        drainInputs(handledMiddleMouse && CCKeybindings.CHEST_KEY_STATUS.getKeyCode() == -98);
    }

    private void drainInputs(boolean skipChestKeyStatusBinding) {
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

        if (!skipChestKeyStatusBinding) {
            while (CCKeybindings.CHEST_KEY_STATUS.isPressed()) {
                sendChestKeyStatusQuery();
            }
        }
    }

    private static boolean handleChestKeyMiddleMouse() {
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 2) {
            return false;
        }
        sendChestKeyStatusQuery();
        return true;
    }

    private static void sendAll(Iterable<ResourceLocation> scoreIds) {
        for (ResourceLocation scoreId : scoreIds) {
            send(scoreId);
        }
    }

    private static void send(ResourceLocation scoreId) {
        CCNetwork.CHANNEL.sendToServer(new ActivateAbilityMessage(scoreId));
    }

    private static void sendChestKeyStatusQuery() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.player == null || minecraft.currentScreen != null || minecraft.player.isSpectator()) {
            return;
        }
        if (ChestKeyUtil.getHeldChestKey(minecraft.player).isEmpty()) {
            return;
        }

        int targetEntityId = -1;
        RayTraceResult mouseOver = minecraft.objectMouseOver;
        if (mouseOver != null && mouseOver.typeOfHit == RayTraceResult.Type.ENTITY) {
            Entity hitEntity = mouseOver.entityHit;
            if (hitEntity instanceof EntityLivingBase) {
                targetEntityId = hitEntity.getEntityId();
            }
        }
        CCNetwork.CHANNEL.sendToServer(new ChestKeyStatusQueryMessage(targetEntityId));
    }
}
