package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.client.CCClientChestCavityRenameContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ChestCavityRenameScreenMessage implements IMessage {

    private int windowId;
    private String initialRawText;
    private String defaultDisplayName;
    private String currentEffectiveDisplayName;
    private boolean customLabel;

    public ChestCavityRenameScreenMessage() {
    }

    public ChestCavityRenameScreenMessage(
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

    @Override
    public void fromBytes(ByteBuf buf) {
        this.windowId = buf.readInt();
        this.initialRawText = ByteBufUtils.readUTF8String(buf);
        this.defaultDisplayName = ByteBufUtils.readUTF8String(buf);
        this.currentEffectiveDisplayName = ByteBufUtils.readUTF8String(buf);
        this.customLabel = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.windowId);
        ByteBufUtils.writeUTF8String(buf, this.initialRawText);
        ByteBufUtils.writeUTF8String(buf, this.defaultDisplayName);
        ByteBufUtils.writeUTF8String(buf, this.currentEffectiveDisplayName);
        buf.writeBoolean(this.customLabel);
    }

    public static final class Handler implements IMessageHandler<ChestCavityRenameScreenMessage, IMessage> {

        @Override
        public IMessage onMessage(ChestCavityRenameScreenMessage message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                CCClientChestCavityRenameContext.Context context =
                    new CCClientChestCavityRenameContext.Context(
                        message.windowId,
                        message.initialRawText,
                        message.defaultDisplayName,
                        message.currentEffectiveDisplayName,
                        message.customLabel
                    );
                CCClientChestCavityRenameContext.set(context);
            });
            return null;
        }
    }
}
