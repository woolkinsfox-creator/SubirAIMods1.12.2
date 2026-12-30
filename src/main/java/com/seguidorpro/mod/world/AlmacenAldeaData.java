package com.seguidorpro.mod.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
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
    private static final String DATA_NAME = "ColonosPro_AlmacenData";
    private final List<BlockPos> cofresAlmacen = new ArrayList<>();
    private BlockPos centroAlmacen = null;

    public AlmacenAldeaData() { super(DATA_NAME); }
    public AlmacenAldeaData(String name) { super(name); }

    public static AlmacenAldeaData get(World world) {
        AlmacenAldeaData data = (AlmacenAldeaData) world.getMapStorage().getOrLoadData(AlmacenAldeaData.class, DATA_NAME);
        if (data == null) {
            data = new AlmacenAldeaData();
            world.getMapStorage().setData(DATA_NAME, data);
        }
        return data;
    }

    public boolean escanearYRegistrar(World world, BlockPos origen) {
        boolean tienePuerta = false;
        boolean alturaValida = false;
        List<BlockPos> encontrados = new ArrayList<>();

        for (int x = -6; x <= 6; x++) {
            for (int y = -2; y <= 3; y++) {
                for (int z = -6; z <= 6; z++) {
                    BlockPos p = origen.add(x, y, z);
                    IBlockState state = world.getBlockState(p);
                    if (state.getBlock() instanceof BlockDoor) tienePuerta = true;
                    if (state.getBlock() == Blocks.CHEST || state.getBlock() == Blocks.TRAPPED_CHEST) {
                        encontrados.add(p);
                        if (world.isAirBlock(p.up(1)) && world.isAirBlock(p.up(2))) alturaValida = true;
                    }
                }
            }
        }

        if (tienePuerta && alturaValida && !encontrados.isEmpty()) {
            this.cofresAlmacen.clear();
            this.cofresAlmacen.addAll(encontrados);
            this.centroAlmacen = origen;
            this.markDirty();
            return true;
        }
        return false;
    }

    public ItemStack depositarItem(World world, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (BlockPos pos : cofresAlmacen) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileEntityChest) {
                IItemHandler handler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler != null) {
                    restante = ItemHandlerHelper.insertItemStacked(handler, restante, false);
                    if (restante.isEmpty()) break;
                }
            }
        }
        return restante;
    }

    public ItemStack extraerItem(World world, Item itemBuscado, int cantidad) {
        for (BlockPos pos : cofresAlmacen) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileEntityChest) {
                IItemHandler handler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler != null) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack s = handler.getStackInSlot(i);
                        if (!s.isEmpty() && s.getItem() == itemBuscado) {
                            return handler.extractItem(i, cantidad, false);
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack extraerComida(World world) {
        for (BlockPos pos : cofresAlmacen) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileEntityChest) {
                IItemHandler handler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler != null) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack s = handler.getStackInSlot(i);
                        if (!s.isEmpty() && s.getItem() instanceof ItemFood) {
                            return handler.extractItem(i, 1, false);
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public List<BlockPos> getCofres() { return cofresAlmacen; }
    public BlockPos getCentro() { return centroAlmacen; }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        cofresAlmacen.clear();
        if (nbt.hasKey("Centro")) centroAlmacen = NBTUtil.getPosFromTag(nbt.getCompoundTag("Centro"));
        NBTTagList list = nbt.getTagList("Cofres", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) cofresAlmacen.add(NBTUtil.getPosFromTag(list.getCompoundTagAt(i)));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        if (centroAlmacen != null) nbt.setTag("Centro", NBTUtil.createPosTag(centroAlmacen));
        NBTTagList list = new NBTTagList();
        for (BlockPos p : cofresAlmacen) list.appendTag(NBTUtil.createPosTag(p));
        nbt.setTag("Cofres", list);
        return nbt;
    }
}
