/*    */ package com.seguidorpro.mod.network;
/*    */ 
/*    */ import com.seguidorpro.mod.SeguidorMod;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.entity.player.EntityPlayerMP;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
/*    */ 
/*    */ public class PacketAccionSeguidor
/*    */   implements IMessage {
/*    */   private int entityId;
/*    */   
/*    */   public PacketAccionSeguidor(int entityId, int accion) {
/* 18 */     this.entityId = entityId;
/* 19 */     this.accion = accion;
/*    */   }
/*    */   private int accion;
/*    */   public PacketAccionSeguidor() {}
/*    */   public void fromBytes(ByteBuf buf) {
/* 24 */     this.entityId = buf.readInt();
/* 25 */     this.accion = buf.readInt();
/*    */   }
/*    */ 
/*    */   
/*    */   public void toBytes(ByteBuf buf) {
/* 30 */     buf.writeInt(this.entityId);
/* 31 */     buf.writeInt(this.accion);
/*    */   }
/*    */   
/*    */   public static class Handler
/*    */     implements IMessageHandler<PacketAccionSeguidor, IMessage> {
/*    */     public IMessage onMessage(PacketAccionSeguidor msg, MessageContext ctx) {
/* 37 */       EntityPlayerMP player = (ctx.getServerHandler()).field_147369_b;
/* 38 */       player.func_71121_q().func_152344_a(() -> {
/*    */             Entity e = player.field_70170_p.func_73045_a(msg.entityId);
/*    */             if (e instanceof EntitySeguidor) {
/*    */               EntitySeguidor seg = (EntitySeguidor)e;
/*    */               if (msg.accion == 99 && !seg.isContratado()) {
/*    */                 seg.setContratado(true, (EntityPlayer)player);
/*    */               } else if (seg.esDueno((EntityPlayer)player)) {
/*    */                 if (msg.accion == 50) {
/*    */                   seg.setSlim(!seg.isSlim());
/*    */                 } else if (msg.accion == 60) {
/*    */                   player.openGui(SeguidorMod.instance, 3, player.field_70170_p, seg.func_145782_y(), 0, 0);
/*    */                 } else if (msg.accion == 70) {
/*    */                   seg.asignarHogar((EntityPlayer)player);
/*    */                 } else if (msg.accion == 80) {
/*    */                   seg.iniciarMineria((EntityPlayer)player);
/*    */                 } else if (msg.accion == 81) {
/*    */                   seg.iniciarTala((EntityPlayer)player);
/*    */                 } else {
/*    */                   seg.setModo(msg.accion);
/*    */                 } 
/*    */               } 
/*    */             } 
/*    */           });
/* 61 */       return null;
/*    */     }
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\network\PacketAccionSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */