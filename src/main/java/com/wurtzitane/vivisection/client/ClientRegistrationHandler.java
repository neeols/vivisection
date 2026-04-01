package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.init.CCBlocks;
import com.wurtzitane.vivisection.common.init.CCItems;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class ClientRegistrationHandler {

    private ClientRegistrationHandler() {
    }

    @SubscribeEvent
    public static void onModelRegistry(ModelRegistryEvent event) {
        CCItems.registerModels();
        CCBlocks.registerModels();
    }
}
