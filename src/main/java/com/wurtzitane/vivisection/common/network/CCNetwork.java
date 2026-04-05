package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.Tags;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class CCNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    private static boolean initialized;

    private CCNetwork() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CHANNEL.registerMessage(ActivateAbilityMessage.Handler.class, ActivateAbilityMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ChestCavityScreenContextMessage.Handler.class, ChestCavityScreenContextMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(ChestKeyStatusQueryMessage.Handler.class, ChestKeyStatusQueryMessage.class, 2, Side.SERVER);
        CHANNEL.registerMessage(ChestCavityRenameScreenMessage.Handler.class, ChestCavityRenameScreenMessage.class, 3, Side.CLIENT);
        CHANNEL.registerMessage(ChestCavityRenameCommitMessage.Handler.class, ChestCavityRenameCommitMessage.class, 4, Side.SERVER);
    }
}
