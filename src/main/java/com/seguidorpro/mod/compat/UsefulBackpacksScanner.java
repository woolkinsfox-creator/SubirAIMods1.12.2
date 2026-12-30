package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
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
            if (dom.equals("usefulbackpacks") && path.contains("backpack")) return true;
            if (path.contains("backpack") || path.contains("mochila")) return true;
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
        return guardarEnMochilas(seg, stack);
    }

    public static ItemStack guardarEnMochilas(EntitySeguidor seg, ItemStack stack) {
        if (seg == null || stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack bp = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochilaStack(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack bp = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochilaStack(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack bp = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                restante = insertarEnMochilaStack(bp, restante);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        return restante;
    }

    private static ItemStack insertarEnMochilaStack(ItemStack mochilaStack, ItemStack itemAInsertar) {
        if (!esMochilaUseful(mochilaStack) || itemAInsertar.isEmpty()) return itemAInsertar;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler == null) return itemAInsertar;
        ItemStack restante = itemAInsertar.copy();
        for (int i = 0; i < handler.getSlots(); i++) {
            restante = handler.insertItem(i, restante, false);
            if (restante.isEmpty()) break;
        }
        sincronizarNBTMochila(mochilaStack, handler);
        return restante;
    }

    private static void sincronizarNBTMochila(ItemStack mochilaStack, IItemHandler handler) {
        NBTTagCompound root = mochilaStack.getTagCompound();
        if (root == null) root = new NBTTagCompound();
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
        mochilaStack.setTagCompound(root);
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

    public static boolean todasMochilasLlenas(EntitySeguidor seg) {
        boolean tieneAlguna = false;
        for (int i = 0; i < seg.baublesInv.getSizeInventory(); i++) {
            ItemStack st = seg.baublesInv.getStackInSlot(i);
            if (esMochilaUseful(st)) {
                tieneAlguna = true;
                if (!esMochilaLlena(st)) return false;
            }
        }
        for (int i = 0; i < seg.equipo.getSizeInventory(); i++) {
            ItemStack st = seg.equipo.getStackInSlot(i);
            if (esMochilaUseful(st)) {
                tieneAlguna = true;
                if (!esMochilaLlena(st)) return false;
            }
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esMochilaUseful(st)) {
                tieneAlguna = true;
                if (!esMochilaLlena(st)) return false;
            }
        }
        return tieneAlguna;
    }

    public static boolean extraerHuesosDeMochilas(EntitySeguidor seg) {
        return !extraerPorCondicion(seg, 0).isEmpty();
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        return extraerPorCondicion(seg, 1);
    }

    public static void extraerHerramientaOArmaDeMochilas(EntitySeguidor seg) {
        extraerPorCondicion(seg, 2);
    }

    public static void extraerHerramientaOArmaDeMochilas(EntitySeguidor seg, int tipo) {
        extraerPorCondicion(seg, 2);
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
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack candidato = handler.getStackInSlot(i);
                if (candidato.isEmpty()) continue;
                boolean coincide = false;
                if (tipo == 0 && candidato.getItem() == net.minecraft.init.Items.BONE) coincide = true;
                else if (tipo == 1 && candidato.getItem() instanceof ItemFood) coincide = true;
                else if (tipo == 2 && (candidato.getItem() instanceof net.minecraft.item.ItemSword
                        || candidato.getItem() instanceof net.minecraft.item.ItemPickaxe
                        || candidato.getItem() instanceof net.minecraft.item.ItemAxe
                        || candidato.getItem() instanceof net.minecraft.item.ItemBow
                        || candidato.getItem() instanceof net.minecraft.item.ItemShield
                        || candidato.getItem() instanceof net.minecraft.item.ItemArmor
                        || candidato.getItem() == net.minecraft.init.Items.ARROW)) coincide = true;

                if (coincide) {
                    ItemStack extraido = handler.extractItem(i, tipo == 2 ? candidato.getCount() : 1, false);
                    sincronizarNBTMochila(mochilaStack, handler);
                    if (!extraido.isEmpty()) {
                        ItemStack sobrante = seg.guardarEnMochila(extraido.copy());
                        if (!sobrante.isEmpty() && handler instanceof IItemHandlerModifiable) {
                            handler.insertItem(i, sobrante, false);
                            sincronizarNBTMochila(mochilaStack, handler);
                        }
                        return extraido;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
