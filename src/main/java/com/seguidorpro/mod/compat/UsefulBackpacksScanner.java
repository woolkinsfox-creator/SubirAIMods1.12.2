package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class UsefulBackpacksScanner {

    public static boolean isUsefulBackpacksLoaded() {
        return Loader.isModLoaded("usefulbackpacks");
    }

    public static boolean esMochila(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String reg = stack.getItem().getRegistryName() != null ? stack.getItem().getRegistryName().toString().toLowerCase() : "";
        if (reg.contains("usefulbackpacks") || reg.contains("backpack")) return true;
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilas(EntitySeguidor s) {
        for (int i = 0; i < s.baublesInv.getSizeInventory(); i++) {
            if (esMochila(s.baublesInv.getStackInSlot(i))) return true;
        }
        if (esMochila(s.equipo.getStackInSlot(5))) return true;
        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            if (esMochila(s.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor s, ItemStack stack) {
        ItemStack rem = stack.copy();
        for (int i = 0; i < s.baublesInv.getSizeInventory() && !rem.isEmpty(); i++) {
            ItemStack b = s.baublesInv.getStackInSlot(i);
            if (esMochila(b)) rem = insertarEnItemMochila(b, rem);
        }
        ItemStack off = s.equipo.getStackInSlot(5);
        if (!rem.isEmpty() && esMochila(off)) rem = insertarEnItemMochila(off, rem);

        for (int i = 0; i < s.mochila.getSizeInventory() && !rem.isEmpty(); i++) {
            ItemStack b = s.mochila.getStackInSlot(i);
            if (esMochila(b)) rem = insertarEnItemMochila(b, rem);
        }
        return rem;
    }

    private static ItemStack insertarEnItemMochila(ItemStack backpack, ItemStack stack) {
        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                ItemStack rem = stack.copy();
                for (int slot = 0; slot < handler.getSlots() && !rem.isEmpty(); slot++) {
                    rem = handler.insertItem(slot, rem, false);
                }
                sincronizarNBTDesdeHandler(backpack, handler);
                return rem;
            }
        }
        return stack;
    }

    private static void sincronizarNBTDesdeHandler(ItemStack backpack, IItemHandler handler) {
        NBTTagCompound root = backpack.hasTagCompound() ? backpack.getTagCompound() : new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                st.writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        root.setTag("Inventory", list);
        root.setTag("Items", list.copy());
        backpack.setTagCompound(root);
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor s) {
        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack b = s.mochila.getStackInSlot(i);
            if (esMochila(b) && b.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
                IItemHandler h = b.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (h != null) {
                    for (int slot = 0; slot < h.getSlots(); slot++) {
                        ItemStack st = h.getStackInSlot(slot);
                        if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                            ItemStack ex = h.extractItem(slot, 1, false);
                            sincronizarNBTDesdeHandler(b, h);
                            return ex;
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static void extraerHerramientasSiFaltan(EntitySeguidor s) {
    }
}
