package com.seguidorpro.mod.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockOre;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

public class ModBlockScanner {
    private static Boolean fallingTreeCargado = null;

    public static boolean isFallingTreeLoaded() {
        if (fallingTreeCargado == null) {
            fallingTreeCargado = Loader.isModLoaded("fallingtree") || Loader.isModLoaded("falling_tree");
        }
        return fallingTreeCargado;
    }

    public static boolean esMineral(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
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
                    if (name != null && (name.startsWith("ore") || name.contains("Ore"))) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}

        return false;
    }

    public static boolean esTronco(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLog || block.isWood(world, pos)) return true;

        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("log") || path.contains("wood") || path.contains("tronco")) {
                return true;
            }
        }

        try {
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                int[] ids = OreDictionary.getOreIDs(stack);
                for (int id : ids) {
                    String name = OreDictionary.getOreName(id);
                    if (name != null && (name.equals("logWood") || name.contains("Wood") || name.contains("Log"))) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}

        return false;
    }
}
