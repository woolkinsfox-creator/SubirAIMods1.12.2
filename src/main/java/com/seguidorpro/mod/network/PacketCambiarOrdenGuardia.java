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

public class PacketCambiarOrdenGuardia implements IMessage {
    private int entityId;
    public PacketCambiarOrdenGuardia() {}
    public PacketCambiarOrdenGuardia(int entityId) { this.entityId = entityId; }
    @Override public void fromBytes(ByteBuf buf) { this.entityId = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(this.entityId); }
    public static class Handler implements IMessageHandler<PacketCambiarOrdenGuardia, IMessage> {
        @Override
        public IMessage onMessage(PacketCambiarOrdenGuardia message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity ent = player.world.getEntityByID(message.entityId);
                if (ent instanceof EntityColono) {
                    EntityColono g = (EntityColono) ent;
                    boolean nuevoEstado = !g.isModoPatrulla();
                    g.setModoPatrulla(nuevoEstado);
                    player.sendStatusMessage(new TextComponentString(TextFormatting.GOLD + "Orden de Guardia: " + (nuevoEstado ? "Patrullar casas" : "Quedarse quieto")), true);
                }
            });
            return null;
        }
    }
}
