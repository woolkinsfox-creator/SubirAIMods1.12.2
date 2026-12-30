package com.colonospro.mod.entity.ai;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.world.AlmacenAldeaData;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.IPlantable;

public class EntityAIFarmer extends EntityAIBase {
    private final EntityColono c; private BlockPos obj; private int accion = 0, cd = 0;
    public EntityAIFarmer(EntityColono c) { this.c = c; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (c.getProfesion() != EntityColono.Profesion.FARMER || !c.puedeTrabajar() || c.getTrabajoPos() == null) return false;
        if (!(c.getHeldItemMainhand().getItem() instanceof ItemHoe)) return false;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(c.world);
        if (tieneCosecha() && al.tieneAlmacen()) { BlockPos cf = al.getCofreMasCercano(new BlockPos(c)); if (cf != null) { obj = cf; accion = 1; return true; } }
        BlockPos tc = buscarCultivoDentroDeVallas(); if (tc != null) { obj = tc; accion = 0; return true; }
        if (hayTierraVacia() && !tieneSemillasPropias() && al.tieneAlmacen() && al.haySemillasEnAlmacen(c.world)) { BlockPos cf = al.getCofreMasCercano(new BlockPos(c)); if (cf != null) { obj = cf; accion = 2; return true; } }
        if (hayCultivoVerde() && !tienePolvoPropio() && al.tieneAlmacen() && al.hayHuesoOPolvo(c.world)) { BlockPos cf = al.getCofreMasCercano(new BlockPos(c)); if (cf != null) { obj = cf; accion = 3; return true; } }
        cd = 15; return false;
    }
    @Override public void updateTask() {
        if (obj == null) return;
        if (c.getDistanceSq(obj) > 5.5D || !c.puedeAlcanzarBloque(obj)) { c.getNavigator().tryMoveToXYZ(obj.getX() + 0.5, obj.getY() + 1.0, obj.getZ() + 0.5, 1.05D); return; }
        c.getNavigator().clearPath(); c.swingArm(EnumHand.MAIN_HAND);
        AlmacenAldeaData al = AlmacenAldeaData.get(c.world);
        if (accion == 1) {
            for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (!s.isEmpty() && !esSemilla(s) && !esPolvo(s)) c.inventarioExtra.setInventorySlotContents(i, al.depositarItem(c.world, s)); }
        } else if (accion == 2) { ItemStack sem = al.extraerSemillasCualquierMod(c.world, 16); if (!sem.isEmpty()) c.inventarioExtra.addItem(sem); }
        else if (accion == 3) { ItemStack polvo = al.extraerPolvoOHuesoConvertido(c.world); if (!polvo.isEmpty()) c.inventarioExtra.addItem(polvo); }
        else { trabajar(obj); }
        obj = null; cd = 8;
    }
    private boolean esSemilla(ItemStack s) { return !s.isEmpty() && (s.getItem() instanceof IPlantable || Block.getBlockFromItem(s.getItem()) instanceof IPlantable); }
    private boolean esPolvo(ItemStack s) { return !s.isEmpty() && s.getItem() == Items.DYE && s.getMetadata() == 15; }
    private IPlantable getPlantable(ItemStack s) { return s.getItem() instanceof IPlantable ? (IPlantable) s.getItem() : (IPlantable) Block.getBlockFromItem(s.getItem()); }
    private boolean tieneCosecha() { int t = 0; for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (!s.isEmpty() && !esSemilla(s) && !esPolvo(s)) t += s.getCount(); } return t >= 1; }
    private boolean tieneSemillasPropias() { for (int i = 0; i < 5; i++) if (esSemilla(c.inventarioExtra.getStackInSlot(i))) return true; return false; }
    private boolean tienePolvoPropio() { for (int i = 0; i < 5; i++) if (esPolvo(c.inventarioExtra.getStackInSlot(i))) return true; return false; }
    private boolean esLimiteValla(BlockPos p) { Block b1 = c.world.getBlockState(p).getBlock(); Block b2 = c.world.getBlockState(p.up()).getBlock(); return b1 instanceof BlockFence || b1 instanceof BlockFenceGate || b2 instanceof BlockFence || b2 instanceof BlockFenceGate || b1 instanceof BlockWall || b2 instanceof BlockWall; }
    private Set<BlockPos> zonaDentroDeVallas() {
        Set<BlockPos> v = new HashSet<>(); Queue<BlockPos> q = new ArrayDeque<>();
        BlockPos ini = c.getTrabajoPos(); if (esLimiteValla(ini)) return v;
        q.add(ini); v.add(ini);
        while (!q.isEmpty() && v.size() < 2500) {
            BlockPos a = q.poll();
            for (EnumFacing d : EnumFacing.HORIZONTALS) {
                BlockPos s = a.offset(d); if (v.contains(s) || esLimiteValla(s)) continue;
                Block b = c.world.getBlockState(s).getBlock();
                if (b == Blocks.DIRT || b == Blocks.GRASS || b instanceof BlockFarmland || c.world.getBlockState(s).getMaterial() == Material.WATER) { v.add(s); q.add(s); }
            }
        }
        return v;
    }
    private boolean hayAgua(BlockPos p) { for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (c.world.getBlockState(p.add(x, 0, z)).getMaterial() == Material.WATER) return true; return false; }
    private boolean hayTierraVacia() { for (BlockPos t : zonaDentroDeVallas()) if (c.world.getBlockState(t).getBlock() instanceof BlockFarmland && c.world.isAirBlock(t.up())) return true; return false; }
    private boolean hayCultivoVerde() { for (BlockPos t : zonaDentroDeVallas()) { BlockPos ar = t.up(); IBlockState st = c.world.getBlockState(ar); if (st.getBlock() instanceof IGrowable && !(st.getBlock() instanceof BlockTallGrass) && ((IGrowable)st.getBlock()).canGrow(c.world, ar, st, false)) return true; } return false; }
    private BlockPos buscarCultivoDentroDeVallas() {
        Set<BlockPos> z = zonaDentroDeVallas(); boolean sem = tieneSemillasPropias(), pol = tienePolvoPropio();
        for (BlockPos t : z) {
            Block b = c.world.getBlockState(t).getBlock(); BlockPos ar = t.up();
            if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar) && hayAgua(t)) return t;
            if (b instanceof BlockFarmland) {
                IBlockState st = c.world.getBlockState(ar);
                if (st.getBlock() instanceof BlockCrops && ((BlockCrops) st.getBlock()).isMaxAge(st)) return t;
                if (st.getBlock() instanceof IGrowable && !(st.getBlock() instanceof BlockTallGrass)) { if (!((IGrowable) st.getBlock()).canGrow(c.world, ar, st, false)) return t; if (pol) return t; }
                if (c.world.isAirBlock(ar) && sem) return t;
            }
        }
        return null;
    }
    private void trabajar(BlockPos t) {
        Block b = c.world.getBlockState(t).getBlock(); BlockPos ar = t.up();
        if ((b == Blocks.DIRT || b == Blocks.GRASS) && c.world.isAirBlock(ar)) { c.world.setBlockState(t, Blocks.FARMLAND.getDefaultState()); c.world.playSound(null, t, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F); c.ganarExperiencia(4); return; }
        IBlockState st = c.world.getBlockState(ar);
        if (!c.world.isAirBlock(ar)) {
            if (st.getBlock() instanceof IGrowable && ((IGrowable)st.getBlock()).canGrow(c.world, ar, st, false)) {
                for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (esPolvo(s)) { s.shrink(1); ((IGrowable)st.getBlock()).grow(c.world, c.world.rand, ar, st); c.world.playEvent(2005, ar, 0); c.ganarExperiencia(3); return; } }
            } else {
                NonNullList<ItemStack> dr = NonNullList.create(); st.getBlock().getDrops(dr, c.world, ar, st, c.getNivelFortuna()); c.world.destroyBlock(ar, false);
                for (ItemStack d : dr) c.inventarioExtra.addItem(d);
                c.ganarExperiencia(10);
            }
        } else {
            for (int i = 0; i < 5; i++) { ItemStack s = c.inventarioExtra.getStackInSlot(i); if (esSemilla(s)) { c.world.setBlockState(ar, getPlantable(s).getPlant(c.world, ar)); s.shrink(1); c.ganarExperiencia(5); return; } }
        }
    }
}
