package com.colonospro.mod.world.gen;
import com.colonospro.mod.SeguidorMod;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.entity.EntityReyNPC;
import com.colonospro.mod.world.AlmacenAldeaData;
import java.util.Random;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

public class WorldGenReinoNPC implements IWorldGenerator {
    private static boolean impGen = false, capGen = false;
    @Override public void generate(Random r, int cx, int cz, World w, IChunkGenerator g, IChunkProvider p) {
        if (w.provider.getDimension() != 0 || (impGen && capGen)) return;
        AxisAlignedBB box = new AxisAlignedBB(cx * 16 - 32, 0, cz * 16 - 32, cx * 16 + 48, 255, cz * 16 + 48);
        boolean hayAldeanos = !w.getEntitiesWithinAABB(EntityVillager.class, box).isEmpty();
        if (!hayAldeanos && r.nextInt(80) != 0) return;
        BlockPos c = w.getTopSolidOrLiquidBlock(new BlockPos(cx * 16 + 8, 64, cz * 16 + 8));
        if (c.getY() < 58 || w.getBlockState(c.down()).getMaterial().isLiquid()) return;
        boolean esImp = !impGen; if (esImp) impGen = true; else capGen = true;
        String nom = esImp ? "Imperio" : "Capas de la Tormenta";
        TextFormatting col = esImp ? TextFormatting.RED : TextFormatting.AQUA;
        for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++) {
            w.setBlockState(c.add(dx, -1, dz), Blocks.COBBLESTONE.getDefaultState());
            for (int dy = 0; dy <= 4; dy++) w.setBlockToAir(c.add(dx, dy, dz));
            if (Math.abs(dx) == 14 || Math.abs(dz) == 14) for (int dy = 0; dy <= 3; dy++) w.setBlockState(c.add(dx, dy, dz), (esImp ? Blocks.STONEBRICK : Blocks.COBBLESTONE).getDefaultState());
        }
        for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy <= 2; dy++) w.setBlockToAir(c.add(dx, dy, -14));
        w.setBlockState(c, SeguidorMod.BLOQUE_GOBERNADOR.getDefaultState());
        w.setBlockState(c.up(), Blocks.STANDING_BANNER.getDefaultState());
        TileEntity teB = w.getTileEntity(c.up());
        if (teB instanceof TileEntityBanner) ((TileEntityBanner) teB).setItemValues(new ItemStack(Items.BANNER, 1, (esImp ? EnumDyeColor.RED : EnumDyeColor.BLUE).getDyeDamage()), false);

        BlockPos alm = c.add(-8, 0, -8); edificio(w, alm, 5, 5);
        BlockPos cf = alm.add(-1, 0, 1); w.setBlockState(cf, Blocks.CHEST.getDefaultState());
        TileEntity teC = w.getTileEntity(cf);
        if (teC instanceof TileEntityChest) { TileEntityChest ch = (TileEntityChest) teC; ch.setInventorySlotContents(0, new ItemStack(Items.WHEAT_SEEDS, 64)); ch.setInventorySlotContents(1, new ItemStack(Items.BONE, 32)); ch.setInventorySlotContents(2, new ItemStack(Items.IRON_INGOT, 32)); ch.setInventorySlotContents(3, new ItemStack(Blocks.PLANKS, 64)); }
        AlmacenAldeaData.get(w).escanearYRegistrar(w, alm);

        BlockPos tal = c.add(8, 0, -8); edificio(w, tal, 5, 5); BlockPos mesa = tal.add(1, 0, 1); w.setBlockState(mesa, Blocks.CRAFTING_TABLE.getDefaultState()); w.setBlockState(tal.add(-1, 0, 1), Blocks.ANVIL.getDefaultState());
        BlockPos grj = c.add(-7, 0, 7);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            if (Math.abs(dx) == 4 || Math.abs(dz) == 4) w.setBlockState(grj.add(dx, 0, dz), (dx == 0 && dz == -4 ? Blocks.OAK_FENCE_GATE : Blocks.OAK_FENCE).getDefaultState());
            else if (dx == 0 && dz == 0) w.setBlockState(grj.add(dx, -1, dz), Blocks.WATER.getDefaultState());
            else { w.setBlockState(grj.add(dx, -1, dz), Blocks.FARMLAND.getDefaultState()); w.setBlockState(grj.add(dx, 0, dz), Blocks.WHEAT.getDefaultState()); }
        }
        BlockPos cas = c.add(7, 0, 7); edificio(w, cas, 6, 6); BlockPos cm1 = cas.add(-1, 0, 1), cm2 = cas.add(1, 0, 1); cama(w, cm1); cama(w, cm2);

        EntityReyNPC rey = new EntityReyNPC(w); rey.configurarFaccion(nom); rey.setPosition(c.getX() + 1.5, c.getY(), c.getZ() + 1.5); w.spawnEntity(rey);
        npc(w, grj.add(1, 0, 1), cm1, grj.add(1, -1, 1), EntityColono.Profesion.FARMER, col + "[" + nom + "] Granjero", new ItemStack(Items.IRON_HOE), ItemStack.EMPTY);
        npc(w, tal, cm2, mesa, EntityColono.Profesion.CRAFTEO, col + "[" + nom + "] Artesano", ItemStack.EMPTY, ItemStack.EMPTY);
        EntityColono tr = npc(w, tal.add(-1, 0, 0), cm1, tal, EntityColono.Profesion.TRADER, col + "[" + nom + "] Mercader", ItemStack.EMPTY, ItemStack.EMPTY); tr.setTipoTrader(1);
        for (int i = 0; i < 2; i++) {
            EntityColono gm = npc(w, c.add(-3 + i * 6, 0, -10), cm1, c, EntityColono.Profesion.GUARDIA, col + "[" + nom + "] Guardia", new ItemStack(Items.IRON_SWORD), new ItemStack(Items.SHIELD)); gm.setItemStackToSlot(EntityEquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            EntityColono ga = npc(w, c.add(-4 + i * 8, 0, -11), cm2, c, EntityColono.Profesion.GUARDIA, col + "[" + nom + "] Arquero", new ItemStack(Items.BOW), ItemStack.EMPTY); ga.inventarioExtra.addItem(new ItemStack(Items.ARROW, 64));
        }
    }
    private void edificio(World w, BlockPos c, int rx, int rz) {
        for (int dx = -rx/2; dx <= rx/2; dx++) for (int dz = -rz/2; dz <= rz/2; dz++) {
            w.setBlockState(c.add(dx, -1, dz), Blocks.PLANKS.getDefaultState()); w.setBlockState(c.add(dx, 3, dz), Blocks.PLANKS.getDefaultState());
            if (Math.abs(dx) == rx/2 || Math.abs(dz) == rz/2) for (int dy = 0; dy <= 2; dy++) w.setBlockState(c.add(dx, dy, dz), Blocks.LOG.getDefaultState());
        }
        BlockPos p = c.add(0, 0, -rz/2); w.setBlockState(p, Blocks.OAK_DOOR.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER)); w.setBlockState(p.up(), Blocks.OAK_DOOR.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER));
    }
    private void cama(World w, BlockPos p) { w.setBlockState(p, Blocks.BED.getDefaultState().withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT).withProperty(BlockBed.FACING, EnumFacing.SOUTH)); w.setBlockState(p.south(), Blocks.BED.getDefaultState().withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD).withProperty(BlockBed.FACING, EnumFacing.SOUTH)); }
    private EntityColono npc(World w, BlockPos pos, BlockPos cama, BlockPos trab, EntityColono.Profesion prof, String nom, ItemStack m, ItemStack off) {
        EntityColono c = new EntityColono(w); c.setPosition(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5); c.setCamaPos(cama); c.setTrabajoPos(trab); c.setProfesion(prof); c.setNombreColono(nom);
        if (!m.isEmpty()) c.setHeldItem(EnumHand.MAIN_HAND, m); if (!off.isEmpty()) c.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, off); w.spawnEntity(c); return c;
    }
}
