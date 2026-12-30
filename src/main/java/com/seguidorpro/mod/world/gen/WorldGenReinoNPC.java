package com.seguidorpro.mod.world.gen;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.entity.EntityReyNPC;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

public class WorldGenReinoNPC implements IWorldGenerator {
    @Override public void generate(Random r, int cx, int cz, World w, IChunkGenerator g, IChunkProvider p) {
        if (w.provider.getDimension() != 0 || r.nextInt(220) != 0) return;
        int x = cx * 16 + 8, z = cz * 16 + 8;
        BlockPos top = w.getTopSolidOrLiquidBlock(new BlockPos(x, 64, z));
        if (top.getY() < 60 || w.getBlockState(top.down()).getMaterial().isLiquid()) return;
        // Genera una Hacienda / Reino fortificado con Rey y Guardias
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            w.setBlockState(top.add(dx, -1, dz), Blocks.COBBLESTONE.getDefaultState());
            if (Math.abs(dx) == 6 || Math.abs(dz) == 6) {
                w.setBlockState(top.add(dx, 0, dz), Blocks.STONEBRICK.getDefaultState());
                w.setBlockState(top.add(dx, 1, dz), Blocks.STONEBRICK.getDefaultState());
            }
        }
        w.setBlockState(top.add(0, 0, -6), Blocks.AIR.getDefaultState());
        w.setBlockState(top.add(0, 1, -6), Blocks.AIR.getDefaultState());
        EntityReyNPC rey = new EntityReyNPC(w);
        rey.setPosition(top.getX() + 0.5, top.getY(), top.getZ() + 0.5);
        w.spawnEntity(rey);
        for (int i = 0; i < 2; i++) {
            EntityColono gr = new EntityColono(w);
            gr.setProfesion(EntityColono.Profesion.GUARDIA);
            gr.setNombreColono("Guardia Real");
            gr.setCamaPos(top);
            gr.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            gr.setPosition(top.getX() + 2 + i, top.getY(), top.getZ() + 2);
            w.spawnEntity(gr);
        }
    }
}
