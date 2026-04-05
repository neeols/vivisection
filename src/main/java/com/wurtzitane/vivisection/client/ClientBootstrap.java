package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.client.render.RenderCorpseDrop;
import com.wurtzitane.vivisection.client.input.CCKeyInputHandler;
import com.wurtzitane.vivisection.client.input.CCKeybindings;
import com.wurtzitane.vivisection.common.entity.EntityCorpseDrop;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public final class ClientBootstrap {

    private ClientBootstrap() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(EntityCorpseDrop.class, RenderCorpseDrop::new);
    }

    public static void init(FMLInitializationEvent event) {
        CCKeybindings.register();
        CCKeyInputHandler.register();
    }

    public static void postInit(FMLPostInitializationEvent event) {
        CCAdvancements.buildRuntimeOverlayPack();
        CCClientAdvancementOverlaySupport.installRuntimePack();
    }
}
