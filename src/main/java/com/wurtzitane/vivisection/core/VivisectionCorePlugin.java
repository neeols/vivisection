package com.wurtzitane.vivisection.core;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import zone.rong.mixinbooter.IEarlyMixinLoader;

@IFMLLoadingPlugin.Name("VivisectionEarlyMixinLoader")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({
    "com.wurtzitane.vivisection.core."
})
public final class VivisectionCorePlugin implements IFMLLoadingPlugin, IEarlyMixinLoader {

    private static final List<String> MIXIN_CONFIGS = Collections.singletonList("mixins.vivisection.json");

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }

    @Override
    public List<String> getMixinConfigs() {
        return MIXIN_CONFIGS;
    }
}
