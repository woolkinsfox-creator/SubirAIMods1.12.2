/*    */ package com.seguidorpro.mod.compat;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import java.util.List;
/*    */ import java.util.UUID;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.IEntityOwnable;
/*    */ import net.minecraft.entity.passive.AbstractHorse;
/*    */ import net.minecraft.entity.passive.EntityTameable;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.init.Items;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.math.AxisAlignedBB;
/*    */ import net.minecraft.util.text.ITextComponent;
/*    */ import net.minecraft.util.text.TextComponentString;
/*    */ 
/*    */ public class MascotaScanner {
/* 18 */   private static long ultimoAviso = 0L;
/*    */   
/*    */   public static boolean esMascotaDelDueno(Entity e, UUID duenoId) {
/* 21 */     if (duenoId == null || e == null || e instanceof EntitySeguidor) return false; 
/* 22 */     if (e instanceof EntityTameable) {
/* 23 */       EntityTameable tame = (EntityTameable)e;
/* 24 */       return (tame.func_70909_n() && duenoId.equals(tame.func_184753_b()));
/*    */     } 
/* 26 */     if (e instanceof IEntityOwnable) {
/* 27 */       UUID owner = ((IEntityOwnable)e).func_184753_b();
/* 28 */       return duenoId.equals(owner);
/*    */     } 
/* 30 */     if (e instanceof AbstractHorse) {
/* 31 */       AbstractHorse horse = (AbstractHorse)e;
/* 32 */       return (horse.func_110248_bS() && duenoId.equals(horse.func_184780_dh()));
/*    */     } 
/* 34 */     return false;
/*    */   }
/*    */   
/*    */   public static boolean esItemCuracionPara(EntityLivingBase mascota, ItemStack stack) {
/* 38 */     if (stack.func_190926_b()) return false; 
/* 39 */     if (mascota instanceof EntityAnimal && (
/* 40 */       (EntityAnimal)mascota).func_70877_b(stack)) return true;
/*    */     
/* 42 */     if (mascota instanceof net.minecraft.entity.passive.EntityWolf) {
/* 43 */       return (stack.func_77973_b() instanceof ItemFood && ((ItemFood)stack.func_77973_b()).func_77845_h());
/*    */     }
/* 45 */     if (mascota instanceof net.minecraft.entity.passive.EntityOcelot) {
/* 46 */       return (stack.func_77973_b() == Items.field_151115_aP);
/*    */     }
/* 48 */     if (mascota instanceof AbstractHorse) {
/* 49 */       return (stack.func_77973_b() == Items.field_151015_O || stack.func_77973_b() == Items.field_151034_e || stack.func_77973_b() == Items.field_151153_ao || stack.func_77973_b() == Items.field_151102_aT);
/*    */     }
/* 51 */     return (stack.func_77973_b() instanceof ItemFood || stack.func_77973_b() == Items.field_151153_ao || stack.func_77973_b() == Items.field_151068_bn);
/*    */   }
/*    */   
/*    */   public static void revisarMascotas(EntitySeguidor seguidor) {
/* 55 */     UUID duenoId = seguidor.getDuenoUUID();
/* 56 */     if (duenoId == null)
/*    */       return; 
/* 58 */     AxisAlignedBB rango = seguidor.func_174813_aQ().func_186662_g(24.0D);
/* 59 */     List<EntityLivingBase> entidades = seguidor.field_70170_p.func_72872_a(EntityLivingBase.class, rango);
/*    */     
/* 61 */     for (EntityLivingBase ent : entidades) {
/* 62 */       if (!ent.func_70089_S() || !esMascotaDelDueno((Entity)ent, duenoId)) {
/*    */         continue;
/*    */       }
/* 65 */       EntityLivingBase atacante = ent.func_70643_av();
/* 66 */       if (atacante != null && atacante.func_70089_S() && !(atacante instanceof EntityPlayer) && !(atacante instanceof EntitySeguidor)) {
/* 67 */         seguidor.func_70624_b(atacante);
/*    */       }
/*    */ 
/*    */       
/* 71 */       if (ent.func_110143_aJ() < ent.func_110138_aP()) {
/* 72 */         int slotCuracion = -1;
/* 73 */         for (int i = 0; i < seguidor.mochila.func_70302_i_(); i++) {
/* 74 */           ItemStack st = seguidor.mochila.func_70301_a(i);
/* 75 */           if (esItemCuracionPara(ent, st)) {
/* 76 */             slotCuracion = i;
/*    */             
/*    */             break;
/*    */           } 
/*    */         } 
/* 81 */         if (slotCuracion != -1) {
/* 82 */           if (seguidor.func_70068_e((Entity)ent) > 6.0D) {
/* 83 */             seguidor.func_70661_as().func_75497_a((Entity)ent, 1.25D); continue;
/*    */           } 
/* 85 */           ItemStack comida = seguidor.mochila.func_70301_a(slotCuracion);
/* 86 */           comida.func_190918_g(1);
/* 87 */           ent.func_70691_i(4.0F);
/* 88 */           EntityPlayer dueno = seguidor.getDueno();
/* 89 */           if (dueno != null) {
/* 90 */             dueno.func_145747_a((ITextComponent)new TextComponentString(seguidor.func_95999_t() + " curo a tu mascota " + ent.func_70005_c_() + "."));
/*    */           }
/*    */           continue;
/*    */         } 
/* 94 */         long ahora = System.currentTimeMillis();
/* 95 */         if (ahora - ultimoAviso > 15000L) {
/* 96 */           ultimoAviso = ahora;
/* 97 */           EntityPlayer dueno = seguidor.getDueno();
/* 98 */           if (dueno != null)
/* 99 */             dueno.func_145747_a((ITextComponent)new TextComponentString(seguidor.func_95999_t() + ": Tu mascota " + ent.func_70005_c_() + " esta herida y no tengo comida/medicina para curarla.")); 
/*    */         } 
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\MascotaScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */