package com.mpseguidorpro.mod;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

import java.util.UUID;

public class PacketMPSkinSync implements IMessage {

    public UUID seguidorUUID;
    public byte[] skinBytes;
    public boolean esPeticion;

    public PacketMPSkinSync() {}

    public PacketMPSkinSync(UUID uuid, byte[] bytes) {
        this.seguidorUUID = uuid;
        this.skinBytes = (bytes != null) ? bytes : new byte[0];
        this.esPeticion = false;
    }

    public static PacketMPSkinSync pedirSkin(UUID uuid) {
        PacketMPSkinSync p = new PacketMPSkinSync();
        p.seguidorUUID = uuid;
        p.skinBytes = new byte[0];
        p.esPeticion = true;
        return p;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.seguidorUUID = new UUID(buf.readLong(), buf.readLong());
        this.esPeticion = buf.readBoolean();
        int len = buf.readInt();
        if (len > 0 && len <= 65536) {
            this.skinBytes = new byte[len];
            buf.readBytes(this.skinBytes);
        } else {
            this.skinBytes = new byte[0];
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.seguidorUUID.getMostSignificantBits());
        buf.writeLong(this.seguidorUUID.getLeastSignificantBits());
        buf.writeBoolean(this.esPeticion);
        if (this.skinBytes != null && this.skinBytes.length > 0 && this.skinBytes.length <= 65536) {
            buf.writeInt(this.skinBytes.length);
            buf.writeBytes(this.skinBytes);
        } else {
            buf.writeInt(0);
        }
    }

    public static class Handler implements IMessageHandler<PacketMPSkinSync, IMessage> {
        @Override
        public IMessage onMessage(PacketMPSkinSync message, MessageContext ctx) {
            if (ctx.side == Side.SERVER) {
                EntityPlayerMP player = ctx.getServerHandler().player;
                player.getServerWorld().addScheduledTask(() -> {
                    if (message.seguidorUUID == null) return;
                    MPSeguidorMod.SkinWorldStorage storage = MPSeguidorMod.SkinWorldStorage.get(player.getServerWorld());
                    if (message.esPeticion) {
                        byte[] guardada = storage.obtenerSkin(message.seguidorUUID);
                        if (guardada != null && guardada.length > 0) {
                            MPSeguidorMod.network.sendTo(new PacketMPSkinSync(message.seguidorUUID, guardada), player);
                        }
                    } else if (message.skinBytes.length > 0) {
                        storage.guardarSkin(message.seguidorUUID, message.skinBytes);
                        MPSeguidorMod.network.sendToAll(new PacketMPSkinSync(message.seguidorUUID, message.skinBytes));
                    }
                });
            } else {
                MPSeguidorClient.aplicarSkinRemota(message.seguidorUUID, message.skinBytes);
            }
            return null;
        }
    }
}
