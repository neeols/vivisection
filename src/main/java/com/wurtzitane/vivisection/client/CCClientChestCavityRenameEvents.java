package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.client.gui.GuiChestCavityRename;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiRepair;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class CCClientChestCavityRenameEvents {

    private CCClientChestCavityRenameEvents() {
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        if (!(event.getGui() instanceof GuiRepair)) {
            return;
        }
        CCClientChestCavityRenameContext.Context context = resolveContext();
        if (context == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        event.setGui(new GuiChestCavityRename(minecraft.player.openContainer, context));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!(minecraft.currentScreen instanceof GuiRepair)) {
            return;
        }
        CCClientChestCavityRenameContext.Context context = resolveContext();
        if (context == null) {
            return;
        }
        minecraft.displayGuiScreen(new GuiChestCavityRename(minecraft.player.openContainer, context));
    }

    private static CCClientChestCavityRenameContext.Context resolveContext() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.player == null || minecraft.player.openContainer == null) {
            return null;
        }

        CCClientChestCavityRenameContext.Context context =
            CCClientChestCavityRenameContext.getActive(minecraft.player.openContainer.windowId);
        return context;
    }
}
