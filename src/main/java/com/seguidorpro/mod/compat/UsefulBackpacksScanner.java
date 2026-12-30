package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public class UsefulBackpacksScanner {

    public static boolean esMochilaUseful(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null && (reg.getNamespace().equals("usefulbackpacks") || reg.getPath().contains("backpack"))) {
            return true;
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seg) {
        if (esMochilaUseful(seg.equipo.getStackInSlot(5))) return true;
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.baublesInv.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seg, ItemStack stack) {
        ItemStack restante = stack.copy();
        for (ItemStack bp : obtenerMochilas(seg)) {
            if (restante.isEmpty()) break;
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                restante = ItemHandlerHelper.insertItemStacked(handler, restante, false);
                sincronizarNBT(bp, handler);
            }
        }
        return restante;
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        for (ItemStack bp : obtenerMochilas(seg)) {
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int s = 0; s < handler.getSlots(); s++) {
                    ItemStack st = handler.getStackInSlot(s);
                    if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                        ItemStack extraido = handler.extractItem(s, 1, false);
                        if (!extraido.isEmpty()) {
                            sincronizarNBT(bp, handler);
                            return extraido;
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack bp) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(bp)) return lista;
        IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (!st.isEmpty()) lista.add(st);
            }
        }
        return lista;
    }

    private static List<ItemStack> obtenerMochilas(EntitySeguidor seg) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (esMochilaUseful(seg.equipo.getStackInSlot(5))) list.add(seg.equipo.getStackInSlot(5));
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        return list;
    }

    private static void sincronizarNBT(ItemStack bp, IItemHandler handler) {
        NBTTagCompound tag = bp.hasTagCompound() ? bp.getTagCompound() : new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound slotTag = new NBTTagCompound();
                slotTag.setByte("Slot", (byte) i);
                st.writeToNBT(slotTag);
                items.appendTag(slotTag);
            }
        }
        tag.setTag("Inventory", items);
        tag.setTag("Items", items.copy());
        bp.setTagCompound(tag);
    }
}
