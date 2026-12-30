/*    */ package com.seguidorpro.mod.network;
/*    */ 
/*    */ import com.seguidorpro.mod.client.SkinManagerSeguidor;
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import java.util.UUID;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ public class PacketAbrirSkinAlInvocar implements IMessage {
/*    */   private UUID entityUUID;
/*    */   
/*    */   public PacketAbrirSkinAlInvocar() {}
/*    */   
/*    */   public PacketAbrirSkinAlInvocar(UUID entityUUID) {
/* 19 */     this.entityUUID = entityUUID;
/*    */   }
/*    */ 
/*    */   
/*    */   public void fromBytes(ByteBuf buf) {
/* 24 */     long most = buf.readLong();
/* 25 */     long least = buf.readLong();
/* 26 */     this.entityUUID = new UUID(most, least);
/*    */   }
/*    */ 
/*    */   
/*    */   public void toBytes(ByteBuf buf) {
/* 31 */     buf.writeLong(this.entityUUID.getMostSignificantBits());
/* 32 */     buf.writeLong(this.entityUUID.getLeastSignificantBits());
/*    */   }
/*    */   
/*    */   public static class Handler
/*    */     implements IMessageHandler<PacketAbrirSkinAlInvocar, IMessage> {
/*    */     @SideOnly(Side.CLIENT)
/*    */     public IMessage onMessage(final PacketAbrirSkinAlInvocar msg, MessageContext ctx) {
/* 39 */       Minecraft.func_71410_x().func_152344_a(new Runnable()
/*    */           {
/*    */             public void run() {
/* 42 */               SkinManagerSeguidor.abrirBuscadorSkin(msg.entityUUID);
/*    */             }
/*    */           });
/* 45 */       return null;
/*    */     }
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\network\PacketAbrirSkinAlInvocar.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */