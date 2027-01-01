package com.mpseguidorpro.mod; 
 
import io.netty.buffer.ByteBuf; 
import net.minecraft.entity.player.EntityPlayerMP; 
import net.minecraft.world.WorldServer; 
import net.minecraftforge.fml.common.network.simpleimpl.IMessage; 
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler; 
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext; 
import net.minecraftforge.fml.relauncher.Side; 
import java.util.UUID; 
 
public class PacketMPSkinSync implements IMessage { 
    public UUID duenoUUID; 
    public UUID seguidorUUID; 
    public byte[] skinBytes; 
    public boolean esPeticion; 
 
    public PacketMPSkinSync() {} 
 
    public PacketMPSkinSync(UUID duenoUUID, UUID seguidorUUID, byte[] bytes) { 
        this.duenoUUID = duenoUUID; 
        this.seguidorUUID = seguidorUUID; 
        this.skinBytes = (bytes != null) ? bytes : new byte[0]; 
        this.esPeticion = false; 
    } 
 
    public static PacketMPSkinSync pedirSkin(UUID duenoUUID, UUID seguidorUUID) { 
        PacketMPSkinSync p = new PacketMPSkinSync(); 
        p.duenoUUID = duenoUUID; 
        p.seguidorUUID = seguidorUUID; 
        p.skinBytes = new byte[0]; 
        p.esPeticion = true; 
        return p; 
    } 
 
    @Override 
    public void fromBytes(ByteBuf buf) { 
        this.duenoUUID = new UUID(buf.readLong(), buf.readLong()); 
        this.seguidorUUID = new UUID(buf.readLong(), buf.readLong()); 
        this.esPeticion = buf.readBoolean(); 
        int len = buf.readInt(); 
        if (len > 0) { 
            this.skinBytes = new byte[len]; 
            buf.readBytes(this.skinBytes); 
        } else { 
            this.skinBytes = new byte[0]; 
        } 
    } 
 
    @Override 
    public void toBytes(ByteBuf buf) { 
        UUID dId = (this.duenoUUID != null) ? this.duenoUUID : new UUID(0L, 0L); 
        UUID sId = (this.seguidorUUID != null) ? this.seguidorUUID : new UUID(0L, 0L); 
        buf.writeLong(dId.getMostSignificantBits()); 
        buf.writeLong(dId.getLeastSignificantBits()); 
        buf.writeLong(sId.getMostSignificantBits()); 
        buf.writeLong(sId.getLeastSignificantBits()); 
        buf.writeBoolean(this.esPeticion); 
        if (this.skinBytes != null && this.skinBytes.length > 0) { 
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
                WorldServer world = player.getServerWorld(); 
                world.addScheduledTask(() -> { 
                    if (message.seguidorUUID == null) return; 
                    UUID ownerId = (message.duenoUUID != null && message.duenoUUID.getMostSignificantBits() != 0L) ? message.duenoUUID : player.getUniqueID(); 
                    if (message.esPeticion) { 
                        byte[] guardada = MPSeguidorMod.leerSkinEnMundo(world, ownerId, message.seguidorUUID); 
                        if (guardada != null && guardada.length > 0) MPSeguidorMod.network.sendTo(new PacketMPSkinSync(ownerId, message.seguidorUUID, guardada), player); 
                    } else if (message.skinBytes.length > 0) { 
                        MPSeguidorMod.guardarSkinEnMundo(world, ownerId, message.seguidorUUID, message.skinBytes); 
                        MPSeguidorMod.network.sendToAll(new PacketMPSkinSync(ownerId, message.seguidorUUID, message.skinBytes)); 
                    } 
                }); 
            } else { 
                MPSeguidorClient.aplicarSkinRemota(message.seguidorUUID, message.skinBytes); 
            } 
            return null; 
        } 
    } 
} 
