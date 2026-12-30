/*    */ package com.seguidorpro.mod.network;
/*    */ 
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.entity.player.EntityPlayerMP;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
/*    */ 
/*    */ public class PacketEditarSeguidor
/*    */   implements IMessage {
/*    */   private int entityId;
/*    */   
/*    */   public PacketEditarSeguidor(int entityId, String nuevoNombre) {
/* 18 */     this.entityId = entityId;
/* 19 */     this.nuevoNombre = nuevoNombre;
/*    */   }
/*    */   private String nuevoNombre;
/*    */   public PacketEditarSeguidor() {}
/*    */   public void fromBytes(ByteBuf buf) {
/* 24 */     this.entityId = buf.readInt();
/* 25 */     this.nuevoNombre = ByteBufUtils.readUTF8String(buf);
/*    */   }
/*    */ 
/*    */   
/*    */   public void toBytes(ByteBuf buf) {
/* 30 */     buf.writeInt(this.entityId);
/* 31 */     ByteBufUtils.writeUTF8String(buf, this.nuevoNombre);
/*    */   }
/*    */   
/*    */   public static class Handler
/*    */     implements IMessageHandler<PacketEditarSeguidor, IMessage> {
/*    */     public IMessage onMessage(PacketEditarSeguidor msg, MessageContext ctx) {
/* 37 */       EntityPlayerMP player = (ctx.getServerHandler()).field_147369_b;
/* 38 */       player.func_71121_q().func_152344_a(() -> {
/*    */             Entity e = player.field_70170_p.func_73045_a(msg.entityId);
/*    */             if (e instanceof EntitySeguidor) {
/*    */               EntitySeguidor seg = (EntitySeguidor)e;
/*    */               if (seg.esDueno((EntityPlayer)player)) {
/*    */                 seg.func_96094_a(msg.nuevoNombre);
/*    */                 seg.func_174805_g(true);
/*    */               } 
/*    */             } 
/*    */           });
/* 48 */       return null;
/*    */     }
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\network\PacketEditarSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */