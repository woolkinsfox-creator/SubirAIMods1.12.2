package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketEditarColono implements IMessage {
    private int id;
    private String nom;
    public PacketEditarColono() {}
    public PacketEditarColono(int id, String nom) { this.id = id; this.nom = nom; }
    @Override public void fromBytes(ByteBuf b) { id = b.readInt(); nom = ByteBufUtils.readUTF8String(b); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(id); ByteBufUtils.writeUTF8String(b, nom); }
    public static class Handler implements IMessageHandler<PacketEditarColono, IMessage> {
        @Override public IMessage onMessage(PacketEditarColono m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> { Entity e = p.world.getEntityByID(m.id); if (e instanceof EntityColono) { EntityColono col = (EntityColono) e; col.setNombreColono(m.nom); } });
            return null;
        }
    }
}
