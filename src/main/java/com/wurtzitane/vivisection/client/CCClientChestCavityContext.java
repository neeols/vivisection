package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityDisplaySnapshot;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolutionKind;
import com.wurtzitane.vivisection.common.config.CCConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.UUID;

public final class CCClientChestCavityContext {

    private static Context current;

    private CCClientChestCavityContext() {
    }

    public static void set(Context context) {
        current = context;
    }

    public static void clear() {
        current = null;
    }

    @Nullable
    public static Context getActive() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (current == null || minecraft.player == null || minecraft.currentScreen == null) {
            current = null;
            return null;
        }
        if (!(minecraft.currentScreen instanceof GuiChest) || minecraft.player.openContainer == null) {
            current = null;
            return null;
        }
        if (minecraft.player.openContainer.windowId != current.getWindowId()) {
            current = null;
            return null;
        }
        return current;
    }

    public static final class Context {

        private final int windowId;
        private final int slotCount;
        private final boolean extractionMode;
        private final String title;
        private final String targetName;
        private final ResourceLocation typeId;
        private final ResourceLocation entityId;
        @Nullable
        private final ResourceLocation assignmentTypeId;
        @Nullable
        private final ResourceLocation equipmentAugmentId;
        private final ChestCavityResolutionKind resolutionKind;
        private final CCConfig.UnsupportedEntityMode unsupportedMode;
        private final UUID compatibilityId;
        private final int dormantOverflowCount;
        private final String effectiveDisplayName;
        private final boolean customLabel;
        private final boolean chestLocked;
        private final ChestCavityDisplaySnapshot.LabelAuthorState labelAuthorState;
        private final String labelAuthorName;

        public Context(
            int windowId,
            int slotCount,
            boolean extractionMode,
            String title,
            String targetName,
            ResourceLocation typeId,
            ResourceLocation entityId,
            @Nullable ResourceLocation assignmentTypeId,
            @Nullable ResourceLocation equipmentAugmentId,
            ChestCavityResolutionKind resolutionKind,
            CCConfig.UnsupportedEntityMode unsupportedMode,
            UUID compatibilityId,
            int dormantOverflowCount,
            String effectiveDisplayName,
            boolean customLabel,
            boolean chestLocked,
            ChestCavityDisplaySnapshot.LabelAuthorState labelAuthorState,
            String labelAuthorName
        ) {
            this.windowId = windowId;
            this.slotCount = slotCount;
            this.extractionMode = extractionMode;
            this.title = title;
            this.targetName = targetName;
            this.typeId = typeId;
            this.entityId = entityId;
            this.assignmentTypeId = assignmentTypeId;
            this.equipmentAugmentId = equipmentAugmentId;
            this.resolutionKind = resolutionKind;
            this.unsupportedMode = unsupportedMode;
            this.compatibilityId = compatibilityId;
            this.dormantOverflowCount = dormantOverflowCount;
            this.effectiveDisplayName = effectiveDisplayName;
            this.customLabel = customLabel;
            this.chestLocked = chestLocked;
            this.labelAuthorState = labelAuthorState;
            this.labelAuthorName = labelAuthorName;
        }

        public int getWindowId() {
            return windowId;
        }

        public int getSlotCount() {
            return slotCount;
        }

        public boolean isExtractionMode() {
            return extractionMode;
        }

        public String getTitle() {
            return title;
        }

        public String getTargetName() {
            return targetName;
        }

        public ResourceLocation getTypeId() {
            return typeId;
        }

        public ResourceLocation getEntityId() {
            return entityId;
        }

        @Nullable
        public ResourceLocation getAssignmentTypeId() {
            return assignmentTypeId;
        }

        @Nullable
        public ResourceLocation getEquipmentAugmentId() {
            return equipmentAugmentId;
        }

        public ChestCavityResolutionKind getResolutionKind() {
            return resolutionKind;
        }

        public CCConfig.UnsupportedEntityMode getUnsupportedMode() {
            return unsupportedMode;
        }

        public UUID getCompatibilityId() {
            return compatibilityId;
        }

        public int getDormantOverflowCount() {
            return dormantOverflowCount;
        }

        public String getEffectiveDisplayName() {
            return effectiveDisplayName;
        }

        public boolean hasCustomLabel() {
            return customLabel;
        }

        public boolean isChestLocked() {
            return chestLocked;
        }

        public ChestCavityDisplaySnapshot.LabelAuthorState getLabelAuthorState() {
            return labelAuthorState;
        }

        public String getLabelAuthorName() {
            return labelAuthorName;
        }
    }
}
