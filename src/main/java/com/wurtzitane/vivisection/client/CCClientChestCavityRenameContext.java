package com.wurtzitane.vivisection.client;

import net.minecraft.client.Minecraft;

import javax.annotation.Nullable;

public final class CCClientChestCavityRenameContext {

    private static Context current;

    private CCClientChestCavityRenameContext() {
    }

    public static void set(Context context) {
        current = context;
    }

    @Nullable
    public static Context getActive(int windowId) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (current == null || minecraft.player == null || minecraft.player.openContainer == null) {
            current = null;
            return null;
        }
        if (minecraft.player.openContainer.windowId != current.getWindowId() || current.getWindowId() != windowId) {
            current = null;
            return null;
        }
        return current;
    }

    public static final class Context {

        private final int windowId;
        private final String initialRawText;
        private final String defaultDisplayName;
        private final String currentEffectiveDisplayName;
        private final boolean customLabel;

        public Context(
            int windowId,
            String initialRawText,
            String defaultDisplayName,
            String currentEffectiveDisplayName,
            boolean customLabel
        ) {
            this.windowId = windowId;
            this.initialRawText = initialRawText;
            this.defaultDisplayName = defaultDisplayName;
            this.currentEffectiveDisplayName = currentEffectiveDisplayName;
            this.customLabel = customLabel;
        }

        public int getWindowId() {
            return windowId;
        }

        public String getInitialRawText() {
            return initialRawText;
        }

        public String getDefaultDisplayName() {
            return defaultDisplayName;
        }

        public String getCurrentEffectiveDisplayName() {
            return currentEffectiveDisplayName;
        }

        public boolean hasCustomLabel() {
            return customLabel;
        }
    }
}
