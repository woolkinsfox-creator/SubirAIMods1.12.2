package com.seguidorpro.mod.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HogarScanner {
    public static BlockPos buscarCamaEnHogar(World world, BlockPos centro, int radio) {
        for (int x = -radio; x <= radio; x++) {
            for (int y = -5; y <= 5; y++) {
                for (int z = -radio; z <= radio; z++) {
                    BlockPos pos = centro.add(x, y, z);
                    IBlockState state = world.getBlockState(pos);
                    if (state.getBlock() instanceof BlockBed) {
                        if (!esSpawnDeJugador(world, pos) && estaEnHabitacionConPuerta(world, pos)) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean esSpawnDeJugador(World world, BlockPos bedPos) {
        for (EntityPlayer p : world.playerEntities) {
            BlockPos spawn = p.getBedLocation(world.provider.getDimension());
            if (spawn != null && spawn.distanceSq(bedPos) <= 9.0D) {
                return true;
            }
        }
        return false;
    }

    private static boolean estaEnHabitacionConPuerta(World world, BlockPos bedPos) {
        boolean tienePuerta = false;
        int paredes = 0;
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            for (int d = 1; d <= 8; d++) {
                BlockPos check = bedPos.offset(dir, d);
                Block b = world.getBlockState(check).getBlock();
                if (b instanceof BlockDoor) {
                    tienePuerta = true;
                    paredes++;
                    break;
                }
                if (world.getBlockState(check).isFullBlock()) {
                    paredes++;
                    break;
                }
            }
        }
        if (!tienePuerta) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (world.getBlockState(bedPos.add(dx, 0, dz)).getBlock() instanceof BlockDoor) {
                        tienePuerta = true;
                        break;
                    }
                }
            }
        }
        return tienePuerta && paredes >= 3;
    }
}
