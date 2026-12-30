package com.seguidorpro.mod.world;
import java.util.*;
import net.minecraft.block.BlockDoor;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.tileentity.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.items.*;

public class AlmacenAldeaData extends WorldSavedData {
    private static final String NAME = "ColonosPro_AlmacenData";
    private final List<BlockPos> cofres = new ArrayList<>();
    private String civilizacion = "Sin Civilizacion";
    public AlmacenAldeaData() { super(NAME); }
    public AlmacenAldeaData(String n) { super(n); }
    public static AlmacenAldeaData get(World w) {
        AlmacenAldeaData d = (AlmacenAldeaData) w.getMapStorage().getOrLoadData(AlmacenAldeaData.class, NAME);
        if (d == null) { d = new AlmacenAldeaData(); w.getMapStorage().setData(NAME, d); }
        return d;
    }
    public void setCivilizacion(String n) { civilizacion = n; markDirty(); }
    public String getNombreCivilizacion() { return civilizacion; }
    public boolean tieneAlmacen() { return !cofres.isEmpty(); }
    public BlockPos getCofreMasCercano(BlockPos desde) {
        BlockPos mejor = null; double distMin = Double.MAX_VALUE;
        for (BlockPos p : cofres) { double d = p.distanceSq(desde); if (d < distMin) { distMin = d; mejor = p; } }
        return mejor;
    }
    public boolean escanearYRegistrar(World w, BlockPos inicio) {
        boolean puerta = false, alt = false; List<BlockPos> enc = new ArrayList<>();
        Set<BlockPos> visitados = new HashSet<>(); Queue<BlockPos> cola = new ArrayDeque<>();
        cola.add(inicio); visitados.add(inicio);
        while (!cola.isEmpty() && visitados.size() < 4000) {
            BlockPos actual = cola.poll();
            for (int dy = -1; dy <= 3; dy++) {
                BlockPos p = actual.up(dy);
                if (w.getBlockState(p).getBlock() instanceof BlockDoor) puerta = true;
                if (w.getBlockState(p).getBlock() == Blocks.CHEST || w.getBlockState(p).getBlock() == Blocks.TRAPPED_CHEST) {
                    if (!enc.contains(p)) enc.add(p);
                    if (w.isAirBlock(p.up(1)) && w.isAirBlock(p.up(2))) alt = true;
                }
            }
            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos sig = actual.offset(dir);
                if (!visitados.contains(sig)) {
                    boolean tr = !w.getBlockState(sig).isFullCube() || w.getBlockState(sig).getBlock() instanceof BlockDoor || w.getTileEntity(sig) instanceof TileEntityChest;
                    if (tr) { visitados.add(sig); cola.add(sig); }
                }
            }
        }
        if (puerta && alt && !enc.isEmpty()) { cofres.clear(); cofres.addAll(enc); markDirty(); return true; }
        return false;
    }
    public ItemStack depositarItem(World w, ItemStack s) {
        ItemStack r = s.copy();
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) { r = ItemHandlerHelper.insertItemStacked(h, r, false); if (r.isEmpty()) break; } } }
        return r;
    }
    public ItemStack extraerItem(World w, Item it, int c) {
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() == it) return h.extractItem(i, c, false); } }
        return ItemStack.EMPTY;
    }
    public ItemStack extraerSemillas(World w, int c) {
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof IPlantable) return h.extractItem(i, c, false); } }
        return ItemStack.EMPTY;
    }
    public boolean haySemillasEnAlmacen(World w) {
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof IPlantable) return true; } }
        return false;
    }
    public ItemStack extraerComida(World w) {
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof ItemFood) return h.extractItem(i, 1, false); } }
        return ItemStack.EMPTY;
    }
    @Override public void readFromNBT(NBTTagCompound n) { cofres.clear(); civilizacion = n.getString("Civ"); NBTTagList l = n.getTagList("Cofres", Constants.NBT.TAG_COMPOUND); for (int i = 0; i < l.tagCount(); i++) cofres.add(NBTUtil.getPosFromTag(l.getCompoundTagAt(i))); }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound n) { n.setString("Civ", civilizacion); NBTTagList l = new NBTTagList(); for (BlockPos p : cofres) l.appendTag(NBTUtil.createPosTag(p)); n.setTag("Cofres", l); return n; }
}
