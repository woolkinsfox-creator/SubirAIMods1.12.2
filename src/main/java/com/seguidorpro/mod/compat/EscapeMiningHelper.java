package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EscapeMiningHelper {
    public static BlockPos encontrarBloqueEscape(EntitySeguidor seg, EntityPlayer dueno) {
        if (seg == null || dueno == null) return null;
        BlockPos base = seg.getPosition();
        double dx = dueno.posX - seg.posX;
        double dz = dueno.posZ - seg.posZ;
        int stepX = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? 1 : -1) : 0;
        int stepZ = Math.abs(dz) >= Math.abs(dx) ? (dz > 0 ? 1 : -1) : 0;

        BlockPos[] candidatos = new BlockPos[] {
            base.add(stepX, 1, stepZ),
            base.add(stepX, 0, stepZ),
            base.add(stepX, 2, stepZ)
        };
        for (BlockPos p : candidatos) {
            IBlockState st = seg.world.getBlockState(p);
            if (!st.getBlock().isAir(st, seg.world, p) && st.getBlockHardness(seg.world, p) >= 0) {
                return p;
            }
        }
        return null;
    }

    public static void picarBloqueEscape(EntitySeguidor seg, BlockPos pos) {
        if (seg == null || pos == null) return;
        IBlockState st = seg.world.getBlockState(pos);
        if (st.getBlock().isAir(st, seg.world, pos) || st.getBlockHardness(seg.world, pos) < 0) return;
        EquipmentScanner.equiparMejorPicoParaBloque(seg, st);
        seg.swingArm(EnumHand.MAIN_HAND);
        seg.world.destroyBlock(pos, true);
    }
}
