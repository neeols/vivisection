package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.entity.EntityCorpseDrop;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class CCEntities {

    private static int nextEntityId;
    private static boolean registered;

    private CCEntities() {
    }

    public static void registerEntities() {
        if (registered) {
            return;
        }
        registered = true;
        EntityRegistry.registerModEntity(
            new ResourceLocation(Tags.MOD_ID, "corpse_drop"),
            EntityCorpseDrop.class,
            "corpse_drop",
            nextEntityId++,
            Vivisection.INSTANCE,
            64,
            10,
            true
        );
    }
}
