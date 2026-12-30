/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.SeguidorMod;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import com.seguidorpro.mod.network.PacketAccionSeguidor;
/*    */ import net.minecraft.client.gui.GuiButton;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import net.minecraft.world.World;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ 
/*    */ public class GuiMenuPrincipal extends GuiScreen {
/*    */   public GuiMenuPrincipal(EntitySeguidor seguidor) {
/* 13 */     this.seguidor = seguidor;
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_73866_w_() {
/* 18 */     this.field_146292_n.clear();
/* 19 */     int cx = this.field_146294_l / 2 - 80;
/* 20 */     int cy = this.field_146295_m / 2 - 75;
/* 21 */     this.field_146292_n.add(new GuiButton(1, cx, cy, 160, 20, "1. Inventario"));
/* 22 */     this.field_146292_n.add(new GuiButton(2, cx, cy + 24, 160, 20, "2. Minar (100x100)"));
/* 23 */     this.field_146292_n.add(new GuiButton(3, cx, cy + 48, 160, 20, "3. Este es tu hogar"));
/* 24 */     this.field_146292_n.add(new GuiButton(4, cx, cy + 72, 160, 20, "4. Talar"));
/* 25 */     this.field_146292_n.add(new GuiButton(5, cx, cy + 96, 160, 20, "5. Editar (Nombre / Skin)"));
/* 26 */     this.field_146292_n.add(new GuiButton(10, cx, cy + 124, 160, 20, "Postura: Seguir / Quieto / Patrullar"));
/*    */   }
/*    */   private final EntitySeguidor seguidor;
/*    */   
/*    */   protected void func_146284_a(GuiButton button) {
/* 31 */     if (button.field_146127_k == 1) {
/* 32 */       SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 60)); return;
/*    */     } 
/* 34 */     if (button.field_146127_k == 2)
/* 35 */     { SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 80)); }
/* 36 */     else if (button.field_146127_k == 3)
/* 37 */     { SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 70)); }
/* 38 */     else if (button.field_146127_k == 4)
/* 39 */     { SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 81)); }
/* 40 */     else { if (button.field_146127_k == 5) {
/* 41 */         this.field_146297_k.field_71439_g.openGui(SeguidorMod.instance, 2, (World)this.field_146297_k.field_71441_e, this.seguidor.func_145782_y(), 0, 0); return;
/*    */       } 
/* 43 */       if (button.field_146127_k == 10) {
/* 44 */         int siguiente = (this.seguidor.getModo() + 1) % 3;
/* 45 */         SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), siguiente));
/*    */       }  }
/* 47 */      this.field_146297_k.func_147108_a(null);
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
/* 52 */     func_146276_q_();
/* 53 */     String info = this.seguidor.func_95999_t() + " | Nivel XP: " + this.seguidor.getNivelXP();
/* 54 */     func_73732_a(this.field_146289_q, info, this.field_146294_l / 2, this.field_146295_m / 2 - 95, 5635925);
/* 55 */     super.func_73863_a(mouseX, mouseY, partialTicks);
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_73868_f() {
/* 60 */     return false;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\GuiMenuPrincipal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */