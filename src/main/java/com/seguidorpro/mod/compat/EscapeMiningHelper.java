/*    */ package com.seguidorpro.mod.compat;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import net.minecraft.block.Block;
/*    */ import net.minecraft.block.state.IBlockState;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.pathfinding.Path;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ import net.minecraft.util.EnumHand;
/*    */ import net.minecraft.util.EnumParticleTypes;
/*    */ import net.minecraft.util.math.BlockPos;
/*    */ import net.minecraft.world.WorldServer;
/*    */ 
/*    */ public class EscapeMiningHelper {
/*    */   public static BlockPos buscarBloqueEncierro(EntitySeguidor seg, EntityPlayer dueno) {
/* 17 */     if (dueno == null || seg.field_70170_p.field_72995_K) return null; 
/* 18 */     double distSq = seg.func_70068_e((Entity)dueno);
/* 19 */     if (distSq <= 16.0D || distSq > 625.0D) return null;
/*    */     
/* 21 */     Path path = seg.func_70661_as().func_75494_a((Entity)dueno);
/* 22 */     boolean sinCamino = (path == null || path.func_75874_d() <= 1);
/* 23 */     boolean atascado = (Math.abs(seg.field_70159_w) < 0.02D && Math.abs(seg.field_70179_y) < 0.02D && seg.field_70123_F);
/*    */     
/* 25 */     if (!sinCamino && !atascado) return null;
/*    */     
/* 27 */     EnumFacing dir = EnumFacing.func_176737_a((float)(dueno.field_70165_t - seg.field_70165_t), 0.0F, (float)(dueno.field_70161_v - seg.field_70161_v));
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 33 */     BlockPos base = new BlockPos(seg.field_70165_t, seg.field_70163_u, seg.field_70161_v);
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 38 */     BlockPos[] candidatos = { base.func_177972_a(dir).func_177984_a(), base.func_177972_a(dir), base.func_177981_b(2), base.func_177972_a(dir).func_177981_b(2) };
/*    */ 
/*    */     
/* 41 */     for (BlockPos pos : candidatos) {
/* 42 */       IBlockState st = seg.field_70170_p.func_180495_p(pos);
/* 43 */       float dureza = st.func_185887_b(seg.field_70170_p, pos);
/* 44 */       if (!seg.field_70170_p.func_175623_d(pos) && dureza >= 0.0F && dureza < 50.0F && st.func_185904_a().func_76230_c()) {
/* 45 */         return pos;
/*    */       }
/*    */     } 
/* 48 */     return null;
/*    */   }
/*    */   
/*    */   public static boolean picarBloqueEncierro(EntitySeguidor seg, BlockPos pos, int ticksAcumulados) {
/* 52 */     if (pos == null || seg.field_70170_p.func_175623_d(pos)) return true; 
/* 53 */     EquipmentScanner.equiparMejorPicoParaBloque(seg, seg.field_70170_p, pos);
/*    */     
/* 55 */     seg.func_70671_ap().func_75650_a(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D, 30.0F, 30.0F);
/* 56 */     if (ticksAcumulados % 4 == 1) {
/* 57 */       seg.func_184609_a(EnumHand.MAIN_HAND);
/* 58 */       IBlockState st = seg.field_70170_p.func_180495_p(pos);
/* 59 */       if (seg.field_70170_p instanceof WorldServer) {
/* 60 */         ((WorldServer)seg.field_70170_p).func_175739_a(EnumParticleTypes.BLOCK_CRACK, pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, new int[] { Block.func_176210_f(st) });
/*    */       }
/*    */     } 
/*    */     
/* 64 */     int necesarios = EquipmentScanner.calcularTicksMinadoBloque(seg, seg.field_70170_p, pos);
/* 65 */     if (ticksAcumulados >= necesarios) {
/* 66 */       seg.field_70170_p.func_175655_b(pos, true);
/* 67 */       if (!seg.equipo.func_70301_a(4).func_190926_b()) {
/* 68 */         seg.equipo.func_70301_a(4).func_77972_a(1, (EntityLivingBase)seg);
/*    */       }
/* 70 */       return true;
/*    */     } 
/* 72 */     return false;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\EscapeMiningHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */