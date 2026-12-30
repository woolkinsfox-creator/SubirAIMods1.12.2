package com.seguidorpro.mod.network;

import com.seguidorpro.mod.world.AlmacenAldeaData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketNombrarCivilizacion implements IMessage {
    private BlockPos p;
    private String n;
    public PacketNombrarCivilizacion() {}
    public PacketNombrarCivilizacion(BlockPos p, String n) { this.p = p; this.n = n; }
    @Override public void fromBytes(ByteBuf b) { p = BlockPos.fromLong(b.readLong()); n = ByteBufUtils.readUTF8String(b); }
    @Override public void toBytes(ByteBuf b) { b.writeLong(p.toLong()); ByteBufUtils.writeUTF8String(b, n); }
    public static class Handler implements IMessageHandler<PacketNombrarCivilizacion, IMessage> {
        @Override public IMessage onMessage(PacketNombrarCivilizacion m, MessageContext c) {
            EntityPlayerMP pl = c.getServerHandler().player;
            pl.getServerWorld().addScheduledTask(() -> { AlmacenAldeaData.get(pl.world).setCivilizacion(m.p, m.n); pl.sendMessage(new TextComponentString(TextFormatting.GOLD + "Civilizacion fundada: " + TextFormatting.AQUA + m.n)); });
            return null;
        }
    }
}
