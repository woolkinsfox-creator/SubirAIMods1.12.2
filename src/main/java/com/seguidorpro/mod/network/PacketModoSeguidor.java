package com.seguidorpro.mod.network;

import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketModoSeguidor implements IMessage {
    private int entityId;
    private int accion;
    private String textoExtra = "";

    public PacketModoSeguidor() {}

    public PacketModoSeguidor(int entityId, int accion) {
        this.entityId = entityId;
        this.accion = accion;
        this.textoExtra = "";
    }

    public PacketModoSeguidor(int entityId, int accion, String textoExtra) {
        this.entityId = entityId;
        this.accion = accion;
        this.textoExtra = textoExtra != null ? textoExtra : "";
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.accion = buf.readInt();
        if (buf.isReadable()) {
            this.textoExtra = ByteBufUtils.readUTF8String(buf);
        } else {
            this.textoExtra = "";
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.accion);
        ByteBufUtils.writeUTF8String(buf, this.textoExtra != null ? this.textoExtra : "");
    }

    public static class Handler implements IMessageHandler<PacketModoSeguidor, IMessage> {
        @Override
        public IMessage onMessage(final PacketModoSeguidor msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    Entity e = player.world.getEntityByID(msg.entityId);
                    if (e instanceof EntitySeguidor) {
                        EntitySeguidor seg = (EntitySeguidor) e;
                        if (msg.accion == 99 && !seg.isContratado()) {
                            seg.setContratado(true, player);
                        } else if (seg.esDueno(player)) {
                            if (msg.accion == 50) {
                                seg.setSlim(!seg.isSlim());
                            } else if (msg.accion == 60 && msg.textoExtra != null && !msg.textoExtra.trim().isEmpty()) {
                                seg.setCustomNameTag(msg.textoExtra.trim());
                                seg.setAlwaysRenderNameTag(true);
                            } else if (msg.accion == 3) {
                                seg.asignarHogar(player);
                            } else if (msg.accion == 4) {
                                seg.iniciarMineria(player);
                            } else if (msg.accion == 5) {
                                seg.iniciarTala(player);
                            } else {
                                seg.setModo(msg.accion);
                            }
                        } else {
                            player.sendMessage(new TextComponentString(LangHelper.msg(player.language, "not_yours")));
                        }
                    }
                }
            });
            return null;
        }
    }
}
