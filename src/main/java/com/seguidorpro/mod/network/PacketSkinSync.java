package com.seguidorpro.mod.network;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerSeguidor;
import com.seguidorpro.mod.entity.EntitySeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.*;

public class PacketSkinSync implements IMessage {
    public int entityId;
    public byte[] skinBytes;
    public PacketSkinSync() {}
    public PacketSkinSync(int id, byte[] b) { this.entityId = id; this.skinBytes = b != null ? b : new byte[0]; }
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        int len = buf.readInt();
        if (len > 0 && len  0 && this.skinBytes.length <= 65536) { buf.writeInt(this.skinBytes.length); buf.writeBytes(this.skinBytes); } else { buf.writeInt(0); }
    }
    public static class Handler implements IMessageHandler<PacketSkinSync, IMessage> {
        public IMessage onMessage(PacketSkinSync m, MessageContext ctx) {
            if (ctx.side == Side.SERVER) {
                EntityPlayerMP p = ctx.getServerHandler().player;
                p.getServerWorld().addScheduledTask(() -> {
                    Entity e = p.getServerWorld().getEntityByID(m.entityId);
                    if (e instanceof EntitySeguidor && ((EntitySeguidor)e).esDueno(p) && m.skinBytes.length > 0) {
                        ((EntitySeguidor)e).setSkinBytes(m.skinBytes);
                        SeguidorMod.network.sendToAllTracking(new PacketSkinSync(e.getEntityId(), m.skinBytes), e);
                    }
                });
            } else { clientSync(m); }
            return null;
        }
        @SideOnly(Side.CLIENT)
        private void clientSync(PacketSkinSync m) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                World w = Minecraft.getMinecraft().world;
                if (w != null) {
                    Entity e = w.getEntityByID(m.entityId);
                    if (e instanceof EntitySeguidor && m.skinBytes.length > 0) {
                        ((EntitySeguidor)e).setSkinBytes(m.skinBytes);
                        SkinManagerSeguidor.registrarSkinDesdeBytes((EntitySeguidor)e, m.skinBytes);
                    }
                }
            });
        }
    }
}