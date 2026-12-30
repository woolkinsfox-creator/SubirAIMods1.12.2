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

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        return guardarEnMochila(seg, stack);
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

    private static void sincronizarNBTMochila(ItemStack mochilaStack, IItemHandler handler) {
        NBTTagCompound tag = mochilaStack.getTagCompound();
        if (tag == null) tag = new NBTTagCompound();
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
        mochilaStack.setTagCompound(tag);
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

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        return !extraerPorCondicion(seg, 2).isEmpty();
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        return !extraerPorCondicion(seg, 3).isEmpty();
    }

    private static ItemStack extraerPorCondicion(EntitySeguidor seg, int tipo) {
        if (seg == null) return ItemStack.EMPTY;
        List<ItemStack> contenedores = new ArrayList<ItemStack>();
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) contenedores.add(seg.baublesInv.getStackInSlot(i));
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) contenedores.add(seg.equipo.getStackInSlot(i));
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) contenedores.add(seg.mochila.getStackInSlot(i));

        for (ItemStack mochilaStack : contenedores) {
            if (!esMochilaUseful(mochilaStack)) continue;
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int s = 0; s < handler.getSlots(); s++) {
                ItemStack cand = handler.getStackInSlot(s);
                if (cand.isEmpty()) continue;
                boolean coincide = false;
                if (tipo == 1 && cand.getItem() instanceof ItemFood) coincide = true;
                else if (tipo == 2 && (cand.getItem() instanceof net.minecraft.item.ItemSword
                        || cand.getItem() instanceof net.minecraft.item.ItemPickaxe
                        || cand.getItem() instanceof net.minecraft.item.ItemAxe
                        || cand.getItem() instanceof net.minecraft.item.ItemBow
                        || cand.getItem() instanceof net.minecraft.item.ItemShield)) coincide = true;
                else if (tipo == 3 && cand.getItem() == Items.BONE) coincide = true;

                if (coincide) {
                    ItemStack extraido = handler.extractItem(s, tipo == 2 ? 1 : cand.getCount(), false);
                    sincronizarNBTMochila(mochilaStack, handler);
                    if (!extraido.isEmpty()) return extraido;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
