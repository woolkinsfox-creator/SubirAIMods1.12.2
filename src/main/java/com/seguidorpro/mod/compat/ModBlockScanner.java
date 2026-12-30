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
            if (path.contains("ore")) return true;
        }
        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                for (int id : OreDictionary.getOreIDs(stack)) {
                    String name = OreDictionary.getOreName(id).toLowerCase();
                    if (name.startsWith("ore")) return true;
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
        return esArbolReal(world, pos);
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;
        boolean tieneHojas = false;
        for (int dy = 0; dy <= 18; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    IBlockState st = world.getBlockState(p);
                    if (st.getBlock() instanceof BlockLeaves || st.getBlock().isLeaves(st, world, p)) {
                        tieneHojas = true;
                        break;
                    }
                }
                if (tieneHojas) break;
            }
            if (tieneHojas) break;
        }
        if (!tieneHojas) return false;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Block b = world.getBlockState(pos.add(dx, dy, dz)).getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
                }
            }
        }
        return true;
    }

    public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
        BlockPos base = pos;
        for (int y = 1; y <= 20; y++) {
            BlockPos abajo = pos.down(y);
            if (esTroncoNatural(world, abajo)) {
                base = abajo;
            } else {
                break;
            }
        }
        return base;
    }

    public static boolean esParteDeArbol(World world, BlockPos pos) {
        if (world == null || pos == null || world.isAirBlock(pos)) return false;
        if (esTroncoNatural(world, pos)) return true;
        IBlockState st = world.getBlockState(pos);
        return st.getBlock() instanceof BlockLeaves || st.getBlock().isLeaves(st, world, pos);
    }
}
