package com.seguidorpro.mod.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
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
        if (block == Blocks.AIR || block == Blocks.STONE) return false;
        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("ore") || path.contains("mena")) return true;
        }
        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                for (int id : OreDictionary.getOreIDs(stack)) {
                    String name = OreDictionary.getOreName(id).toLowerCase();
                    if (name.startsWith("ore")) return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public static boolean esTroncoNatural(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLeaves) return false;
        if (block instanceof BlockPlanks || block instanceof BlockDoor) return false;
        if (block instanceof BlockLog || block.isWood(world, pos)) return true;
        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if ((path.contains("log") || path.contains("wood") || path.contains("tronco")) && !path.contains("plank")) {
                return true;
            }
        }
        return false;
    }

    public static boolean esArbol(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;
        BlockPos base = obtenerTroncoBase(world, pos);
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    Block b = world.getBlockState(base.add(dx, dy, dz)).getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
                }
            }
        }
        boolean tieneHojas = false;
        for (int y = 1; y <= 24; y++) {
            BlockPos arriba = base.up(y);
            if (world.isAirBlock(arriba)) break;
            if (!esTroncoNatural(world, arriba)) {
                IBlockState st = world.getBlockState(arriba);
                if (st.getBlock() instanceof BlockLeaves || st.getBlock().isLeaves(st, world, arriba)) {
                    tieneHojas = true;
                }
                break;
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    IBlockState st = world.getBlockState(arriba.add(dx, 0, dz));
                    if (st.getBlock() instanceof BlockLeaves || st.getBlock().isLeaves(st, world, arriba.add(dx, 0, dz))) {
                        tieneHojas = true;
                    }
                }
            }
        }
        return tieneHojas;
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        return esArbol(world, pos);
    }

    public static boolean esParteDeArbol(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        if (esTroncoNatural(world, pos)) return true;
        IBlockState st = world.getBlockState(pos);
        return st.getBlock() instanceof BlockLeaves || st.getBlock().isLeaves(st, world, pos);
    }

    public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
        BlockPos actual = pos;
        while (actual.getY() > 1 && esTroncoNatural(world, actual.down())) {
            actual = actual.down();
        }
        return actual;
    }
}
