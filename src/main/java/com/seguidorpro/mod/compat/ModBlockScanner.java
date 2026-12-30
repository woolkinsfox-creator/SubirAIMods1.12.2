package com.seguidorpro.mod.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

public class ModBlockScanner {

    public static boolean isFallingTreeLoaded() {
        return Loader.isModLoaded("fallingtree");
    }

    public static boolean esMineral(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (world.isAirBlock(pos)) return false;

        ResourceLocation reg = block.getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("ore") || path.contains("mena") || path.contains("mineral")) {
                return true;
            }
        }

        Item item = Item.getItemFromBlock(block);
        if (item != null) {
            ItemStack stack = new ItemStack(item, 1, block.getMetaFromState(state));
            if (!stack.isEmpty()) {
                int[] ids = OreDictionary.getOreIDs(stack);
                for (int id : ids) {
                    String oreName = OreDictionary.getOreName(id);
                    if (oreName.startsWith("ore")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean esTroncoNatural(World world, BlockPos pos) {
        if (world.isAirBlock(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if (block instanceof BlockPlanks || block instanceof BlockDoor || block instanceof BlockLeaves || block.isLeaves(state, world, pos)) {
            return false;
        }

        boolean esMaderaTronco = (block instanceof BlockLog) || block.isWood(world, pos);
        if (!esMaderaTronco) {
            ResourceLocation reg = block.getRegistryName();
            if (reg != null) {
                String path = reg.getResourcePath().toLowerCase();
                if ((path.contains("log") || path.contains("wood"))
                    && !path.contains("plank") && !path.contains("door")
                    && !path.contains("slab") && !path.contains("stair")
                    && !path.contains("fence") && !path.contains("leave")) {
                    esMaderaTronco = true;
                }
            }
        }
        return esMaderaTronco;
    }

    public static boolean esArbolReal(World world, BlockPos pos) {
        if (!esTroncoNatural(world, pos)) return false;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Block b = world.getBlockState(pos.add(dx, dy, dz)).getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) {
                        return false;
                    }
                }
            }
        }
        for (int dy = 1; dy <= 14; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos check = pos.add(dx, dy, dz);
                    IBlockState st = world.getBlockState(check);
                    Block b = st.getBlock();
                    if (b instanceof BlockLeaves || b.isLeaves(st, world, check)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
