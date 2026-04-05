package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.client.CCClientChestCavityContext;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityDisplaySnapshot;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolution;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityResolutionKind;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.inventory.ChestCavityContainer;
import com.wurtzitane.vivisection.common.inventory.ChestCavityExtractionContainer;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import javax.annotation.Nullable;
import java.util.UUID;

public final class ChestCavityScreenContextMessage implements IMessage {

    private int windowId;
    private int slotCount;
    private boolean extractionMode;
    private String title;
    private String targetName;
    private ResourceLocation typeId;
    private ResourceLocation entityId;
    @Nullable
    private ResourceLocation assignmentTypeId;
    @Nullable
    private ResourceLocation equipmentAugmentId;
    private ChestCavityResolutionKind resolutionKind;
    private CCConfig.UnsupportedEntityMode unsupportedMode;
    private UUID compatibilityId;
    private int dormantOverflowCount;
    private String effectiveDisplayName;
    private boolean customLabel;
    private boolean chestLocked;
    private ChestCavityDisplaySnapshot.LabelAuthorState labelAuthorState;
    private String labelAuthorName;

    public ChestCavityScreenContextMessage() {
    }

    public ChestCavityScreenContextMessage(
        int windowId,
        int slotCount,
        boolean extractionMode,
        String title,
        String targetName,
        ChestCavityInstance chestCavity
    ) {
        ChestCavityResolution resolution = chestCavity.getResolution();
        this.windowId = windowId;
        this.slotCount = slotCount;
        this.extractionMode = extractionMode;
        this.title = title;
        this.targetName = targetName;
        this.typeId = chestCavity.getChestCavityTypeId();
        this.entityId = resolution.getEntityId();
        this.assignmentTypeId = resolution.getAssignmentTypeId();
        this.equipmentAugmentId = chestCavity.getEquipmentAugmentId();
        this.resolutionKind = resolution.getKind();
        this.unsupportedMode = resolution.getUnsupportedMode();
        this.compatibilityId = chestCavity.getCompatibilityId();
        this.dormantOverflowCount = chestCavity.getDormantOverflowCount();
        this.effectiveDisplayName = chestCavity.getEffectiveDisplayName();
        this.customLabel = chestCavity.hasCustomLabel();
        this.chestLocked = chestCavity.isChestLocked();
        this.labelAuthorState = chestCavity.hasLabelAuthor()
            ? (chestCavity.isLabelAuthorRevealed()
                ? ChestCavityDisplaySnapshot.LabelAuthorState.REVEALED
                : ChestCavityDisplaySnapshot.LabelAuthorState.CONCEALED)
            : ChestCavityDisplaySnapshot.LabelAuthorState.NONE;
        this.labelAuthorName = chestCavity.isLabelAuthorRevealed() && chestCavity.getLabelAuthorName() != null
            ? chestCavity.getLabelAuthorName()
            : "";
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.windowId = buf.readInt();
        this.slotCount = buf.readInt();
        this.extractionMode = buf.readBoolean();
        this.title = ByteBufUtils.readUTF8String(buf);
        this.targetName = ByteBufUtils.readUTF8String(buf);
        this.typeId = new ResourceLocation(ByteBufUtils.readUTF8String(buf));
        this.entityId = new ResourceLocation(ByteBufUtils.readUTF8String(buf));
        String assignment = ByteBufUtils.readUTF8String(buf);
        this.assignmentTypeId = assignment.isEmpty() ? null : new ResourceLocation(assignment);
        String augment = ByteBufUtils.readUTF8String(buf);
        this.equipmentAugmentId = augment.isEmpty() ? null : new ResourceLocation(augment);
        this.resolutionKind = ChestCavityResolutionKind.valueOf(ByteBufUtils.readUTF8String(buf));
        this.unsupportedMode = CCConfig.UnsupportedEntityMode.valueOf(ByteBufUtils.readUTF8String(buf));
        this.compatibilityId = UUID.fromString(ByteBufUtils.readUTF8String(buf));
        this.dormantOverflowCount = buf.readInt();
        this.effectiveDisplayName = ByteBufUtils.readUTF8String(buf);
        this.customLabel = buf.readBoolean();
        this.chestLocked = buf.readBoolean();
        this.labelAuthorState = ChestCavityDisplaySnapshot.LabelAuthorState.valueOf(ByteBufUtils.readUTF8String(buf));
        this.labelAuthorName = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.windowId);
        buf.writeInt(this.slotCount);
        buf.writeBoolean(this.extractionMode);
        ByteBufUtils.writeUTF8String(buf, this.title);
        ByteBufUtils.writeUTF8String(buf, this.targetName);
        ByteBufUtils.writeUTF8String(buf, this.typeId.toString());
        ByteBufUtils.writeUTF8String(buf, this.entityId.toString());
        ByteBufUtils.writeUTF8String(buf, this.assignmentTypeId == null ? "" : this.assignmentTypeId.toString());
        ByteBufUtils.writeUTF8String(buf, this.equipmentAugmentId == null ? "" : this.equipmentAugmentId.toString());
        ByteBufUtils.writeUTF8String(buf, this.resolutionKind.name());
        ByteBufUtils.writeUTF8String(buf, this.unsupportedMode.name());
        ByteBufUtils.writeUTF8String(buf, this.compatibilityId.toString());
        buf.writeInt(this.dormantOverflowCount);
        ByteBufUtils.writeUTF8String(buf, this.effectiveDisplayName);
        buf.writeBoolean(this.customLabel);
        buf.writeBoolean(this.chestLocked);
        ByteBufUtils.writeUTF8String(buf, this.labelAuthorState.name());
        ByteBufUtils.writeUTF8String(buf, this.labelAuthorName);
    }

    public static final class Handler implements IMessageHandler<ChestCavityScreenContextMessage, IMessage> {

        @Override
        public IMessage onMessage(ChestCavityScreenContextMessage message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                CCClientChestCavityContext.set(
                    new CCClientChestCavityContext.Context(
                        message.windowId,
                        message.slotCount,
                        message.extractionMode,
                        message.title,
                        message.targetName,
                        message.typeId,
                        message.entityId,
                        message.assignmentTypeId,
                        message.equipmentAugmentId,
                        message.resolutionKind,
                        message.unsupportedMode,
                        message.compatibilityId,
                        message.dormantOverflowCount,
                        message.effectiveDisplayName,
                        message.customLabel,
                        message.chestLocked,
                        message.labelAuthorState,
                        message.labelAuthorName
                    )
                );
                Container openContainer = Minecraft.getMinecraft().player == null
                    ? null
                    : Minecraft.getMinecraft().player.openContainer;
                if (openContainer == null || openContainer.windowId != message.windowId) {
                    return;
                }
                if (openContainer instanceof ChestCavityContainer) {
                    ChestCavityContainer chestContainer = (ChestCavityContainer) openContainer;
                    chestContainer.getChestInventory().setClientLockedOverride(Boolean.valueOf(message.chestLocked));
                } else if (openContainer instanceof ChestCavityExtractionContainer) {
                    ChestCavityExtractionContainer extractionContainer = (ChestCavityExtractionContainer) openContainer;
                    extractionContainer.getExtractionInventory().setClientLockedOverride(Boolean.valueOf(message.chestLocked));
                }
            });
            return null;
        }
    }
}
