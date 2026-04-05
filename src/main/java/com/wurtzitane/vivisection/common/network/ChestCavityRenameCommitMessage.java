package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.common.inventory.ChestCavityRenameContainer;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ChestCavityRenameCommitMessage implements IMessage {

    private int windowId;
    private String rawText;

    public ChestCavityRenameCommitMessage() {
    }

    public ChestCavityRenameCommitMessage(int windowId, String rawText) {
        this.windowId = windowId;
        this.rawText = rawText;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.windowId = buf.readInt();
        this.rawText = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.windowId);
        ByteBufUtils.writeUTF8String(buf, this.rawText);
    }

    public static final class Handler implements IMessageHandler<ChestCavityRenameCommitMessage, IMessage> {

        @Override
        public IMessage onMessage(ChestCavityRenameCommitMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> commit(player, message));
            return null;
        }

        private void commit(EntityPlayerMP player, ChestCavityRenameCommitMessage message) {
            if (player == null || player.openContainer == null || player.openContainer.windowId != message.windowId) {
                return;
            }
            if (player.openContainer instanceof ChestCavityRenameContainer) {
                ((ChestCavityRenameContainer) player.openContainer).attemptCommit(message.rawText);
            }
        }
    }
}
