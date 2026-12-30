package com.seguidorpro.mod.compat;

import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

public class ModBlockScanner {
    public static boolean isFallingTreeLoaded() {
        return Loader.isModLoaded("falling_tree") || Loader.isModLoaded("fallingtree");
    }

    public static boolean esMineral(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockOre || block instanceof BlockRedstoneOre) return true;
        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getPath().toLowerCase();
            if (path.contains("ore") && !path.contains("core") && !path.contains("store")) return true;
        }
        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                for (int id : OreDictionary.getOreIDs(stack)) {
                    String name = OreDictionary.getOreName(id);
                    if (name != null && name.startsWith("ore")) return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static boolean esTroncoNatural(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLeaves) return false;
        if (block instanceof BlockLog || block.isWood(world, pos)) {
            return !tieneConstruccionCerca(world, pos);
        }
        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getPath().toLowerCase();
            if ((path.contains("log") || path.contains("wood")) && !path.contains("plank") && !path.contains("slab") && !path.contains("stair") && !path.contains("door") && !path.contains("fence")) {
                return !tieneConstruccionCerca(world, pos);
            }
        }
        return false;
    }

    private static boolean tieneConstruccionCerca(World world, BlockPos pos) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Block b = world.getBlockState(pos.add(dx, dy, dz)).getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor || b instanceof BlockGlass || b instanceof BlockBed || b instanceof BlockChest) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;
        BlockPos p = pos;
        for (int i = 0; i < 30; i++) {
            BlockPos arriba = p.up();
            if (esTroncoNatural(world, arriba)) {
                p = arriba;
            } else {
                break;
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Block b = world.getBlockState(p.add(dx, dy, dz)).getBlock();
                    if (b instanceof BlockLeaves || b.isLeaves(world.getBlockState(p.add(dx, dy, dz)), world, p.add(dx, dy, dz))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
        BlockPos actual = pos;
        for (int i = 0; i < 35; i++) {
            BlockPos abajo = actual.down();
            if (esTroncoNatural(world, abajo)) {
                actual = abajo;
            } else {
                break;
            }
        }
        return actual;
    }

    public static boolean esParteDeArbol(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        Block b = state.getBlock();
        return esTroncoNatural(world, pos) || b instanceof BlockLeaves || b.isLeaves(state, world, pos);
    }
}
