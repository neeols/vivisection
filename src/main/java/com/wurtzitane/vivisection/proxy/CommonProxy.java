package com.wurtzitane.vivisection.proxy;

import com.wurtzitane.vivisection.common.CommonBootstrap;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        CommonBootstrap.preInit(event);
    }

    public void init(FMLInitializationEvent event) {
        CommonBootstrap.init(event);
    }

    public void postInit(FMLPostInitializationEvent event) {
        CommonBootstrap.postInit(event);
    }

    public void serverStarting(FMLServerStartingEvent event) {
        CommonBootstrap.serverStarting(event);
    }

    public void serverStarted(FMLServerStartedEvent event) {
        CommonBootstrap.serverStarted(event);
    }
}
