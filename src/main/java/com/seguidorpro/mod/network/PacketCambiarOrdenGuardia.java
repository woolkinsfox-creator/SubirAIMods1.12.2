package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketCambiarOrdenGuardia implements IMessage {
    private int id;
    public PacketCambiarOrdenGuardia() {}
    public PacketCambiarOrdenGuardia(int id) { this.id = id; }
    @Override public void fromBytes(ByteBuf b) { id = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(id); }
    public static class Handler implements IMessageHandler<PacketCambiarOrdenGuardia, IMessage> {
        @Override public IMessage onMessage(PacketCambiarOrdenGuardia m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> { Entity e = p.world.getEntityByID(m.id); if (e instanceof EntityColono) { EntityColono g = (EntityColono) e; g.setModoPatrulla(!g.isModoPatrulla()); } });
            return null;
        }
    }
}
