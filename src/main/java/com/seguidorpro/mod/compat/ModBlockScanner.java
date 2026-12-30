package com.seguidorpro.mod.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockPlanks;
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
        if (world == null || pos == null) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block.isAir(state, world, pos)) return false;
        if (block instanceof BlockOre) return true;

        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("ore") || path.contains("mena") || path.contains("mineral")) {
                return true;
            }
        }

        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                int[] ids = OreDictionary.getOreIDs(stack);
                for (int id : ids) {
                    String name = OreDictionary.getOreName(id);
                    if (name != null && name.startsWith("ore")) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}

        return false;
    }

    public static boolean esTroncoNatural(World world, BlockPos pos) {
        if (world == null || pos == null) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block.isAir(state, world, pos)) return false;
        if (block instanceof BlockLeaves || block instanceof BlockPlanks || block instanceof BlockDoor) return false;

        if (block instanceof BlockLog || block.isWood(world, pos)) {
            return true;
        }

        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if ((path.contains("log") || path.contains("wood") || path.contains("trunk") || path.contains("tronco"))
                    && !path.contains("plank") && !path.contains("door") && !path.contains("slab")
                    && !path.contains("stair") && !path.contains("fence") && !path.contains("leaves")) {
                return true;
            }
        }
        return false;
    }

    public static boolean esHojaNatural(World world, BlockPos pos) {
        if (world == null || pos == null) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLeaves || block.isLeaves(state, world, pos)) return true;
        ResourceLocation reg = block.getRegistryName();
        return reg != null && reg.getResourcePath().toLowerCase().contains("leaves");
    }

    public static boolean esParteDeArbol(World world, BlockPos pos) {
        return esTroncoNatural(world, pos) || esHojaNatural(world, pos);
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;

        boolean tieneHojas = false;
        int construccionCerca = 0;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 14; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos check = pos.add(dx, dy, dz);
                    IBlockState st = world.getBlockState(check);
                    Block b = st.getBlock();
                    if (esHojaNatural(world, check)) {
                        tieneHojas = true;
                    }
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) {
                        construccionCerca++;
                    }
                }
            }
        }

        return tieneHojas && construccionCerca <= 1;
    }

    public static BlockPos obtenerTroncoBase(World world, BlockPos pos) {
        if (world == null || pos == null) return pos;
        BlockPos actual = pos;
        while (actual.getY() > 1 && esTroncoNatural(world, actual.down())) {
            actual = actual.down();
        }
        return actual;
    }
}
