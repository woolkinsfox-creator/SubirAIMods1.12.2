package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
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

    @Override
    public boolean shouldExecute() {
        if (c.getProfesion() != EntityColono.Profesion.FARMER || !c.puedeTrabajar() || c.getTrabajoPos() == null) return false;
        if (!(c.getHeldItemMainhand().getItem() instanceof ItemHoe)) return false;
        if (cd-- > 0) return false;
        obj = buscarEnTodoElSembrado();
        return obj != null;
    }

    @Override
    public void updateTask() {
        if (obj == null) return;
        if (c.getDistanceSq(obj) > 4.5D) {
            c.getNavigator().tryMoveToXYZ(obj.getX() + 0.5, obj.getY() + 1, obj.getZ() + 0.5, 1.0D);
        } else {
            c.getNavigator().clearPath();
            c.getLookHelper().setLookPosition(obj.getX() + 0.5, obj.getY() + 0.5, obj.getZ() + 0.5, 10.0F, 10.0F);
            c.swingArm(EnumHand.MAIN_HAND);
            trabajar(obj);
            obj = null;
            cd = 12;
        }
    }

    private Set<BlockPos> obtenerBloquesSembrado() {
        Set<BlockPos> visitados = new HashSet<>();
        Queue<BlockPos> cola = new ArrayDeque<>();
        BlockPos inicio = c.getTrabajoPos();
        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty() && visitados.size() < 4000) {
            BlockPos actual = cola.poll();
            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos sig = actual.offset(dir);
                if (visitados.contains(sig)) continue;
                Block bs = c.world.getBlockState(sig).getBlock();
                boolean esParte = bs == Blocks.DIRT || bs == Blocks.GRASS || bs instanceof BlockFarmland || c.world.getBlockState(sig).getMaterial() == Material.WATER || c.world.getTileEntity(sig) instanceof TileEntityChest || c.world.getTileEntity(sig.up()) instanceof TileEntityChest;
                if (esParte) {
                    visitados.add(sig);
                    cola.add(sig);
                }
            }
        }
        return visitados;
    }

    private List<BlockPos> cofres(Set<BlockPos> zona) {
        List<BlockPos> l = new ArrayList<>();
        for (BlockPos p : zona) {
            if (c.world.getTileEntity(p) instanceof TileEntityChest) l.add(p);
            if (c.world.getTileEntity(p.up()) instanceof TileEntityChest) l.add(p.up());
        }
        return l;
    }

    private boolean tieneAguaCerca(BlockPos pos) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            if (c.world.getBlockState(pos.add(x, 0, z)).getMaterial() == Material.WATER) return true;
        }
        return false;
    }

    private BlockPos buscarEnTodoElSembrado() {
        Set<BlockPos> zona = obtenerBloquesSembrado();
        List<BlockPos> cs = cofres(zona);
        boolean sem = false;
        for (BlockPos p : cs) {
            TileEntity t = c.world.getTileEntity(p);
            if (t instanceof TileEntityChest) {
                IItemHandler h = t.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof IPlantable) sem = true;
            }
        }

        for (BlockPos t : zona) {
            Block b = c.world.getBlockState(t).getBlock();
            BlockPos ar = t.up();
            if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar) && tieneAguaCerca(t)) return t;
            if (b instanceof BlockFarmland) {
                IBlockState st = c.world.getBlockState(ar);
                if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) return t;
                if (c.world.isAirBlock(ar) && sem) return t;
            }
        }
        return null;
    }

    private void trabajar(BlockPos t) {
        Block b = c.world.getBlockState(t).getBlock();
        BlockPos ar = t.up();
        if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar)) {
            c.world.setBlockState(t, Blocks.FARMLAND.getDefaultState());
            c.world.playSound(null, t, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            c.ganarExperiencia(4);
            return;
        }

        IBlockState st = c.world.getBlockState(ar);
        List<BlockPos> cs = cofres(obtenerBloquesSembrado());

        if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) {
            NonNullList<ItemStack> dr = NonNullList.create();
            st.getBlock().getDrops(dr, c.world, ar, st, c.getNivelFortuna());
            c.world.destroyBlock(ar, false);
            for (ItemStack d : dr) {
                for (BlockPos p : cs) {
                    TileEntity te = c.world.getTileEntity(p);
                    if (te instanceof TileEntityChest) d = ItemHandlerHelper.insertItemStacked(te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null), d, false);
                }
            }
            c.ganarExperiencia(10);
        } else if (c.world.isAirBlock(ar)) {
            for (BlockPos p : cs) {
                TileEntity te = c.world.getTileEntity(p);
                if (te instanceof TileEntityChest) {
                    IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                    if (h != null) {
                        for (int i = 0; i < h.getSlots(); i++) {
                            if (h.getStackInSlot(i).getItem() instanceof IPlantable) {
                                ItemStack s = h.extractItem(i, 1, false);
                                c.world.setBlockState(ar, ((IPlantable) s.getItem()).getPlant(c.world, ar));
                                c.ganarExperiencia(5);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}
