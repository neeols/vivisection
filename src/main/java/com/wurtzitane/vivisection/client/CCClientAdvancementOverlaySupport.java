package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.advancement.CCAdvancementOverlayManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.FolderResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

@SideOnly(Side.CLIENT)
public final class CCClientAdvancementOverlaySupport {

    private static boolean installed;

    private CCClientAdvancementOverlaySupport() {
    }

    public static void installRuntimePack() {
        if (installed || !CCAdvancementOverlayManager.hasRuntimeAssets()) {
            return;
        }

        File runtimePackRoot = CCAdvancementOverlayManager.getRuntimePackRoot();
        Minecraft minecraft = Minecraft.getMinecraft();
        List<IResourcePack> defaultPacks = defaultResourcePacks(minecraft);
        defaultPacks.add(new FolderResourcePack(runtimePackRoot));
        minecraft.refreshResources();
        installed = true;
        Vivisection.LOGGER.info("Installed Vivisection runtime advancement overlay pack {}", runtimePackRoot);
    }

    @SuppressWarnings("unchecked")
    private static List<IResourcePack> defaultResourcePacks(Minecraft minecraft) {
        try {
            Field field = ReflectionHelper.findField(
                Minecraft.class,
                "defaultResourcePacks",
                "field_110449_ao"
            );
            return (List<IResourcePack>) field.get(minecraft);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Failed to access Minecraft default resource packs for Vivisection overlays", exception);
        }
    }
}
