package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import java.util.ArrayList;
import java.util.List;

public class UsefulBackpacksScanner {

    public static boolean esMochilaUseful(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null) {
            String modid = reg.getResourceDomain().toLowerCase();
            String path = reg.getResourcePath().toLowerCase();
            if ((modid.equals("usefulbackpacks") || modid.contains("backpack")) && path.contains("backpack")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static int obtenerCapacidadMochila(ItemStack backpack) {
        ResourceLocation reg = backpack.getItem().getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("large")) return 117;
            if (path.contains("medium")) return 54;
            if (path.contains("small")) return 27;
        }
        return 54;
    }

    public static ItemStack guardarEnMochilasUseful(EntitySeguidor seg, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;

        ItemStack restante = stack.copy();

        restante = buscarYGuardarEnInventario(seg.baublesInv, restante);
        if (restante.isEmpty()) return ItemStack.EMPTY;

        ItemStack off = seg.equipo.getStackInSlot(5);
        if (esMochilaUseful(off)) {
            restante = insertarEnUnaMochila(off, restante);
            seg.equipo.markDirty();
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }

        restante = buscarYGuardarEnInventario(seg.mochila, restante);
        return restante;
    }

    private static ItemStack buscarYGuardarEnInventario(InventoryBasic inv, ItemStack stack) {
        ItemStack rem = stack;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack itemMochila = inv.getStackInSlot(i);
            if (esMochilaUseful(itemMochila)) {
                rem = insertarEnUnaMochila(itemMochila, rem);
                inv.markDirty();
                if (rem.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        return rem;
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
        ItemStack comida = extraerComidaDeInventario(seg.baublesInv);
        if (!comida.isEmpty()) return comida;

        ItemStack off = seg.equipo.getStackInSlot(5);
        if (esMochilaUseful(off)) {
            comida = extraerComidaDeUnaMochila(off);
            if (!comida.isEmpty()) {
                seg.equipo.markDirty();
                return comida;
            }
        }

        return extraerComidaDeInventario(seg.mochila);
    }

    private static ItemStack extraerComidaDeInventario(InventoryBasic inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack bp = inv.getStackInSlot(i);
            if (esMochilaUseful(bp)) {
                ItemStack food = extraerComidaDeUnaMochila(bp);
                if (!food.isEmpty()) {
                    inv.markDirty();
                    return food;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @SuppressWarnings("unchecked")
    private static ItemStack extraerComidaDeUnaMochila(ItemStack backpack) {
        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    ItemStack st = handler.getStackInSlot(slot);
                    if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                        ItemStack extraido = handler.extractItem(slot, 1, false);
                        sincronizarCapabilityConNBT(backpack, handler);
                        return extraido;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @SuppressWarnings("unchecked")
    private static void sincronizarCapabilityConNBT(ItemStack backpack, IItemHandler handler) {
        if (handler instanceof INBTSerializable) {
            NBTTagCompound root = backpack.getTagCompound();
            if (root == null) {
                root = new NBTTagCompound();
                backpack.setTagCompound(root);
            }
            net.minecraft.nbt.NBTBase nbt = ((INBTSerializable<net.minecraft.nbt.NBTBase>) handler).serializeNBT();
            if (nbt instanceof NBTTagCompound) {
                root.setTag("Inventory", (NBTTagCompound) nbt);
            }
        }
    }

    private static ItemStack insertarEnUnaMochila(ItemStack backpack, ItemStack stackToInsert) {
        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                ItemStack rem = stackToInsert.copy();
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    rem = handler.insertItem(slot, rem, false);
                    if (rem.isEmpty()) break;
                }
                sincronizarCapabilityConNBT(backpack, handler);
                return rem;
            }
        }

        NBTTagCompound root = backpack.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            backpack.setTagCompound(root);
        }

        NBTTagCompound invTag = root.hasKey("Inventory", Constants.NBT.TAG_COMPOUND)
                ? root.getCompoundTag("Inventory")
                : new NBTTagCompound();

        int maxSlots = obtenerCapacidadMochila(backpack);
        invTag.setInteger("Size", maxSlots);

        NBTTagList itemsList = invTag.hasKey("Items", Constants.NBT.TAG_LIST)
                ? invTag.getTagList("Items", Constants.NBT.TAG_COMPOUND)
                : new NBTTagList();

        ItemStack[] slots = new ItemStack[maxSlots];
        for (int s = 0; s < maxSlots; s++) slots[s] = ItemStack.EMPTY;

        for (int j = 0; j < itemsList.tagCount(); j++) {
            NBTTagCompound itemTag = itemsList.getCompoundTagAt(j);
            int slot = itemTag.getInteger("Slot");
            if (slot >= 0 && slot < maxSlots) {
                slots[slot] = new ItemStack(itemTag);
            }
        }

        ItemStack rem = stackToInsert.copy();
        for (int s = 0; s < maxSlots; s++) {
            if (!slots[s].isEmpty() && slots[s].isItemEqual(rem) && ItemStack.areItemStackTagsEqual(slots[s], rem)) {
                int space = slots[s].getMaxStackSize() - slots[s].getCount();
                if (space > 0) {
                    int move = Math.min(space, rem.getCount());
                    slots[s].grow(move);
                    rem.shrink(move);
                    if (rem.isEmpty()) break;
                }
            }
        }

        if (!rem.isEmpty()) {
            for (int s = 0; s < maxSlots; s++) {
                if (slots[s].isEmpty()) {
                    slots[s] = rem.copy();
                    rem = ItemStack.EMPTY;
                    break;
                }
            }
        }

        NBTTagList newList = new NBTTagList();
        for (int s = 0; s < maxSlots; s++) {
            if (!slots[s].isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setInteger("Slot", s);
                slots[s].writeToNBT(itemTag);
                newList.appendTag(itemTag);
            }
        }
        invTag.setTag("Items", newList);
        root.setTag("Inventory", invTag);

        return rem;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack backpack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(backpack)) return lista;

        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack st = handler.getStackInSlot(i);
                    if (!st.isEmpty()) {
                        lista.add(st.copy());
                    }
                }
                if (!lista.isEmpty()) return lista;
            }
        }

        NBTTagCompound root = backpack.getTagCompound();
        if (root != null && root.hasKey("Inventory", Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound invTag = root.getCompoundTag("Inventory");
            if (invTag.hasKey("Items", Constants.NBT.TAG_LIST)) {
                NBTTagList itemsList = invTag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
                for (int j = 0; j < itemsList.tagCount(); j++) {
                    ItemStack st = new ItemStack(itemsList.getCompoundTagAt(j));
                    if (!st.isEmpty()) {
                        lista.add(st);
                    }
                }
            }
        }
        return lista;
    }
}
