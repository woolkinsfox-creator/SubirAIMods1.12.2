package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeMiningHelper {

    public static BlockPos encontrarBloqueEscape(EntitySeguidor seg, EntityPlayer dueno) {
        if (seg == null || dueno == null) return null;
        World world = seg.world;
        Vec3d dir = new Vec3d(dueno.posX - seg.posX, 0, dueno.posZ - seg.posZ).normalize();
        BlockPos base = seg.getPosition();

        BlockPos[] candidatos = new BlockPos[] {
            base.add(Math.round(dir.x), 1, Math.round(dir.z)),
            base.add(Math.round(dir.x), 0, Math.round(dir.z)),
            base.up(2)
        };

        for (BlockPos pos : candidatos) {
            if (!world.isAirBlock(pos)) {
                IBlockState st = world.getBlockState(pos);
                float hard = st.getBlockHardness(world, pos);
                if (hard >= 0 && hard <= 50.0F && !st.getMaterial().isLiquid()) {
                    return pos;
                }
            }
        }
        return null;
    }

    public static int picarBloqueEscape(EntitySeguidor seg, BlockPos pos, int ticksActuales) {
        if (seg == null || pos == null) return 0;
        World world = seg.world;
        if (world.isAirBlock(pos)) return 0;

        EquipmentScanner.equiparMejorPicoParaBloque(seg, world, pos);
        seg.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 30.0F, 30.0F);
        if (ticksActuales % 5 == 0) {
            seg.swingArm(EnumHand.MAIN_HAND);
        }

        int necesarios = EquipmentScanner.obtenerTiempoPicado(seg, world, pos);
        if (ticksActuales + 1 >= necesarios) {
            world.destroyBlock(pos, true);
            return 0;
        }
        return ticksActuales + 1;
    }
}
