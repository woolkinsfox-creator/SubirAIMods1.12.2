package com.seguidorpro.mod.network;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketAccionSeguidor implements IMessage {
    public int entityId;
    public int accion;

    public PacketAccionSeguidor() {}

    public PacketAccionSeguidor(int entityId, int accion) {
        this.entityId = entityId;
        this.accion = accion;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.accion = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.accion);
    }

    public static class Handler implements IMessageHandler<PacketAccionSeguidor, IMessage> {
        @Override
        public IMessage onMessage(final PacketAccionSeguidor message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            final WorldServer world = player.getServerWorld();
            world.addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    Entity ent = world.getEntityByID(message.entityId);
                    if (!(ent instanceof EntitySeguidor)) return;
                    EntitySeguidor seg = (EntitySeguidor) ent;

                    if (!seg.isContratado() || !seg.esDueno(player)) {
                        player.sendMessage(new TextComponentString("Este seguidor pertenece a otro jugador."));
                        return;
                    }

                    switch (message.accion) {
                        case 1:
                            player.openGui(SeguidorMod.instance, 2, world, seg.getEntityId(), 0, 0);
                            break;
                        case 2:
                            seg.iniciarMineria(player);
                            break;
                        case 3:
                            seg.asignarHogar(player);
                            break;
                        case 4:
                            seg.iniciarTala(player);
                            break;
                    }
                }
            });
            return null;
        }
    }
}
