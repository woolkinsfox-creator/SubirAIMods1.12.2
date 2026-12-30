package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

public class EscapeMiningHelper {

    public static BlockPos buscarBloqueEncierro(EntitySeguidor seg, EntityPlayer dueno) {
        if (dueno == null || seg.world.isRemote) return null;
        double distSq = seg.getDistanceSq(dueno);
        if (distSq <= 16.0D || distSq > 625.0D) return null;

        Path path = seg.getNavigator().getPathToEntityLiving(dueno);
        boolean sinCamino = (path == null || path.getCurrentPathLength() <= 1);
        boolean atascado = (Math.abs(seg.motionX) < 0.02D && Math.abs(seg.motionZ) < 0.02D && seg.collidedHorizontally);

        if (!sinCamino && !atascado) return null;

        EnumFacing dir = EnumFacing.getFacingFromVector(
            (float)(dueno.posX - seg.posX),
            0.0F,
            (float)(dueno.posZ - seg.posZ)
        );

        BlockPos base = new BlockPos(seg.posX, seg.posY, seg.posZ);
        BlockPos[] candidatos = new BlockPos[] {
            base.offset(dir).up(),
            base.offset(dir),
            base.up(2),
            base.offset(dir).up(2)
        };

        for (BlockPos pos : candidatos) {
            IBlockState st = seg.world.getBlockState(pos);
            float dureza = st.getBlockHardness(seg.world, pos);
            if (!seg.world.isAirBlock(pos) && dureza >= 0.0F && dureza < 50.0F && st.getMaterial().blocksMovement()) {
                return pos;
            }
        }
        return null;
    }

    public static boolean picarBloqueEncierro(EntitySeguidor seg, BlockPos pos, int ticksAcumulados) {
        if (pos == null || seg.world.isAirBlock(pos)) return true;
        EquipmentScanner.equiparMejorPicoParaBloque(seg, seg.world, pos);

        seg.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 30.0F, 30.0F);
        if (ticksAcumulados % 4 == 1) {
            seg.swingArm(EnumHand.MAIN_HAND);
            IBlockState st = seg.world.getBlockState(pos);
            if (seg.world instanceof WorldServer) {
                ((WorldServer) seg.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, Block.getStateId(st));
            }
        }

        int necesarios = EquipmentScanner.calcularTicksMinadoBloque(seg, seg.world, pos);
        if (ticksAcumulados >= necesarios) {
            seg.world.destroyBlock(pos, true);
            if (!seg.equipo.getStackInSlot(4).isEmpty()) {
                seg.equipo.getStackInSlot(4).damageItem(1, seg);
            }
            return true;
        }
        return false;
    }
}
