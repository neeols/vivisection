package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraftforge.fml.common.Loader;

public final class GregTechCompatBootstrap {

    private GregTechCompatBootstrap() {
    }

    public static void preInit() {
        if (!CCConfig.INSTANCE.ENABLE_GREGTECH_COMPAT || !Loader.isModLoaded("gregtech")) {
            return;
        }
        Vivisection.LOGGER.info("GregTech compat enabled; waiting for GregTech MTE registry event.");
    }
}
