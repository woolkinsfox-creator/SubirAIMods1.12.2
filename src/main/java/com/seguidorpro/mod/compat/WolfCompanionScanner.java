/*     */ package com.seguidorpro.mod.compat;
/*     */ 
/*     */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*     */ import java.util.List;
/*     */ import java.util.UUID;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.passive.EntityWolf;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.EnumParticleTypes;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.world.WorldServer;
/*     */ 
/*     */ public class WolfCompanionScanner {
/*     */   public static void gestionarLobos(EntitySeguidor seg, EntityPlayer dueno, boolean modoQuieto) {
/*  19 */     if (seg.field_70170_p.field_72995_K || dueno == null)
/*     */       return; 
/*  21 */     AxisAlignedBB area = seg.func_174813_aQ().func_72314_b(14.0D, 6.0D, 14.0D);
/*  22 */     List<EntityWolf> lobos = seg.field_70170_p.func_72872_a(EntityWolf.class, area);
/*     */     
/*  24 */     for (EntityWolf lobo : lobos) {
/*  25 */       if (!lobo.func_70089_S())
/*     */         continue; 
/*  27 */       if (!lobo.func_70909_n() && !lobo.func_70919_bu() && !modoQuieto) {
/*  28 */         if (tieneHueso(seg)) {
/*  29 */           if (seg.func_70068_e((Entity)lobo) > 6.0D) {
/*  30 */             seg.func_70661_as().func_75497_a((Entity)lobo, 1.2D); break;
/*  31 */           }  if (consumirHueso(seg)) {
/*  32 */             seg.func_184609_a(EnumHand.MAIN_HAND);
/*  33 */             if (seg.field_70170_p.field_73012_v.nextInt(3) == 0) {
/*  34 */               lobo.func_193101_c(dueno);
/*  35 */               lobo.func_70661_as().func_75499_g();
/*  36 */               lobo.func_70624_b(null);
/*  37 */               lobo.func_70904_g(false);
/*  38 */               lobo.func_70606_j(20.0F);
/*  39 */               lobo.getEntityData().func_186854_a("SeguidorLoboOwner", seg.func_110124_au());
/*  40 */               mostrarParticulas(seg, lobo, EnumParticleTypes.HEART); break;
/*     */             } 
/*  42 */             mostrarParticulas(seg, lobo, EnumParticleTypes.SMOKE_NORMAL);
/*     */           }  break;
/*     */         } 
/*     */         continue;
/*     */       } 
/*  47 */       if (lobo.func_70909_n() && esLoboDelSeguidor(seg, lobo, dueno)) {
/*  48 */         if (modoQuieto) {
/*  49 */           if (!lobo.func_70906_o()) {
/*  50 */             lobo.func_70904_g(true);
/*  51 */             lobo.func_70661_as().func_75499_g();
/*  52 */             lobo.func_70624_b(null);
/*     */           }  continue;
/*     */         } 
/*  55 */         if (lobo.func_70906_o()) {
/*  56 */           lobo.func_70904_g(false);
/*     */         }
/*  58 */         EntityLivingBase objetivoSeg = seg.func_70638_az();
/*  59 */         EntityLivingBase atacanteSeg = seg.func_70643_av();
/*  60 */         if (objetivoSeg != null && objetivoSeg.func_70089_S() && !(objetivoSeg instanceof EntityPlayer)) {
/*  61 */           lobo.func_70624_b(objetivoSeg); continue;
/*  62 */         }  if (atacanteSeg != null && atacanteSeg.func_70089_S() && !(atacanteSeg instanceof EntityPlayer)) {
/*  63 */           lobo.func_70624_b(atacanteSeg); continue;
/*  64 */         }  if (lobo.func_70638_az() == null && lobo.func_70068_e((Entity)seg) > 25.0D) {
/*  65 */           lobo.func_70661_as().func_75497_a((Entity)seg, 1.25D);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static boolean esLoboDelSeguidor(EntitySeguidor seg, EntityWolf lobo, EntityPlayer dueno) {
/*  73 */     if (lobo.getEntityData().func_186855_b("SeguidorLoboOwner")) {
/*  74 */       UUID id = lobo.getEntityData().func_186857_a("SeguidorLoboOwner");
/*  75 */       return (id != null && id.equals(seg.func_110124_au()));
/*     */     } 
/*  77 */     return lobo.func_152114_e((EntityLivingBase)dueno);
/*     */   }
/*     */   
/*     */   private static boolean tieneHueso(EntitySeguidor seg) {
/*  81 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/*  82 */       ItemStack st = seg.mochila.func_70301_a(i);
/*  83 */       if (!st.func_190926_b() && st.func_77973_b() == Items.field_151103_aS) return true; 
/*     */     } 
/*  85 */     return UsefulBackpacksScanner.tieneItemEnMochilas(seg, Items.field_151103_aS.getClass());
/*     */   }
/*     */   
/*     */   private static boolean consumirHueso(EntitySeguidor seg) {
/*  89 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/*  90 */       ItemStack st = seg.mochila.func_70301_a(i);
/*  91 */       if (!st.func_190926_b() && st.func_77973_b() == Items.field_151103_aS) {
/*  92 */         st.func_190918_g(1);
/*  93 */         if (st.func_190926_b()) seg.mochila.func_70299_a(i, ItemStack.field_190927_a); 
/*  94 */         return true;
/*     */       } 
/*     */     } 
/*  97 */     ItemStack deBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */         {
/*     */           public double score(ItemStack st) {
/* 100 */             return (st.func_77973_b() == Items.field_151103_aS) ? 10.0D : -1.0D;
/*     */           }
/*     */         },  0.0D, true);
/* 103 */     return !deBp.func_190926_b();
/*     */   }
/*     */   
/*     */   private static void mostrarParticulas(EntitySeguidor seg, EntityWolf lobo, EnumParticleTypes tipo) {
/* 107 */     if (seg.field_70170_p instanceof WorldServer)
/* 108 */       ((WorldServer)seg.field_70170_p).func_175739_a(tipo, lobo.field_70165_t, lobo.field_70163_u + 0.6D, lobo.field_70161_v, 7, 0.3D, 0.3D, 0.3D, 0.02D, new int[0]); 
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\WolfCompanionScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */