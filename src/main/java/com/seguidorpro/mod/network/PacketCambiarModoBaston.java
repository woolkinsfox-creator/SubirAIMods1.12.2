package com.seguidorpro.mod.network;

import com.seguidorpro.mod.item.ItemBastonOrdenes;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketCambiarModoBaston implements IMessage {
    private int d;
    public PacketCambiarModoBaston() {}
    public PacketCambiarModoBaston(int d) { this.d = d; }
    @Override public void fromBytes(ByteBuf b) { d = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(d); }
    public static class Handler implements IMessageHandler<PacketCambiarModoBaston, IMessage> {
        @Override public IMessage onMessage(PacketCambiarModoBaston m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> { if (p.getHeldItemMainhand().getItem() instanceof ItemBastonOrdenes) ItemBastonOrdenes.cambiarModo(p.getHeldItemMainhand(), m.d, p); });
            return null;
        }
    }
}
