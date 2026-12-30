package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class UsefulBackpacksScanner {

    public static boolean esMochila(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null && reg.getNamespace().equals("usefulbackpacks") && reg.getPath().contains("backpack")) {
            return true;
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)
                && reg != null && reg.getPath().toLowerCase().contains("backpack");
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seg) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (esMochila(seg.mochila.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            if (esMochila(seg.baublesInv.getStackInSlot(i))) return true;
        }
        return esMochila(seg.equipo.getStackInSlot(5));
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        for (int i = 0; i < seg.baublesInv.getSizeInventory() && !restante.isEmpty(); i++) {
            restante = insertarEnItemMochila(seg.baublesInv.getStackInSlot(i), restante);
        }
        if (!restante.isEmpty()) {
            restante = insertarEnItemMochila(seg.equipo.getStackInSlot(5), restante);
        }
        for (int i = 0; i < seg.mochila.getSizeInventory() && !restante.isEmpty(); i++) {
            restante = insertarEnItemMochila(seg.mochila.getStackInSlot(i), restante);
        }
        return restante;
    }

    private static ItemStack insertarEnItemMochila(ItemStack mochilaStack, ItemStack aGuardar) {
        if (!esMochila(mochilaStack) || aGuardar.isEmpty()) return aGuardar;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return aGuardar;

        ItemStack sobrante = ItemHandlerHelper.insertItemStacked(handler, aGuardar, false);
        sincronizarNBT(mochilaStack, handler);
        return sobrante;
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochila(st)) {
                IItemHandler h = st.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (h != null) {
                    for (int s = 0; s < h.getSlots(); s++) {
                        if (h.getStackInSlot(s).getItem() instanceof ItemFood) {
                            ItemStack ext = h.extractItem(s, 1, false);
                            sincronizarNBT(st, h);
                            return ext;
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack extraerHerramientaDeMochilas(EntitySeguidor seg, Class<?> clase) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochila(st)) {
                IItemHandler h = st.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (h != null) {
                    for (int s = 0; s < h.getSlots(); s++) {
                        if (clase.isInstance(h.getStackInSlot(s).getItem())) {
                            ItemStack ext = h.extractItem(s, 1, false);
                            sincronizarNBT(st, h);
                            return ext;
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack extraerEscudoDeMochilas(EntitySeguidor seg) {
        return extraerHerramientaDeMochilas(seg, net.minecraft.item.ItemShield.class);
    }

    public static ItemStack extraerFlechaDeMochilas(EntitySeguidor seg) {
        return extraerHerramientaDeMochilas(seg, ItemArrow.class);
    }

    public static boolean consumirHuesoDeMochilas(EntitySeguidor seg) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochila(st)) {
                IItemHandler h = st.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (h != null) {
                    for (int s = 0; s < h.getSlots(); s++) {
                        if (h.getStackInSlot(s).getItem() == net.minecraft.init.Items.BONE) {
                            h.extractItem(s, 1, false);
                            sincronizarNBT(st, h);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void sincronizarNBT(ItemStack mochilaStack, IItemHandler handler) {
        try {
            java.lang.reflect.Method m = handler.getClass().getMethod("serializeNBT");
            Object tag = m.invoke(handler);
            if (tag instanceof NBTTagCompound) {
                NBTTagCompound root = mochilaStack.hasTagCompound() ? mochilaStack.getTagCompound() : new NBTTagCompound();
                root.setTag("Inventory", (NBTTagCompound) tag);
                mochilaStack.setTagCompound(root);
            }
        } catch (Exception ignored) {}
    }
}
