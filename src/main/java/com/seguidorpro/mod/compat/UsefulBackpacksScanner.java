package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.init.Items;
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

    public static boolean tieneMochilaEnInventario(EntitySeguidor seguidor) {
        return !obtenerMochilas(seguidor).isEmpty();
    }

    private static List<ItemStack> obtenerMochilas(EntitySeguidor seguidor) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (seguidor == null) return list;
        for (int i = 0; i < seguidor.equipo.getSizeInventory(); i++) {
            ItemStack st = seguidor.equipo.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seguidor.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
        return list;
    }

    public static boolean esMochilaLlena(ItemStack mochilaStack) {
        if (!esMochilaUseful(mochilaStack)) return true;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return true;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (st.isEmpty() || st.getCount() < st.getMaxStackSize()) return false;
        }
        return true;
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seguidor, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (ItemStack mochilaStack : obtenerMochilas(seguidor)) {
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    restante = handler.insertItem(i, restante, false);
                    if (restante.isEmpty()) {
                        sincronizarNBTMochila(mochilaStack, handler);
                        return ItemStack.EMPTY;
                    }
                }
                sincronizarNBTMochila(mochilaStack, handler);
            }
        }
        return restante;
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seguidor, ItemStack stack) {
        return guardarEnMochilas(seguidor, stack);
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

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seguidor) {
        return extraerPorTipo(seguidor, 1);
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seguidor) {
        ItemStack hueso = extraerPorTipo(seguidor, 2);
        if (!hueso.isEmpty()) {
            ItemStack sobrante = seguidor.guardarEnMochila(hueso);
            if (!sobrante.isEmpty()) {
                seguidor.entityDropItem(sobrante, 0.2F);
            }
            return true;
        }
        return false;
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seguidor, int tipo) {
        ItemStack obj = extraerPorTipo(seguidor, tipo);
        if (!obj.isEmpty()) {
            ItemStack sobrante = seguidor.guardarEnMochila(obj);
            if (!sobrante.isEmpty()) {
                seguidor.entityDropItem(sobrante, 0.2F);
            }
            return true;
        }
        return false;
    }

    private static ItemStack extraerPorTipo(EntitySeguidor seguidor, int tipo) {
        for (ItemStack mochilaStack : obtenerMochilas(seguidor)) {
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (st.isEmpty()) continue;
                boolean coincide = false;
                if (tipo == 1 && st.getItem() instanceof ItemFood) coincide = true;
                else if (tipo == 2 && st.getItem() == Items.BONE) coincide = true;
                else if (tipo == 3 && (st.getItem() instanceof net.minecraft.item.ItemSword || st.getItem() instanceof net.minecraft.item.ItemShield)) coincide = true;
                else if (tipo == 4 && st.getItem() instanceof net.minecraft.item.ItemPickaxe) coincide = true;
                else if (tipo == 5 && st.getItem() instanceof net.minecraft.item.ItemAxe) coincide = true;
                else if (tipo == 6 && (st.getItem() instanceof net.minecraft.item.ItemBow || st.getItem() == Items.ARROW)) coincide = true;

                if (coincide) {
                    int cant = (tipo == 1 || tipo == 2) ? 1 : st.getCount();
                    ItemStack extraido = handler.extractItem(i, cant, false);
                    if (!extraido.isEmpty()) {
                        sincronizarNBTMochila(mochilaStack, handler);
                        return extraido;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void sincronizarNBTMochila(ItemStack mochilaStack, IItemHandler handler) {
        NBTTagCompound tag = mochilaStack.hasTagCompound() ? mochilaStack.getTagCompound() : new NBTTagCompound();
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
        mochilaStack.setTagCompound(tag);
    }
}
