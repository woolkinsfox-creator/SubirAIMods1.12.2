package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketIniciarExpedicion implements IMessage {
    private int entityId, tipoExpedicion;
    public PacketIniciarExpedicion() {}
    public PacketIniciarExpedicion(int entityId, int tipoExpedicion) { this.entityId = entityId; this.tipoExpedicion = tipoExpedicion; }
    @Override public void fromBytes(ByteBuf buf) { this.entityId = buf.readInt(); this.tipoExpedicion = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(this.entityId); buf.writeInt(this.tipoExpedicion); }
    public static class Handler implements IMessageHandler<PacketIniciarExpedicion, IMessage> {
        @Override
        public IMessage onMessage(PacketIniciarExpedicion message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity ent = player.world.getEntityByID(message.entityId);
                if (ent instanceof EntityColono) {
                    EntityColono colono = (EntityColono) ent;
                    if (!colono.tieneCamaValida()) {
                        player.sendMessage(new TextComponentString(TextFormatting.RED + "El colono necesita una cama asignada para trabajar."));
                        return;
                    }
                    colono.iniciarExpedicion(message.tipoExpedicion);
                    player.sendMessage(new TextComponentString(TextFormatting.AQUA + colono.getProfesion().titulo + " ha salido. Volvera en 1 minuto!"));
                }
            });
            return null;
        }
    }
}
