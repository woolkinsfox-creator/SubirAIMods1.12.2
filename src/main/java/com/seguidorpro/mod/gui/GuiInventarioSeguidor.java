/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.compat.BaublesScanner;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import net.minecraft.client.gui.inventory.GuiContainer;
/*    */ import net.minecraft.client.gui.inventory.GuiInventory;
/*    */ import net.minecraft.client.renderer.GlStateManager;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.player.InventoryPlayer;
/*    */ import net.minecraft.inventory.Slot;
/*    */ 
/*    */ public class GuiInventarioSeguidor
/*    */   extends GuiContainer {
/*    */   public GuiInventarioSeguidor(InventoryPlayer playerInv, EntitySeguidor seguidor) {
/* 15 */     super(new ContainerSeguidor(playerInv, seguidor));
/* 16 */     this.seguidor = seguidor;
/* 17 */     this.field_146999_f = 176;
/* 18 */     this.field_147000_g = 256;
/*    */   }
/*    */   private final EntitySeguidor seguidor;
/*    */   
/*    */   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
/* 23 */     func_146276_q_();
/* 24 */     super.func_73863_a(mouseX, mouseY, partialTicks);
/* 25 */     func_191948_b(mouseX, mouseY);
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
/* 30 */     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
/* 31 */     int i = (this.field_146294_l - this.field_146999_f) / 2;
/* 32 */     int j = (this.field_146295_m - this.field_147000_g) / 2;
/*    */ 
/*    */     
/* 35 */     func_73734_a(i, j, i + this.field_146999_f, j + this.field_147000_g, -3750202);
/* 36 */     func_73734_a(i + 26, j + 8, i + 75, j + 78, -16777216);
/*    */     
/* 38 */     for (Slot s : this.field_147002_h.field_75151_b) {
/* 39 */       func_73734_a(i + s.field_75223_e - 1, j + s.field_75221_f - 1, i + s.field_75223_e + 17, j + s.field_75221_f + 17, -13158601);
/* 40 */       func_73734_a(i + s.field_75223_e, j + s.field_75221_f, i + s.field_75223_e + 16, j + s.field_75221_f + 16, -7631989);
/*    */     } 
/*    */     
/* 43 */     GuiInventory.func_147046_a(i + 51, j + 72, 30, (i + 51) - mouseX, (j + 25) - mouseY, (EntityLivingBase)this.seguidor);
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_146979_b(int mouseX, int mouseY) {
/* 48 */     String titulo = this.seguidor.func_95999_t() + (BaublesScanner.isBaublesLoaded() ? " [+Baubles]" : "");
/* 49 */     this.field_146289_q.func_78276_b(titulo, 78, 72, 4210752);
/* 50 */     this.field_146289_q.func_78276_b("Tu Inventario", 8, 163, 4210752);
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\GuiInventarioSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */