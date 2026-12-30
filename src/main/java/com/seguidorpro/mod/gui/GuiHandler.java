/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.world.World;
/*    */ import net.minecraftforge.fml.common.network.IGuiHandler;
/*    */ 
/*    */ public class GuiHandler
/*    */   implements IGuiHandler {
/*    */   public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
/* 12 */     Entity e = world.func_73045_a(x);
/* 13 */     if (e instanceof EntitySeguidor && ID == 3 && ((EntitySeguidor)e).esDueno(player)) {
/* 14 */       return new ContainerSeguidor(player.field_71071_by, (EntitySeguidor)e);
/*    */     }
/* 16 */     return null;
/*    */   }
/*    */ 
/*    */   
/*    */   public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
/* 21 */     Entity e = world.func_73045_a(x);
/* 22 */     if (e instanceof EntitySeguidor) {
/* 23 */       EntitySeguidor seg = (EntitySeguidor)e;
/* 24 */       if (ID == 0 && !seg.isContratado()) {
/* 25 */         return new GuiContratar(seg);
/*    */       }
/* 27 */       if (ID == 1 && seg.esDueno(player)) {
/* 28 */         return new GuiMenuPrincipal(seg);
/*    */       }
/* 30 */       if (ID == 2 && seg.esDueno(player)) {
/* 31 */         return new GuiEditarSeguidor(seg);
/*    */       }
/* 33 */       if (ID == 3 && seg.esDueno(player)) {
/* 34 */         return new GuiInventarioSeguidor(player.field_71071_by, seg);
/*    */       }
/*    */     } 
/* 37 */     return null;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\GuiHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */