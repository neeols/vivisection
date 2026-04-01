package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class GregTechCompatEventBridge {

    private static final String MTE_EVENT_CLASS = "gregtech.api.metatileentity.registry.MTEManager$MTERegistryEvent";
    private static boolean attemptedRegistration;

    private GregTechCompatEventBridge() {
    }

    @SubscribeEvent
    public static void onAnyEvent(Event event) {
        if (attemptedRegistration
            || !CCConfig.INSTANCE.ENABLE_GREGTECH_COMPAT
            || !Loader.isModLoaded("gregtech")
            || event == null
            || !MTE_EVENT_CLASS.equals(event.getClass().getName())) {
            return;
        }

        attemptedRegistration = true;
        try {
            GTCompatRegistrar.ensureRegistry();
            GTCompatRegistrar.register();
        } catch (Throwable throwable) {
            Vivisection.LOGGER.error("Failed to register GregTech Vivisection freezer compat.", throwable);
        }
    }
}
