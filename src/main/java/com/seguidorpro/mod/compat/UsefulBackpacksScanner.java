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
            if (reg.getResourceDomain().equals("usefulbackpacks") || reg.getResourcePath().contains("backpack")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seg) {
        if (seg == null) return false;
        if (esMochilaUseful(seg.equipo.getStackInSlot(4))) return true;
        if (esMochilaUseful(seg.equipo.getStackInSlot(5))) return true;
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.baublesInv.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (esMochilaUseful(seg.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        return guardarEnMochila(seg, stack);
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seg, ItemStack stack) {
        if (seg == null || stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (ItemStack mochilaStack : obtenerMochilas(seg)) {
            if (mochilaStack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
                IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler != null) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        restante = handler.insertItem(i, restante, false);
                        if (restante.isEmpty()) {
                            sincronizarNBTDesdeHandler(mochilaStack, handler);
                            return ItemStack.EMPTY;
                        }
                    }
                    sincronizarNBTDesdeHandler(mochilaStack, handler);
                }
            }
        }
        return restante;
    }

    public static boolean esMochilaLlena(ItemStack mochilaStack) {
        if (!esMochilaUseful(mochilaStack)) return true;
        if (mochilaStack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) return true;
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (st.isEmpty() || st.getCount() < st.getMaxStackSize()) return false;
            }
            return true;
        }
        return false;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochilaStack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(mochilaStack)) return lista;
        if (mochilaStack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (!st.isEmpty()) lista.add(st.copy());
                }
            }
        }
        return lista;
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 0);
    }

    public static boolean extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 2);
    }

    private static boolean extraerPorCondicion(EntitySeguidor seg, int tipo) {
        if (seg == null) return false;
        for (ItemStack mochilaStack : obtenerMochilas(seg)) {
            if (mochilaStack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
                IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler == null) continue;
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (st.isEmpty()) continue;
                    boolean coincide = false;
                    if (tipo == 0 && st.getItem() == net.minecraft.init.Items.BONE) coincide = true;
                    else if (tipo == 1 && st.getItem() instanceof ItemFood) coincide = true;
                    else if (tipo == 2 && (st.getItem() instanceof net.minecraft.item.ItemSword
                            || st.getItem() instanceof net.minecraft.item.ItemTool
                            || st.getItem() instanceof net.minecraft.item.ItemBow
                            || st.getItem() instanceof net.minecraft.item.ItemShield
                            || st.getItem() instanceof net.minecraft.item.ItemArmor)) coincide = true;

                    if (coincide) {
                        ItemStack extraido = handler.extractItem(i, tipo == 2 ? 1 : st.getCount(), false);
                        sincronizarNBTDesdeHandler(mochilaStack, handler);
                        if (!extraido.isEmpty()) {
                            seg.guardarEnMochila(extraido);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static List<ItemStack> obtenerMochilas(EntitySeguidor seg) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (esMochilaUseful(seg.equipo.getStackInSlot(4))) list.add(seg.equipo.getStackInSlot(4));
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

    private static void sincronizarNBTDesdeHandler(ItemStack stack, IItemHandler handler) {
        NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                st.writeToNBT(itemTag);
                items.appendTag(itemTag);
            }
        }
        tag.setTag("Inventory", items);
        tag.setTag("Items", items.copy());
        stack.setTagCompound(tag);
    }
}
