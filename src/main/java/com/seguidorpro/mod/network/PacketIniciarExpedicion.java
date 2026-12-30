package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketIniciarExpedicion implements IMessage {
    private int id, t;
    public PacketIniciarExpedicion() {}
    public PacketIniciarExpedicion(int id, int t) { this.id = id; this.t = t; }
    @Override public void fromBytes(ByteBuf b) { id = b.readInt(); t = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(id); b.writeInt(t); }
    public static class Handler implements IMessageHandler<PacketIniciarExpedicion, IMessage> {
        @Override public IMessage onMessage(PacketIniciarExpedicion m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                Entity e = p.world.getEntityByID(m.id);
                if (e instanceof EntityColono) {
                    EntityColono col = (EntityColono) e;
                    if (!col.tieneCamaValida()) {
                        p.sendMessage(new TextComponentString(TextFormatting.RED + "Necesita cama asignada."));
                        return;
                    }
                    ItemStack mano = col.getHeldItemMainhand();
                    if (col.getProfesion() == EntityColono.Profesion.MINERO && !(mano.getItem() instanceof ItemPickaxe)) {
                        p.sendMessage(new TextComponentString(TextFormatting.RED + "El Minero necesita un Pico en la mano ^(daselo o espera al Artesano^)."));
                        return;
                    }
                    if (col.getProfesion() == EntityColono.Profesion.TALAR && !(mano.getItem() instanceof ItemAxe)) {
                        p.sendMessage(new TextComponentString(TextFormatting.RED + "El Lenador necesita un Hacha en la mano ^(dasela o espera al Artesano^)."));
                        return;
                    }
                    col.iniciarExpedicion(m.t);
                    p.sendMessage(new TextComponentString(TextFormatting.AQUA + col.getNombreColono() + " salio a trabajar. Regresa en 1 minuto!"));
                }
            });
            return null;
        }
    }
}
