package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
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

    public static boolean tieneMochilaLlena(EntitySeguidor seg) {
        if (seg == null) return false;
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st) && esMochilaLlena(st)) return true;
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack st = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(st) && esMochilaLlena(st)) return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(st) && esMochilaLlena(st)) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seg, ItemStack stack) {
        return guardarEnMochilas(seg, stack);
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        if (seg == null || stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack bp = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochila(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack bp = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochila(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack bp = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochila(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        return restante;
    }

    private static ItemStack insertarEnMochila(ItemStack mochilaStack, ItemStack aInsertar) {
        if (!esMochilaUseful(mochilaStack) || aInsertar.isEmpty()) return aInsertar;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return aInsertar;
        ItemStack rem = aInsertar.copy();
        for (int i = 0; i < handler.getSlots(); i++) {
            rem = handler.insertItem(i, rem, false);
            if (rem.isEmpty()) break;
        }
        sincronizarNBTMochila(mochilaStack, handler);
        return rem;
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
        if (handler == null) return lista;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) lista.add(st.copy());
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

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg, int tipo) {
        return extraerPorCondicion(seg, tipo);
    }

    private static boolean extraerPorCondicion(EntitySeguidor seg, int tipo) {
        if (seg == null) return false;
        List<ItemStack> mochilas = new ArrayList<ItemStack>();
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st)) mochilas.add(st);
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack st = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(st)) mochilas.add(st);
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(st)) mochilas.add(st);
        }

        for (ItemStack mochilaStack : mochilas) {
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack candidato = handler.getStackInSlot(i);
                if (candidato.isEmpty()) continue;
                Item item = candidato.getItem();
                boolean coincide = false;
                if (tipo == 0 && item == Items.BONE) coincide = true;
                else if (tipo == 1 && item instanceof ItemFood) coincide = true;
                else if (tipo == 2 && (item instanceof ItemSword || item instanceof ItemAxe || item instanceof ItemPickaxe || item instanceof ItemShield || item instanceof ItemBow || item == Items.ARROW || item instanceof ItemArmor)) coincide = true;
                else if (tipo == 3 && item instanceof ItemPickaxe) coincide = true;
                else if (tipo == 4 && item instanceof ItemAxe) coincide = true;
                else if (tipo == 5 && (item instanceof ItemSword || item instanceof ItemAxe)) coincide = true;
                else if (tipo == 6 && item instanceof ItemShield) coincide = true;
                else if (tipo == 7 && item instanceof ItemArmor) coincide = true;
                else if (tipo == 8 && item instanceof ItemBow) coincide = true;
                else if (tipo == 9 && item == Items.ARROW) coincide = true;

                if (coincide) {
                    ItemStack extraido = handler.extractItem(i, tipo == 0 ? 1 : candidato.getCount(), false);
                    sincronizarNBTMochila(mochilaStack, handler);
                    if (!extraido.isEmpty()) {
                        seg.guardarEnMochila(extraido);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void sincronizarNBTMochila(ItemStack mochilaStack, IItemHandler handler) {
        if (!mochilaStack.hasTagCompound()) mochilaStack.setTagCompound(new NBTTagCompound());
        NBTTagCompound root = mochilaStack.getTagCompound();
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack st = handler.getStackInSlot(i);
            if (!st.isEmpty()) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                st.writeToNBT(tag);
                items.appendTag(tag);
            }
        }
        root.setTag("Inventory", items);
        root.setTag("Items", items.copy());
    }
}
