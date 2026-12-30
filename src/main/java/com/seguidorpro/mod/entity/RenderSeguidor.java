/*     */ package com.seguidorpro.mod.entity;
/*     */ import net.minecraft.block.BlockBed;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.model.ModelBase;
/*     */ import net.minecraft.client.model.ModelBiped;
/*     */ import net.minecraft.client.model.ModelPlayer;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.entity.RenderBiped;
/*     */ import net.minecraft.client.renderer.entity.RenderLivingBase;
/*     */ import net.minecraft.client.renderer.entity.RenderManager;
/*     */ import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLiving;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ 
/*     */ public class RenderSeguidor extends RenderBiped<EntitySeguidor> {
/*     */   private final ModelPlayer modeloDefault;
/*     */   
/*     */   public RenderSeguidor(RenderManager renderManagerIn) {
/*  24 */     super(renderManagerIn, (ModelBiped)new ModelPlayer(0.0F, false), 0.5F);
/*  25 */     this.modeloDefault = (ModelPlayer)this.field_77045_g;
/*  26 */     this.modeloSlim = new ModelPlayer(0.0F, true);
/*  27 */     func_177094_a((LayerRenderer)new LayerBipedArmor((RenderLivingBase)this)
/*     */         {
/*     */           protected void func_177177_a() {
/*  30 */             this.field_177189_c = (ModelBase)new ModelBiped(0.5F);
/*  31 */             this.field_177186_d = (ModelBase)new ModelBiped(1.0F);
/*     */           }
/*     */         });
/*     */   }
/*     */   private final ModelPlayer modeloSlim;
/*     */   
/*     */   protected void preRenderCallback(EntitySeguidor entitylivingbaseIn, float partialTickTime) {
/*  38 */     float scale = 0.9375F;
/*  39 */     GlStateManager.func_179152_a(scale, scale, scale);
/*     */   }
/*     */ 
/*     */   
/*     */   protected void applyRotations(EntitySeguidor entityLiving, float p_77043_2_, float rotationYaw, float partialTicks) {
/*  44 */     if (entityLiving.estaDurmiendo()) {
/*  45 */       float dirYaw = 0.0F;
/*  46 */       BlockPos cama = entityLiving.getCamaActual();
/*  47 */       if (cama != null && entityLiving.field_70170_p.func_175667_e(cama)) {
/*  48 */         IBlockState st = entityLiving.field_70170_p.func_180495_p(cama);
/*  49 */         if (st.func_177230_c() instanceof BlockBed) {
/*  50 */           EnumFacing facing = (EnumFacing)st.func_177229_b((IProperty)BlockBed.field_185512_D);
/*  51 */           dirYaw = facing.func_185119_l();
/*     */         } 
/*     */       } 
/*  54 */       GlStateManager.func_179114_b(dirYaw, 0.0F, 1.0F, 0.0F);
/*  55 */       GlStateManager.func_179114_b(90.0F, 0.0F, 0.0F, 1.0F);
/*  56 */       GlStateManager.func_179114_b(270.0F, 0.0F, 1.0F, 0.0F);
/*     */       return;
/*     */     } 
/*  59 */     super.func_77043_a((EntityLivingBase)entityLiving, p_77043_2_, rotationYaw, partialTicks);
/*     */   }
/*     */ 
/*     */   
/*     */   public void doRender(EntitySeguidor entity, double x, double y, double z, float entityYaw, float partialTicks) {
/*  64 */     ModelPlayer activo = entity.isSlim() ? this.modeloSlim : this.modeloDefault;
/*  65 */     this.field_77045_g = (ModelBase)activo;
/*     */     
/*  67 */     ItemStack mainHand = entity.func_184614_ca();
/*  68 */     ItemStack offHand = entity.func_184592_cb();
/*     */     
/*  70 */     ModelBiped.ArmPose poseDerecha = ModelBiped.ArmPose.EMPTY;
/*  71 */     ModelBiped.ArmPose poseIzquierda = ModelBiped.ArmPose.EMPTY;
/*     */     
/*  73 */     if (!mainHand.func_190926_b()) {
/*  74 */       if (entity.estaTensandoArco() && mainHand.func_77973_b() instanceof net.minecraft.item.ItemBow) {
/*  75 */         poseDerecha = ModelBiped.ArmPose.BOW_AND_ARROW;
/*  76 */       } else if (entity.estaBloqueando() && mainHand.func_77973_b() instanceof net.minecraft.item.ItemShield) {
/*  77 */         poseDerecha = ModelBiped.ArmPose.BLOCK;
/*     */       } else {
/*  79 */         poseDerecha = ModelBiped.ArmPose.ITEM;
/*     */       } 
/*     */     }
/*     */     
/*  83 */     if (!offHand.func_190926_b()) {
/*  84 */       if (entity.estaBloqueando() && offHand.func_77973_b() instanceof net.minecraft.item.ItemShield) {
/*  85 */         poseIzquierda = ModelBiped.ArmPose.BLOCK;
/*     */       } else {
/*  87 */         poseIzquierda = ModelBiped.ArmPose.ITEM;
/*     */       } 
/*     */     }
/*     */     
/*  91 */     activo.field_187076_m = poseDerecha;
/*  92 */     activo.field_187075_l = poseIzquierda;
/*  93 */     activo.field_78117_n = entity.func_70093_af();
/*     */     
/*  95 */     double renderY = entity.estaDurmiendo() ? (y - 0.55D) : y;
/*  96 */     super.func_76986_a((EntityLiving)entity, x, renderY, z, entityYaw, partialTicks);
/*     */   }
/*     */ 
/*     */   
/*     */   protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
        net.minecraft.util.ResourceLocation rlMundo = com.seguidorpro.mod.client.SkinManagerSeguidor.obtenerSkinEntidad(entity);
        if (rlMundo != null) return rlMundo;
/* 101 */     return SkinManagerSeguidor.getSkin(entity.func_110124_au());
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\entity\RenderSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */