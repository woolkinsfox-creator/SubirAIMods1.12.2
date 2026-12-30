package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntitySeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketEditarSeguidor implements IMessage {
    private int entityId;
    private String nuevoNombre;

    public PacketEditarSeguidor() {}
    public PacketEditarSeguidor(int entityId, String nuevoNombre) {
        this.entityId = entityId;
        this.nuevoNombre = nuevoNombre;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        nuevoNombre = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, nuevoNombre);
    }

    public static class Handler implements IMessageHandler<PacketEditarSeguidor, IMessage> {
        @Override
        public IMessage onMessage(PacketEditarSeguidor msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity e = player.world.getEntityByID(msg.entityId);
                if (e instanceof EntitySeguidor) {
                    EntitySeguidor seg = (EntitySeguidor) e;
                    if (seg.esDueno(player)) {
                        seg.setCustomNameTag(msg.nuevoNombre);
                        seg.setAlwaysRenderNameTag(true);
                    }
                }
            });
            return null;
        }
    }
}
