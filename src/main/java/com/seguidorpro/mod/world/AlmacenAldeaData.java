package com.seguidorpro.mod.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockDoor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class AlmacenAldeaData extends WorldSavedData {
    private static final String NAME = "ColonosPro_AlmacenData";
    private final List<BlockPos> cofres = new ArrayList<>();
    private String civilizacion = "Sin Civilizacion";
    public AlmacenAldeaData() { super(NAME); }
    public AlmacenAldeaData(String n) { super(n); }
    public static AlmacenAldeaData get(World w) { AlmacenAldeaData d = (AlmacenAldeaData) w.getMapStorage().getOrLoadData(AlmacenAldeaData.class, NAME); if (d == null) { d = new AlmacenAldeaData(); w.getMapStorage().setData(NAME, d); } return d; }
    public void setCivilizacion(String n) { civilizacion = n; markDirty(); }
    public String getNombreCivilizacion() { return civilizacion; }
    public boolean escanearYRegistrar(World w, BlockPos o) {
        boolean puerta = false, alt = false;
        List<BlockPos> enc = new ArrayList<>();
        for (int x = -6; x <= 6; x++) for (int y = -2; y <= 3; y++) for (int z = -6; z <= 6; z++) {
            BlockPos p = o.add(x, y, z);
            if (w.getBlockState(p).getBlock() instanceof BlockDoor) puerta = true;
            if (w.getBlockState(p).getBlock() == Blocks.CHEST) { enc.add(p); if (w.isAirBlock(p.up(1)) && w.isAirBlock(p.up(2))) alt = true; }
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
    public ItemStack extraerComida(World w) {
        for (BlockPos p : cofres) { TileEntity te = w.getTileEntity(p); if (te instanceof TileEntityChest) { IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null); if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).getItem() instanceof ItemFood) return h.extractItem(i, 1, false); } }
        return ItemStack.EMPTY;
    }
    @Override public void readFromNBT(NBTTagCompound n) { cofres.clear(); civilizacion = n.getString("Civ"); NBTTagList l = n.getTagList("Cofres", Constants.NBT.TAG_COMPOUND); for (int i = 0; i < l.tagCount(); i++) cofres.add(NBTUtil.getPosFromTag(l.getCompoundTagAt(i))); }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound n) { n.setString("Civ", civilizacion); NBTTagList l = new NBTTagList(); for (BlockPos p : cofres) l.appendTag(NBTUtil.createPosTag(p)); n.setTag("Cofres", l); return n; }
}
