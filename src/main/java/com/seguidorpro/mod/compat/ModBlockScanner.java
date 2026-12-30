package com.seguidorpro.mod.compat;

import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

public class ModBlockScanner {

    public static boolean isFallingTreeLoaded() {
        return Loader.isModLoaded("falling_tree") || Loader.isModLoaded("fallingtree");
    }

    public static boolean esMineral(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockOre || block instanceof BlockRedstoneOre) return true;
        String reg = block.getRegistryName() != null ? block.getRegistryName().toString().toLowerCase() : "";
        if (reg.contains("ore")) return true;
        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                for (int id : OreDictionary.getOreIDs(stack)) {
                    String name = OreDictionary.getOreName(id);
                    if (name.startsWith("ore")) return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static boolean esTroncoNatural(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLeaves) return false;
        if (block instanceof BlockLog || block.isWood(world, pos)) return true;
        String reg = block.getRegistryName() != null ? block.getRegistryName().toString().toLowerCase() : "";
        return (reg.contains("log") || reg.contains("wood")) && !reg.contains("plank");
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;
        boolean tieneHojas = false;
        for (int dy = 1; dy <= 10; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    IBlockState st = world.getBlockState(p);
                    Block b = st.getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
                    if (b instanceof BlockLeaves || b.isLeaves(st, world, p)) tieneHojas = true;
                }
            }
        }
        return tieneHojas;
    }

    public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
        BlockPos actual = pos;
        for (int i = 0; i < 15; i++) {
            BlockPos abajo = actual.down();
            if (esTroncoNatural(world, abajo)) {
                actual = abajo;
            } else {
                break;
            }
        }
        return actual;
    }
}
