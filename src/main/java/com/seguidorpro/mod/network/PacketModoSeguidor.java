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
    public int entityId;
    public int accion;
    public String texto;

    public PacketModoSeguidor() {}

    public PacketModoSeguidor(int entityId, int accion) {
        this(entityId, accion, "");
    }

    public PacketModoSeguidor(int entityId, int accion, String texto) {
        this.entityId = entityId;
        this.accion = accion;
        this.texto = texto != null ? texto : "";
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.accion = buf.readInt();
        this.texto = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.accion);
        ByteBufUtils.writeUTF8String(buf, this.texto);
    }

    public static class Handler implements IMessageHandler<PacketModoSeguidor, IMessage> {
        @Override
        public IMessage onMessage(final PacketModoSeguidor message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    Entity ent = player.world.getEntityByID(message.entityId);
                    if (!(ent instanceof EntitySeguidor)) return;
                    EntitySeguidor seg = (EntitySeguidor) ent;

                    if (message.accion == 100) {
                        if (!seg.isContratado()) {
                            seg.setContratado(true, player);
                            player.sendMessage(new TextComponentString(LangHelper.msg("es", "hired", seg.getCustomNameTag())));
                        }
                        return;
                    }

                    if (!seg.esDueno(player)) {
                        player.sendMessage(new TextComponentString(LangHelper.msg("es", "not_yours")));
                        return;
                    }

                    switch (message.accion) {
                        case 0:
                        case 1:
                        case 2:
                            seg.setModo(message.accion);
                            break;
                        case 3:
                            seg.asignarHogar(player);
                            break;
                        case 4:
                            seg.iniciarMineria(player);
                            break;
                        case 5:
                            seg.iniciarTala(player);
                            break;
                        case 10:
                            if (!message.texto.trim().isEmpty()) {
                                seg.setCustomNameTag(message.texto.trim());
                                seg.setAlwaysRenderNameTag(true);
                            }
                            break;
                        case 11:
                            seg.setSlim("1".equals(message.texto));
                            break;
                    }
                }
            });
            return null;
        }
    }
}
