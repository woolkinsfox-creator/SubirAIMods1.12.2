package com.seguidorpro.mod.network;

import com.seguidorpro.mod.item.ItemBastonOrdenes;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketCambiarModoBaston implements IMessage {
    private int dWheel;
    public PacketCambiarModoBaston() {}
    public PacketCambiarModoBaston(int dWheel) { this.dWheel = dWheel; }
    @Override public void fromBytes(ByteBuf buf) { this.dWheel = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(this.dWheel); }
    public static class Handler implements IMessageHandler<PacketCambiarModoBaston, IMessage> {
        @Override
        public IMessage onMessage(PacketCambiarModoBaston message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                ItemStack held = player.getHeldItemMainhand();
                if (held.getItem() instanceof ItemBastonOrdenes) ItemBastonOrdenes.cambiarModo(held, message.dWheel, player);
            });
            return null;
        }
    }
}
