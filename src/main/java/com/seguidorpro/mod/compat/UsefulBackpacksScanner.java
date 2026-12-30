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
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.List;

public class UsefulBackpacksScanner {

    public static boolean esMochilaUseful(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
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
        return guardarEnMochilasUseful(seg, stack);
    }

    public static ItemStack guardarEnMochilasUseful(EntitySeguidor seg, ItemStack stack) {
        if (seg == null || stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        for (ItemStack bp : obtenerMochilas(seg)) {
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    restante = handler.insertItem(i, restante, false);
                    if (restante.isEmpty()) break;
                }
                sincronizarNBTDesdeHandler(bp, handler);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        return restante;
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

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static ItemStack extraerHuesosDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 0);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        ItemStack extraido = extraerPorCondicion(seg, 2);
        return !extraido.isEmpty();
    }

    private static ItemStack extraerPorCondicion(EntitySeguidor seg, int tipo) {
        for (ItemStack bp : obtenerMochilas(seg)) {
            IItemHandler handler = bp.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack cand = handler.getStackInSlot(i);
                if (cand.isEmpty()) continue;
                boolean coincide = false;
                if (tipo == 0 && cand.getItem() == Items.BONE) coincide = true;
                else if (tipo == 1 && cand.getItem() instanceof ItemFood) coincide = true;
                else if (tipo == 2 && (cand.getItem() instanceof net.minecraft.item.ItemSword
                        || cand.getItem() instanceof net.minecraft.item.ItemPickaxe
                        || cand.getItem() instanceof net.minecraft.item.ItemAxe
                        || cand.getItem() instanceof net.minecraft.item.ItemShield
                        || cand.getItem() instanceof net.minecraft.item.ItemBow
                        || cand.getItem() == Items.ARROW)) coincide = true;

                if (coincide) {
                    ItemStack sacado = handler.extractItem(i, 1, false);
                    if (!sacado.isEmpty()) {
                        sincronizarNBTDesdeHandler(bp, handler);
                        if (tipo == 2) {
                            for (int m = 0; m < seg.mochila.getSizeInventory(); m++) {
                                if (seg.mochila.getStackInSlot(m).isEmpty()) {
                                    seg.mochila.setInventorySlotContents(m, sacado);
                                    return sacado;
                                }
                            }
                        }
                        return sacado;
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

    private static void sincronizarNBTDesdeHandler(ItemStack stack, IItemHandler handler) {
        NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                st.writeToNBT(itemTag);
                list.appendTag(itemTag);
            }
        }
        tag.setTag("Inventory", list);
        tag.setTag("Items", list.copy());
        stack.setTagCompound(tag);
    }
}
