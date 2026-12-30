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
    private long mostSig;
    private long leastSig;

    public PacketAbrirSkinAlInvocar() {}

    public PacketAbrirSkinAlInvocar(UUID entityUUID) {
        this.mostSig = entityUUID.getMostSignificantBits();
        this.leastSig = entityUUID.getLeastSignificantBits();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.mostSig = buf.readLong();
        this.leastSig = buf.readLong();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.mostSig);
        buf.writeLong(this.leastSig);
    }

    public static class Handler implements IMessageHandler<PacketAbrirSkinAlInvocar, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketAbrirSkinAlInvocar msg, MessageContext ctx) {
            final UUID id = new UUID(msg.mostSig, msg.leastSig);
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    SkinManagerSeguidor.abrirBuscadorSkin(id);
                }
            });
            return null;
        }
    }
}
