package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.init.Items;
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
            if (dom.equals("usefulbackpacks") || path.contains("backpack") || path.contains("mochila")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seguidor) {
        if (esMochilaUseful(seguidor.equipo.getStackInSlot(5))) return true;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            if (esMochilaUseful(seguidor.baublesInv.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (esMochilaUseful(seguidor.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static ItemStack guardarEnMochila(EntitySeguidor seguidor, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();

        restante = intentarInsertarEnSlot(seguidor.equipo.getStackInSlot(5), restante);
        if (restante.isEmpty()) return ItemStack.EMPTY;

        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            restante = intentarInsertarEnSlot(seguidor.baublesInv.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            restante = intentarInsertarEnSlot(seguidor.mochila.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }
        return restante;
    }

    private static ItemStack intentarInsertarEnSlot(ItemStack mochilaStack, ItemStack aInsertar) {
        if (!esMochilaUseful(mochilaStack) || aInsertar.isEmpty()) return aInsertar;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler != null) {
            ItemStack rem = aInsertar.copy();
            for (int s = 0; s < handler.getSlots(); s++) {
                rem = handler.insertItem(s, rem, false);
                if (rem.isEmpty()) break;
            }
            sincronizarNBTDesdeHandler(mochilaStack, handler);
            return rem;
        }
        return aInsertar;
    }

    private static void sincronizarNBTDesdeHandler(ItemStack mochilaStack, IItemHandler handler) {
        if (!mochilaStack.hasTagCompound()) {
            mochilaStack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound root = mochilaStack.getTagCompound();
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
        root.setTag("Inventory", lista);
        root.setTag("Items", lista.copy());
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochilaStack) {
        List<ItemStack> items = new ArrayList<ItemStack>();
        if (!esMochilaUseful(mochilaStack)) return items;
        IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (handler != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack st = handler.getStackInSlot(i);
                if (!st.isEmpty()) items.add(st.copy());
            }
        }
        return items;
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

    public static boolean extraerHuesoDeMochilas(EntitySeguidor seguidor) {
        return extraerPorCondicion(seguidor, 0);
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seguidor) {
        return extraerItemPorCondicion(seguidor, 1);
    }

    public static boolean extraerHerramientaOArmaDeMochilas(EntitySeguidor seguidor) {
        return extraerPorCondicion(seguidor, 2);
    }

    private static boolean extraerPorCondicion(EntitySeguidor seguidor, int tipo) {
        ItemStack st = extraerItemPorCondicion(seguidor, tipo);
        if (!st.isEmpty()) {
            ItemStack sobra = seguidor.guardarEnMochila(st);
            return sobra.isEmpty();
        }
        return false;
    }

    private static ItemStack extraerItemPorCondicion(EntitySeguidor seguidor, int tipo) {
        ItemStack[] contenedores = new ItemStack[1 + seguidor.baublesInv.getSizeInventory() + seguidor.mochila.getSizeInventory()];
        contenedores[0] = seguidor.equipo.getStackInSlot(5);
        int idx = 1;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) contenedores[idx++] = seguidor.baublesInv.getStackInSlot(i);
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) contenedores[idx++] = seguidor.mochila.getStackInSlot(i);

        for (ItemStack mochilaStack : contenedores) {
            if (!esMochilaUseful(mochilaStack)) continue;
            IItemHandler handler = mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;
            for (int s = 0; s < handler.getSlots(); s++) {
                ItemStack candidato = handler.getStackInSlot(s);
                if (candidato.isEmpty()) continue;
                boolean coincide = false;
                if (tipo == 0 && candidato.getItem() == Items.BONE) coincide = true;
                else if (tipo == 1 && candidato.getItem() instanceof net.minecraft.item.ItemFood) coincide = true;
                else if (tipo == 2 && (candidato.getItem() instanceof net.minecraft.item.ItemSword
                        || candidato.getItem() instanceof net.minecraft.item.ItemTool
                        || candidato.getItem() instanceof net.minecraft.item.ItemBow
                        || candidato.getItem() instanceof net.minecraft.item.ItemShield
                        || candidato.getItem() == Items.ARROW)) coincide = true;

                if (coincide) {
                    ItemStack extraido = handler.extractItem(s, tipo == 1 ? 1 : candidato.getCount(), false);
                    sincronizarNBTDesdeHandler(mochilaStack, handler);
                    if (!extraido.isEmpty()) return extraido;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
