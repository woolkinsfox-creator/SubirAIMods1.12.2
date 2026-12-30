package com.baculopets.mod.network;

import com.baculopets.mod.item.ItemBaculoOrdenes;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketCambiarOrdenBaculo implements IMessage {
    private int d;
    public PacketCambiarOrdenBaculo() {}
    public PacketCambiarOrdenBaculo(int d) { this.d = d; }
    @Override public void fromBytes(ByteBuf b) { d = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(d); }

    public static class Handler implements IMessageHandler<PacketCambiarOrdenBaculo, IMessage> {
        @Override
        public IMessage onMessage(PacketCambiarOrdenBaculo m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                if (p.getHeldItemMainhand().getItem() instanceof ItemBaculoOrdenes) {
                    ItemBaculoOrdenes.cambiarOrden(p.getHeldItemMainhand(), m.d, p);
                }
            });
            return null;
        }
    }
}
