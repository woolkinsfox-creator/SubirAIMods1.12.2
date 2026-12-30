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
        return !obtenerMochilas(seg).isEmpty();
    }

    private static List<ItemStack> obtenerMochilas(EntitySeguidor seg) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (seg == null) return list;
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack st = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(st)) list.add(st);
        }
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

    public static ItemStack guardarEnMochila(EntitySeguidor seg, ItemStack stack) {
        if (seg == null || stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (ItemStack mochila : obtenerMochilas(seg)) {
            IItemHandler handler = mochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    restante = handler.insertItem(i, restante, false);
                    if (restante.isEmpty()) break;
                }
                sincronizarNBT(mochila, handler);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        return restante;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochila) {
        List<ItemStack> items = new ArrayList<ItemStack>();
        if (!esMochilaUseful(mochila)) return items;
        IItemHandler handler = mochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (!st.isEmpty()) items.add(st.copy());
            }
        }
        return items;
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        for (ItemStack mochila : obtenerMochilas(seg)) {
            IItemHandler handler = mochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                        ItemStack extraido = handler.extractItem(i, 1, false);
                        sincronizarNBT(mochila, handler);
                        if (!extraido.isEmpty()) return extraido;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        for (ItemStack mochila : obtenerMochilas(seg)) {
            IItemHandler handler = mochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (!st.isEmpty() && st.getItem() == net.minecraft.init.Items.BONE) {
                        ItemStack extraido = handler.extractItem(i, 1, false);
                        sincronizarNBT(mochila, handler);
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

    public static void extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        extraerHerramientaOArmaDeMochilas(seg, 0);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg, int tipo) {
        for (ItemStack mochila : obtenerMochilas(seg)) {
            IItemHandler handler = mochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (!st.isEmpty()) {
                        ItemStack extraido = handler.extractItem(i, st.getCount(), false);
                        sincronizarNBT(mochila, handler);
                        if (!extraido.isEmpty()) {
                            ItemStack sobra = seg.guardarEnMochila(extraido);
                            if (!sobra.isEmpty()) handler.insertItem(i, sobra, false);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void sincronizarNBT(ItemStack mochila, IItemHandler handler) {
        NBTTagCompound tag = mochila.hasTagCompound() ? mochila.getTagCompound() : new NBTTagCompound();
        NBTTagList lista = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                st.writeToNBT(itemTag);
                lista.appendTag(itemTag);
            }
        }
        tag.setTag("Inventory", lista);
        tag.setTag("Items", lista.copy());
        mochila.setTagCompound(tag);
    }
}
