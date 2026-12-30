/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.SeguidorMod;
/*    */ import com.seguidorpro.mod.client.SkinManagerSeguidor;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import com.seguidorpro.mod.network.PacketAccionSeguidor;
/*    */ import com.seguidorpro.mod.network.PacketEditarSeguidor;
/*    */ import java.io.IOException;
/*    */ import net.minecraft.client.gui.GuiButton;
/*    */ import net.minecraft.client.gui.GuiScreen;
/*    */ import net.minecraft.client.gui.GuiTextField;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ 
/*    */ public class GuiEditarSeguidor extends GuiScreen {
/*    */   private final EntitySeguidor seguidor;
/*    */   
/*    */   public GuiEditarSeguidor(EntitySeguidor seguidor) {
/* 18 */     this.seguidor = seguidor;
/*    */   }
/*    */   private GuiTextField campoNombre;
/*    */   
/*    */   public void func_73866_w_() {
/* 23 */     this.field_146292_n.clear();
/* 24 */     int cx = this.field_146294_l / 2 - 80;
/* 25 */     int cy = this.field_146295_m / 2 - 50;
/* 26 */     this.campoNombre = new GuiTextField(0, this.field_146289_q, cx, cy, 160, 20);
/* 27 */     this.campoNombre.func_146203_f(32);
/* 28 */     this.campoNombre.func_146180_a(this.seguidor.func_95999_t());
/* 29 */     this.field_146292_n.add(new GuiButton(1, cx, cy + 28, 160, 20, "Guardar Nombre"));
/* 30 */     this.field_146292_n.add(new GuiButton(2, cx, cy + 54, 160, 20, "Cambiar Skin (Buscador Java)"));
/* 31 */     String cuerpo = this.seguidor.isSlim() ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
/* 32 */     this.field_146292_n.add(new GuiButton(3, cx, cy + 80, 160, 20, cuerpo));
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_146284_a(GuiButton button) {
/* 37 */     if (button.field_146127_k == 1) {
/* 38 */       String nuevo = this.campoNombre.func_146179_b().trim();
/* 39 */       if (!nuevo.isEmpty()) {
/* 40 */         SeguidorMod.network.sendToServer((IMessage)new PacketEditarSeguidor(this.seguidor.func_145782_y(), nuevo));
/*    */       }
/* 42 */       this.field_146297_k.func_147108_a(null);
/* 43 */     } else if (button.field_146127_k == 2) {
/* 44 */       SkinManagerSeguidor.abrirBuscadorSkin(this.seguidor.func_110124_au());
/* 45 */       this.field_146297_k.func_147108_a(null);
/* 46 */     } else if (button.field_146127_k == 3) {
/* 47 */       SeguidorMod.network.sendToServer((IMessage)new PacketAccionSeguidor(this.seguidor.func_145782_y(), 50));
/* 48 */       button.field_146126_j = !this.seguidor.isSlim() ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
/*    */     } 
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_73869_a(char typedChar, int keyCode) throws IOException {
/* 54 */     super.func_73869_a(typedChar, keyCode);
/* 55 */     this.campoNombre.func_146201_a(typedChar, keyCode);
/*    */   }
/*    */ 
/*    */   
/*    */   protected void func_73864_a(int mouseX, int mouseY, int mouseButton) throws IOException {
/* 60 */     super.func_73864_a(mouseX, mouseY, mouseButton);
/* 61 */     this.campoNombre.func_146192_a(mouseX, mouseY, mouseButton);
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
/* 66 */     func_146276_q_();
/* 67 */     func_73732_a(this.field_146289_q, "Editar Seguidor", this.field_146294_l / 2, this.field_146295_m / 2 - 70, 16777215);
/* 68 */     this.campoNombre.func_146194_f();
/* 69 */     super.func_73863_a(mouseX, mouseY, partialTicks);
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_73868_f() {
/* 74 */     return false;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\GuiEditarSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */