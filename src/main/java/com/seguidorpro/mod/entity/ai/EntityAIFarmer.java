package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class EntityAIFarmer extends EntityAIBase {
    private final EntityColono c;
    private BlockPos obj;
    private int cd = 0;
    public EntityAIFarmer(EntityColono c) { this.c = c; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (c.getProfesion() != EntityColono.Profesion.FARMER || !c.puedeTrabajar() || c.getTrabajoPos() == null || !(c.getHeldItemMainhand().getItem() instanceof ItemHoe)) return false;
        if (cd-- > 0) return false;
        obj = buscar();
        return obj != null;
    }
    @Override public void updateTask() {
        if (obj == null) return;
        if (c.getDistanceSq(obj) > 4.0D) c.getNavigator().tryMoveToXYZ(obj.getX() + 0.5, obj.getY() + 1, obj.getZ() + 0.5, 1.0D);
        else { c.getNavigator().clearPath(); c.swingArm(EnumHand.MAIN_HAND); trabajar(obj); obj = null; cd = 20; }
    }
    private List<BlockPos> cofres() { List<BlockPos> l = new ArrayList<>(); for (int x = -6; x <= 6; x++) for (int y = -1; y <= 2; y++) for (int z = -6; z <= 6; z++) { BlockPos p = c.getTrabajoPos().add(x, y, z); if (c.world.getBlockState(p).getBlock() == Blocks.CHEST) l.add(p); } return l; }
    private BlockPos buscar() {
        List<BlockPos> cs = cofres(); boolean sem = false;
        for (BlockPos p : cs) { TileEntity t = c.world.getTileEntity(p); if (t instanceof TileEntityChest) { IItemHandler h = t.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof IPlantable) sem = true; } }
        for (int x = -6; x <= 6; x++) for (int y = -1; y <= 1; y++) for (int z = -6; z <= 6; z++) {
            BlockPos t = c.getTrabajoPos().add(x, y, z);
            if (c.world.getBlockState(t).getBlock() instanceof BlockFarmland) {
                IBlockState st = c.world.getBlockState(t.up());
                if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) return t;
                if (c.world.isAirBlock(t.up()) && sem) return t;
            }
        }
        return null;
    }
    private void trabajar(BlockPos t) {
        BlockPos ar = t.up(); IBlockState st = c.world.getBlockState(ar); List<BlockPos> cs = cofres();
        if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) {
            NonNullList<ItemStack> dr = NonNullList.create(); st.getBlock().getDrops(dr, c.world, ar, st, c.getNivelFortuna()); c.world.destroyBlock(ar, false);
            for (ItemStack d : dr) for (BlockPos p : cs) { TileEntity te = c.world.getTileEntity(p); if (te instanceof TileEntityChest) d = ItemHandlerHelper.insertItemStacked(te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null), d, false); }
            c.ganarExperiencia(10);
        } else if (c.world.isAirBlock(ar)) {
            for (BlockPos p : cs) { TileEntity te = c.world.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof IPlantable) { ItemStack s = h.extractItem(i, 1, false); c.world.setBlockState(ar, ((IPlantable) s.getItem()).getPlant(c.world, ar)); c.ganarExperiencia(5); return; } } }
        }
    }
}
