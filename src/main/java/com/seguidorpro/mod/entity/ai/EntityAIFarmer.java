package com.seguidorpro.mod.entity.ai;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.tileentity.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.items.*;

public class EntityAIFarmer extends EntityAIBase {
    private final EntityColono c; private BlockPos obj; private int accion = 0, cd = 0;
    public EntityAIFarmer(EntityColono c) { this.c = c; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (c.getProfesion() != EntityColono.Profesion.FARMER || !c.puedeTrabajar() || c.getTrabajoPos() == null) return false;
        if (!(c.getHeldItemMainhand().getItem() instanceof ItemHoe)) return false;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(c.world);
        if (tieneCosecha() && al.tieneAlmacen()) { BlockPos cf = al.getCofreMasCercano(new BlockPos(c)); if (cf != null) { obj = cf; accion = 1; return true; } }
        BlockPos tc = buscarCultivo(); if (tc != null) { obj = tc; accion = 0; return true; }
        if (hayTierraVacia() && !tieneSemillasPropias() && al.tieneAlmacen() && al.haySemillasEnAlmacen(c.world)) { BlockPos cf = al.getCofreMasCercano(new BlockPos(c)); if (cf != null) { obj = cf; accion = 2; return true; } }
        cd = 15; return false;
    }
    @Override public void updateTask() {
        if (obj == null) return;
        if (c.getDistanceSq(obj) > 5.0D) { c.getNavigator().tryMoveToXYZ(obj.getX() + 0.5, obj.getY() + 0.5, obj.getZ() + 0.5, 1.05D); return; }
        c.getNavigator().clearPath(); c.swingArm(EnumHand.MAIN_HAND);
        AlmacenAldeaData al = AlmacenAldeaData.get(c.world);
        if (accion == 1) {
            for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (!s.isEmpty() && !(s.getItem() instanceof IPlantable)) c.inventarioExtra.setInventorySlotContents(i, al.depositarItem(c.world, s)); }
        } else if (accion == 2) {
            ItemStack sem = al.extraerSemillas(c.world, 16); if (!sem.isEmpty()) c.inventarioExtra.addItem(sem);
        } else { trabajar(obj); }
        obj = null; cd = 10;
    }
    private boolean tieneCosecha() { int t = 0; for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (!s.isEmpty() && !(s.getItem() instanceof IPlantable)) t += s.getCount(); } return t >= 4; }
    private boolean tieneSemillasPropias() { for (int i = 0; i < 5; i++) if (c.inventarioExtra.getStackInSlot(i).getItem() instanceof IPlantable) return true; return false; }
    private Set<BlockPos> zona() {
        Set<BlockPos> v = new HashSet<>(); Queue<BlockPos> q = new ArrayDeque<>(); q.add(c.getTrabajoPos()); v.add(c.getTrabajoPos());
        while (!q.isEmpty() && v.size() < 4000) {
            BlockPos a = q.poll();
            for (EnumFacing d : EnumFacing.HORIZONTALS) for (int dy = -1; dy <= 1; dy++) {
                BlockPos s = a.offset(d).up(dy); if (v.contains(s)) continue;
                Block b = c.world.getBlockState(s).getBlock();
                if (b == Blocks.DIRT || b == Blocks.GRASS || b instanceof BlockFarmland || c.world.getBlockState(s).getMaterial() == Material.WATER || c.world.getTileEntity(s) instanceof TileEntityChest) { v.add(s); q.add(s); }
            }
        }
        return v;
    }
    private boolean hayAgua(BlockPos p) { for (int x = -4; x <= 4; x++) for (int y = -1; y <= 1; y++) for (int z = -4; z <= 4; z++) if (c.world.getBlockState(p.add(x, y, z)).getMaterial() == Material.WATER) return true; return false; }
    private boolean hayTierraVacia() { for (BlockPos t : zona()) if (c.world.getBlockState(t).getBlock() instanceof BlockFarmland && c.world.isAirBlock(t.up())) return true; return false; }
    private BlockPos buscarCultivo() {
        Set<BlockPos> z = zona(); boolean sem = tieneSemillasPropias();
        for (BlockPos t : z) {
            Block b = c.world.getBlockState(t).getBlock(); BlockPos ar = t.up();
            if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar) && hayAgua(t)) return t;
            if (b instanceof BlockFarmland) { IBlockState st = c.world.getBlockState(ar); if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) return t; if (c.world.isAirBlock(ar) && sem) return t; }
        }
        return null;
    }
    private void trabajar(BlockPos t) {
        Block b = c.world.getBlockState(t).getBlock(); BlockPos ar = t.up();
        if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar)) { c.world.setBlockState(t, Blocks.FARMLAND.getDefaultState()); c.world.playSound(null, t, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F); c.ganarExperiencia(4); return; }
        IBlockState st = c.world.getBlockState(ar);
        if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) {
            NonNullList<ItemStack> dr = NonNullList.create(); st.getBlock().getDrops(dr, c.world, ar, st, c.getNivelFortuna()); c.world.destroyBlock(ar, false);
            for (ItemStack d : dr) c.inventarioExtra.addItem(d);
            c.ganarExperiencia(10);
        } else if (c.world.isAirBlock(ar)) {
            for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (!s.isEmpty() && s.getItem() instanceof IPlantable) { c.world.setBlockState(ar, ((IPlantable) s.getItem()).getPlant(c.world, ar)); s.shrink(1); c.ganarExperiencia(5); return; } }
        }
    }
}
