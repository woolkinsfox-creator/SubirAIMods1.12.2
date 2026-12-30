/*     */ package com.seguidorpro.mod.compat;
/*     */ 
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.common.Loader;
/*     */ import net.minecraftforge.oredict.OreDictionary;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ModBlockScanner
/*     */ {
/*     */   public static boolean isFallingTreeLoaded() {
/*  20 */     return Loader.isModLoaded("fallingtree");
/*     */   }
/*     */   
/*     */   public static boolean esMineral(World world, BlockPos pos) {
/*  24 */     IBlockState state = world.func_180495_p(pos);
/*  25 */     Block block = state.func_177230_c();
/*  26 */     if (world.func_175623_d(pos)) return false;
/*     */     
/*  28 */     ResourceLocation reg = block.getRegistryName();
/*  29 */     if (reg != null) {
/*  30 */       String path = reg.func_110623_a().toLowerCase();
/*  31 */       if (path.contains("ore") || path.contains("mena") || path.contains("mineral")) {
/*  32 */         return true;
/*     */       }
/*     */     } 
/*     */     
/*  36 */     Item item = Item.func_150898_a(block);
/*  37 */     if (item != null) {
/*  38 */       ItemStack stack = new ItemStack(item, 1, block.func_176201_c(state));
/*  39 */       if (!stack.func_190926_b()) {
/*  40 */         int[] ids = OreDictionary.getOreIDs(stack);
/*  41 */         for (int id : ids) {
/*  42 */           String oreName = OreDictionary.getOreName(id);
/*  43 */           if (oreName.startsWith("ore")) {
/*  44 */             return true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*  49 */     return false;
/*     */   }
/*     */   
/*     */   public static boolean esTroncoNatural(World world, BlockPos pos) {
/*  53 */     if (world.func_175623_d(pos)) return false; 
/*  54 */     IBlockState state = world.func_180495_p(pos);
/*  55 */     Block block = state.func_177230_c();
/*     */     
/*  57 */     if (block instanceof net.minecraft.block.BlockPlanks || block instanceof net.minecraft.block.BlockDoor || block instanceof net.minecraft.block.BlockLeaves || block.isLeaves(state, (IBlockAccess)world, pos)) {
/*  58 */       return false;
/*     */     }
/*     */     
/*  61 */     boolean esMaderaTronco = (block instanceof net.minecraft.block.BlockLog || block.isWood((IBlockAccess)world, pos));
/*  62 */     if (!esMaderaTronco) {
/*  63 */       ResourceLocation reg = block.getRegistryName();
/*  64 */       if (reg != null) {
/*  65 */         String path = reg.func_110623_a().toLowerCase();
/*  66 */         if ((path.contains("log") || path.contains("wood")) && 
/*  67 */           !path.contains("plank") && !path.contains("door") && 
/*  68 */           !path.contains("slab") && !path.contains("stair") && 
/*  69 */           !path.contains("fence") && !path.contains("leave")) {
/*  70 */           esMaderaTronco = true;
/*     */         }
/*     */       } 
/*     */     } 
/*  74 */     return esMaderaTronco;
/*     */   }
/*     */   
/*     */   public static boolean esHojaNatural(World world, BlockPos pos) {
/*  78 */     if (world.func_175623_d(pos)) return false; 
/*  79 */     IBlockState state = world.func_180495_p(pos);
/*  80 */     Block block = state.func_177230_c();
/*  81 */     if (block instanceof net.minecraft.block.BlockLeaves || block.isLeaves(state, (IBlockAccess)world, pos)) {
/*  82 */       return true;
/*     */     }
/*  84 */     ResourceLocation reg = block.getRegistryName();
/*  85 */     if (reg != null) {
/*  86 */       String path = reg.func_110623_a().toLowerCase();
/*  87 */       if (path.contains("leaves") || path.contains("foliage")) {
/*  88 */         return true;
/*     */       }
/*     */     } 
/*  91 */     return false;
/*     */   }
/*     */   
/*     */   public static boolean esArbolReal(World world, BlockPos pos) {
/*  95 */     if (!esTroncoNatural(world, pos)) return false; 
/*  96 */     for (int dx = -2; dx <= 2; dx++) {
/*  97 */       for (int i = -2; i <= 2; i++) {
/*  98 */         for (int dz = -2; dz <= 2; dz++) {
/*  99 */           Block b = world.func_180495_p(pos.func_177982_a(dx, i, dz)).func_177230_c();
/* 100 */           if (b instanceof net.minecraft.block.BlockPlanks || b instanceof net.minecraft.block.BlockDoor) {
/* 101 */             return false;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/* 106 */     for (int dy = 1; dy <= 16; dy++) {
/* 107 */       for (int i = -4; i <= 4; i++) {
/* 108 */         for (int dz = -4; dz <= 4; dz++) {
/* 109 */           if (esHojaNatural(world, pos.func_177982_a(i, dy, dz))) {
/* 110 */             return true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/* 115 */     return false;
/*     */   }
/*     */   
/*     */   public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
/* 119 */     BlockPos actual = pos;
/* 120 */     while (actual.func_177956_o() > 1 && esTroncoNatural(world, actual.func_177977_b())) {
/* 121 */       actual = actual.func_177977_b();
/*     */     }
/* 123 */     return actual;
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\ModBlockScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */