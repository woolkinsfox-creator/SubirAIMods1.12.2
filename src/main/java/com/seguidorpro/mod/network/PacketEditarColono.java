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
    private int entityId;
    private String nombre;

    public PacketEditarColono() {}
    public PacketEditarColono(int entityId, String nombre) {
        this.entityId = entityId;
        this.nombre = nombre;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.nombre = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        ByteBufUtils.writeUTF8String(buf, this.nombre);
    }

    public static class Handler implements IMessageHandler<PacketEditarColono, IMessage> {
        @Override
        public IMessage onMessage(PacketEditarColono message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity ent = player.world.getEntityByID(message.entityId);
                if (ent instanceof EntityColono) {
                    ((EntityColono) ent).setNombreColono(message.nombre);
                }
            });
            return null;
        }
    }
}
