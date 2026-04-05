package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityLockUtil;
import com.wurtzitane.vivisection.common.item.ChestKeyUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ChestKeyStatusQueryMessage implements IMessage {

    private int targetEntityId;

    public ChestKeyStatusQueryMessage() {
    }

    public ChestKeyStatusQueryMessage(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.targetEntityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.targetEntityId);
    }

    public static final class Handler implements IMessageHandler<ChestKeyStatusQueryMessage, IMessage> {

        @Override
        public IMessage onMessage(ChestKeyStatusQueryMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> query(player, message.targetEntityId));
            return null;
        }

        private void query(EntityPlayerMP player, int targetEntityId) {
            if (player == null || player.isSpectator()) {
                return;
            }
            ItemStack heldChestKey = ChestKeyUtil.getHeldChestKey(player);
            if (heldChestKey.isEmpty()) {
                return;
            }
            ChestCavityLockUtil.sendStatusQuery(player, targetEntityId);
        }
    }
}
