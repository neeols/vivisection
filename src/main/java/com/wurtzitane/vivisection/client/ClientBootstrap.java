package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.client.input.CCKeyInputHandler;
import com.wurtzitane.vivisection.client.input.CCKeybindings;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public final class ClientBootstrap {

    private ClientBootstrap() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
    }

    public static void init(FMLInitializationEvent event) {
        CCKeybindings.register();
        CCKeyInputHandler.register();
    }

    public static void postInit(FMLPostInitializationEvent event) {
    }
}
