package com.seguidorpro.mod.network;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketAccionSeguidor implements IMessage {
    private int entityId;
    private int accion;

    public PacketAccionSeguidor() {}
    public PacketAccionSeguidor(int entityId, int accion) {
        this.entityId = entityId;
        this.accion = accion;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        accion = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(accion);
    }

    public static class Handler implements IMessageHandler<PacketAccionSeguidor, IMessage> {
        @Override
        public IMessage onMessage(PacketAccionSeguidor msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity e = player.world.getEntityByID(msg.entityId);
                if (e instanceof EntitySeguidor) {
                    EntitySeguidor seg = (EntitySeguidor) e;
                    if (msg.accion == 99 && !seg.isContratado()) {
                        seg.setContratado(true, player);
                    } else if (seg.esDueno(player)) {
                        if (msg.accion == 50) {
                            seg.setSlim(!seg.isSlim());
                        } else if (msg.accion == 60) {
                            player.openGui(SeguidorMod.instance, 3, player.world, seg.getEntityId(), 0, 0);
                        } else if (msg.accion == 70) {
                            seg.asignarHogar(player);
                        } else if (msg.accion == 80) {
                            seg.iniciarMineria(player);
                        } else if (msg.accion == 81) {
                            seg.iniciarTala(player);
                        } else {
                            seg.setModo(msg.accion);
                        }
                    }
                }
            });
            return null;
        }
    }
}
