package com.wurtzitane.vivisection.common.network;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.event.CCOrganActivationListeners;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ActivateAbilityMessage implements IMessage {

    private ResourceLocation scoreId;

    public ActivateAbilityMessage() {
    }

    public ActivateAbilityMessage(ResourceLocation scoreId) {
        this.scoreId = scoreId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.scoreId = new ResourceLocation(ByteBufUtils.readUTF8String(buf));
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.scoreId.toString());
    }

    public static final class Handler implements IMessageHandler<ActivateAbilityMessage, IMessage> {

        @Override
        public IMessage onMessage(ActivateAbilityMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> activate(player, message.scoreId));
            return null;
        }

        private void activate(EntityPlayerMP player, ResourceLocation scoreId) {
            if (player == null || scoreId == null || player.isSpectator()) {
                return;
            }

            ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(player);

            CCOrganActivationListeners.activate(scoreId, chestCavity);
        }
    }
}
