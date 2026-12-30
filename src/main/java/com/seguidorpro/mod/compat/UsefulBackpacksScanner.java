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
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null) {
            String dom = reg.getResourceDomain().toLowerCase();
            String path = reg.getResourcePath().toLowerCase();
            if (dom.contains("usefulbackpacks") || path.contains("backpack") || path.contains("mochila")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seg) {
        if (seg == null) return false;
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
        if (seg == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            restante = intentarInsertarEnMochila(seg.baublesInv.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            restante = intentarInsertarEnMochila(seg.equipo.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            restante = intentarInsertarEnMochila(seg.mochila.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }
        return restante;
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        return guardarEnMochila(seg, stack);
    }

    private static ItemStack intentarInsertarEnMochila(ItemStack mochilaStack, ItemStack itemAInsertar) {
        if (!esMochilaUseful(mochilaStack) || itemAInsertar.isEmpty()) return itemAInsertar;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return itemAInsertar;
        ItemStack rem = itemAInsertar.copy();
        for (int s = 0; s < handler.getSlots(); s++) {
            rem = handler.insertItem(s, rem, false);
            if (rem.isEmpty()) break;
        }
        sincronizarNBTDesdeHandler(mochilaStack, handler);
        return rem;
    }

    public static boolean esMochilaLlena(ItemStack mochilaStack) {
        if (!esMochilaUseful(mochilaStack)) return true;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return true;
        for (int s = 0; s < handler.getSlots(); s++) {
            ItemStack st = handler.getStackInSlot(s);
            if (st.isEmpty() || st.getCount() < st.getMaxStackSize()) return false;
        }
        return true;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochilaStack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(mochilaStack)) return lista;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return lista;
        for (int s = 0; s < handler.getSlots(); s++) {
            ItemStack st = handler.getStackInSlot(s);
            if (!st.isEmpty()) lista.add(st.copy());
        }
        return lista;
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static boolean extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 0);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 2);
    }

    private static boolean extraerPorCondicion(EntitySeguidor seg, int tipo) {
        if (seg == null) return false;
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            if (extraerDeUnStack(seg, seg.baublesInv.getStackInSlot(i), tipo)) return true;
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            if (extraerDeUnStack(seg, seg.equipo.getStackInSlot(i), tipo)) return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (extraerDeUnStack(seg, seg.mochila.getStackInSlot(i), tipo)) return true;
        }
        return false;
    }

    private static boolean extraerDeUnStack(EntitySeguidor seg, ItemStack mochilaStack, int tipo) {
        if (!esMochilaUseful(mochilaStack)) return false;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return false;
        for (int s = 0; s < handler.getSlots(); s++) {
            ItemStack cand = handler.getStackInSlot(s);
            if (cand.isEmpty()) continue;
            boolean ok = false;
            if (tipo == 0 && cand.getItem() instanceof ItemFood) ok = true;
            else if (tipo == 1 && cand.getItem() == net.minecraft.init.Items.BONE) ok = true;
            else if (tipo == 2 && (cand.getItem() instanceof net.minecraft.item.ItemSword
                    || cand.getItem() instanceof net.minecraft.item.ItemTool
                    || cand.getItem() instanceof net.minecraft.item.ItemBow
                    || cand.getItem() instanceof net.minecraft.item.ItemShield
                    || cand.getItem() instanceof net.minecraft.item.ItemArrow)) ok = true;
            if (ok) {
                ItemStack ext = handler.extractItem(s, tipo == 2 ? 1 : cand.getCount(), false);
                sincronizarNBTDesdeHandler(mochilaStack, handler);
                ItemStack rem = seg.guardarEnMochila(ext);
                return rem.isEmpty();
            }
        }
        return false;
    }

    private static void sincronizarNBTDesdeHandler(ItemStack itemStack, IItemHandler handler) {
        NBTTagCompound root = itemStack.hasTagCompound() ? itemStack.getTagCompound() : new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        for (int s = 0; s < handler.getSlots(); s++) {
            ItemStack st = handler.getStackInSlot(s);
            if (!st.isEmpty()) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) s);
                st.writeToNBT(tag);
                items.appendTag(tag);
            }
        }
        root.setTag("Inventory", items);
        root.setTag("Items", items.copy());
        itemStack.setTagCompound(root);
    }
}
