package com.wurtzitane.vivisection.compat.groovy;

import com.cleanroommc.groovyscript.api.GroovyPlugin;
import com.cleanroommc.groovyscript.compat.mods.GroovyContainer;
import com.cleanroommc.groovyscript.compat.mods.GroovyPropertyContainer;
import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraftforge.fml.common.Optional;

@Optional.Interface(modid = "groovyscript", iface = "com.cleanroommc.groovyscript.api.GroovyPlugin", striprefs = true)
public final class VivisectionGroovyPlugin implements GroovyPlugin {

    @Override
    public String getModId() {
        return Tags.MOD_ID;
    }

    @Override
    public String getContainerName() {
        return Tags.MOD_NAME;
    }

    @Override
    public GroovyPropertyContainer createGroovyPropertyContainer() {
        return CCConfig.INSTANCE.ENABLE_GROOVYSCRIPT ? new VivisectionGroovyPropertyContainer() : null;
    }

    @Override
    public void onCompatLoaded(GroovyContainer<?> container) {
        if (CCConfig.INSTANCE.getData().debug.logGroovyBridge) {
            Vivisection.LOGGER.info("Vivisection GroovyScript bridge attached for container {}", container.getContainerName());
        }
    }
}
