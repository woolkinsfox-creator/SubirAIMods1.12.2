package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EscapeMiningHelper {

    public static BlockPos encontrarBloqueEscape(EntitySeguidor seguidor, EntityPlayer dueno) {
        if (seguidor == null || dueno == null) return null;
        World world = seguidor.world;
        EnumFacing dir = EnumFacing.getFacingFromVector(
                (float) (dueno.posX - seguidor.posX),
                0.0F,
                (float) (dueno.posZ - seguidor.posZ)
        );
        BlockPos base = seguidor.getPosition();
        BlockPos[] candidatos = new BlockPos[]{
                base.offset(dir).up(),
                base.offset(dir),
                base.up(2),
                base.offset(dir.rotateY()).up(),
                base.offset(dir.rotateY()),
                base.offset(dir.rotateYCCW()).up(),
                base.offset(dir.rotateYCCW())
        };
        for (BlockPos pos : candidatos) {
            IBlockState st = world.getBlockState(pos);
            if (!st.getBlock().isAir(st, world, pos) && st.getMaterial().blocksMovement()) {
                float hard = st.getBlockHardness(world, pos);
                if (hard >= 0.0F && hard <= 50.0F) {
                    return pos;
                }
            }
        }
        return null;
    }

    public static boolean picarBloqueEscape(EntitySeguidor seguidor, BlockPos pos, int ticksActuales) {
        if (seguidor == null || pos == null) return true;
        World world = seguidor.world;
        IBlockState st = world.getBlockState(pos);
        if (st.getBlock().isAir(st, world, pos)) return true;

        EquipmentScanner.equiparMejorPicoParaBloque(seguidor, st);
        seguidor.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 30.0F, 30.0F);
        seguidor.swingArm(EnumHand.MAIN_HAND);

        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(
                    EnumParticleTypes.BLOCK_CRACK,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    4, 0.25D, 0.25D, 0.25D, 0.05D,
                    net.minecraft.block.Block.getStateId(st)
            );
        }

        int necesarios = EquipmentScanner.obtenerTicksPicado(seguidor, world, pos);
        if (ticksActuales >= necesarios) {
            world.destroyBlock(pos, true);
            seguidor.equipo.getStackInSlot(4).damageItem(1, seguidor);
            return true;
        }
        return false;
    }
}
