package com.baculopets.mod.network;

import com.baculopets.mod.entity.EntityGhastMascota;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketDispararGhast implements IMessage {

    public PacketDispararGhast() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketDispararGhast, IMessage> {
        @Override
        public IMessage onMessage(PacketDispararGhast message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.getRidingEntity() instanceof EntityGhastMascota) {
                    EntityGhastMascota ghast = (EntityGhastMascota) player.getRidingEntity();
                    if (ghast.getControllingPassenger() == player) {
                        ghast.dispararHaciaMirilla(player);
                    }
                }
            });
            return null;
        }
    }
}
