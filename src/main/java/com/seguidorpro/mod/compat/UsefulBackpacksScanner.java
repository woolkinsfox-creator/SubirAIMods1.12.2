package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

public class UsefulBackpacksScanner {

    public static boolean esMochilaUseful(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null) {
            String dom = reg.getResourceDomain().toLowerCase();
            String path = reg.getResourcePath().toLowerCase();
            if (dom.equals("usefulbackpacks") || path.contains("backpack") || path.contains("mochila")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seg) {
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.baublesInv.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.equipo.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seg, ItemStack stack) {
        return guardarEnMochilas(seg, stack);
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        for (ItemStack bp : obtenerMochilas(seg)) {
            if (restante.isEmpty()) break;
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    restante = handler.insertItem(i, restante, false);
                    if (restante.isEmpty()) break;
                }
                sincronizarNBTDesdeHandler(bp, handler);
            }
        }
        return restante;
    }

    public static boolean esMochilaLlena(EntitySeguidor seg) {
        List<ItemStack> mochilas = obtenerMochilas(seg);
        if (mochilas.isEmpty()) return true;
        for (ItemStack bp : mochilas) {
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (st.isEmpty() || st.getCount() < st.getMaxStackSize()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochilaStack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(mochilaStack)) return lista;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (!st.isEmpty()) lista.add(st.copy());
            }
        }
        return lista;
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        ItemStack res = extraerPorCondicion(seg, 0);
        return !res.isEmpty();
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static ItemStack extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 2);
    }

    public static ItemStack extraerHerramientaOArmaDeMochilas(EntitySeguidor seg, int tipo) {
        return extraerPorCondicion(seg, tipo + 2);
    }

    private static ItemStack extraerPorCondicion(EntitySeguidor seg, int modo) {
        for (ItemStack bp : obtenerMochilas(seg)) {
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (st.isEmpty()) continue;
                boolean coincide = false;
                if (modo == 0) {
                    coincide = (st.getItem() == net.minecraft.init.Items.BONE);
                } else if (modo == 1) {
                    coincide = (st.getItem() instanceof ItemFood);
                } else {
                    coincide = !(st.getItem() instanceof ItemFood);
                }
                if (coincide) {
                    int sacar = (modo == 0 || modo == 1) ? 1 : st.getCount();
                    ItemStack extraido = handler.extractItem(i, sacar, false);
                    if (!extraido.isEmpty()) {
                        sincronizarNBTDesdeHandler(bp, handler);
                        return extraido;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> obtenerMochilas(EntitySeguidor seg) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack st = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        return list;
    }

    private static void sincronizarNBTDesdeHandler(ItemStack bp, IItemHandler handler) {
        NBTTagCompound tag = bp.hasTagCompound() ? bp.getTagCompound() : new NBTTagCompound();
        NBTTagList itemsList = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                st.writeToNBT(itemTag);
                itemsList.appendTag(itemTag);
            }
        }
        tag.setTag("Inventory", itemsList);
        tag.setTag("Items", itemsList.copy());
        bp.setTagCompound(tag);
    }
}
