/*    */ package com.seguidorpro.mod.entity;
/*    */ 
/*    */ import net.minecraft.block.Block;
/*    */ import net.minecraft.block.state.IBlockState;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ import net.minecraft.util.math.BlockPos;
/*    */ import net.minecraft.util.math.Vec3i;
/*    */ import net.minecraft.world.World;
/*    */ 
/*    */ public class HogarScanner
/*    */ {
/*    */   public static BlockPos buscarCamaEnHogar(World world, BlockPos centro, int radio) {
/* 14 */     for (int x = -radio; x <= radio; x++) {
/* 15 */       for (int y = -5; y <= 5; y++) {
/* 16 */         for (int z = -radio; z <= radio; z++) {
/* 17 */           BlockPos pos = centro.func_177982_a(x, y, z);
/* 18 */           IBlockState state = world.func_180495_p(pos);
/* 19 */           if (state.func_177230_c() instanceof net.minecraft.block.BlockBed && 
/* 20 */             !esSpawnDeJugador(world, pos) && estaEnHabitacionConPuerta(world, pos)) {
/* 21 */             return pos;
/*    */           }
/*    */         } 
/*    */       } 
/*    */     } 
/*    */     
/* 27 */     return null;
/*    */   }
/*    */   
/*    */   private static boolean esSpawnDeJugador(World world, BlockPos bedPos) {
/* 31 */     for (EntityPlayer p : world.field_73010_i) {
/* 32 */       BlockPos spawn = p.getBedLocation(world.field_73011_w.getDimension());
/* 33 */       if (spawn != null && spawn.func_177951_i((Vec3i)bedPos) <= 9.0D) {
/* 34 */         return true;
/*    */       }
/*    */     } 
/* 37 */     return false;
/*    */   }
/*    */   
/*    */   private static boolean estaEnHabitacionConPuerta(World world, BlockPos bedPos) {
/* 41 */     boolean tienePuerta = false;
/* 42 */     int paredes = 0;
/* 43 */     for (EnumFacing dir : EnumFacing.field_176754_o) {
/* 44 */       for (int d = 1; d <= 8; d++) {
/* 45 */         BlockPos check = bedPos.func_177967_a(dir, d);
/* 46 */         Block b = world.func_180495_p(check).func_177230_c();
/* 47 */         if (b instanceof net.minecraft.block.BlockDoor) {
/* 48 */           tienePuerta = true;
/* 49 */           paredes++;
/*    */           break;
/*    */         } 
/* 52 */         if (world.func_180495_p(check).func_185913_b()) {
/* 53 */           paredes++;
/*    */           break;
/*    */         } 
/*    */       } 
/*    */     } 
/* 58 */     if (!tienePuerta) {
/* 59 */       for (int dx = -6; dx <= 6; dx++) {
/* 60 */         for (int dz = -6; dz <= 6; dz++) {
/* 61 */           if (world.func_180495_p(bedPos.func_177982_a(dx, 0, dz)).func_177230_c() instanceof net.minecraft.block.BlockDoor) {
/* 62 */             tienePuerta = true;
/*    */             break;
/*    */           } 
/*    */         } 
/*    */       } 
/*    */     }
/* 68 */     return (tienePuerta && paredes >= 3);
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\entity\HogarScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */