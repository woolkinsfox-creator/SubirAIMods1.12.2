package com.seguidorpro.mod.network;

import com.seguidorpro.mod.client.SkinManagerSeguidor;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.UUID;

public class PacketAbrirSkinAlInvocar implements IMessage {
    private UUID entityUUID;

    public PacketAbrirSkinAlInvocar() {}

    public PacketAbrirSkinAlInvocar(UUID entityUUID) {
        this.entityUUID = entityUUID;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        long most = buf.readLong();
        long least = buf.readLong();
        this.entityUUID = new UUID(most, least);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.entityUUID.getMostSignificantBits());
        buf.writeLong(this.entityUUID.getLeastSignificantBits());
    }

    public static class Handler implements IMessageHandler<PacketAbrirSkinAlInvocar, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(final PacketAbrirSkinAlInvocar msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    SkinManagerSeguidor.abrirBuscadorSkin(msg.entityUUID);
                }
            });
            return null;
        }
    }
}
