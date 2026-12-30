/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.SeguidorMod;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import com.seguidorpro.mod.network.PacketAccionSeguidor;
/*    */ import net.minecraft.client.gui.GuiButton;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ 
/*    */ public class GuiContratar
/*    */   extends GuiScreen {
/*    */   public GuiContratar(EntitySeguidor seguidor) {
/* 13 */     this.seguidor = seguidor;
/*    */   }
/*    */   private final EntitySeguidor seguidor;
/*    */   
/*    */   public void func_73866_w_() {
/* 18 */     this.field_146292_n.clear();
/* 19 */     int cx = this.field_146294_l / 2 - 75;
/* 20 */     int cy = this.field_146295_m / 2 - 25;
/* 21 */     this.field_146292_n.add(new GuiButton(1, cx, cy, 150, 20, "Contratar"));
/* 22 */     this.field_146292_n.add(new GuiButton(2, cx, cy + 28, 150, 20, "No"));
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_146284_a(GuiButton button) {
/* 27 */     if (button.field_146127_k == 1) {
/* 28 */       SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 99));
/*    */     }
/* 30 */     this.field_146297_k.func_147108_a(null);
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
/* 35 */     func_146276_q_();
/* 36 */     func_73732_a(this.field_146289_q, "Deseas contratar a este seguidor?", this.field_146294_l / 2, this.field_146295_m / 2 - 45, 16777215);
/* 37 */     super.func_73863_a(mouseX, mouseY, partialTicks);
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_73868_f() {
/* 42 */     return false;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\GuiContratar.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */