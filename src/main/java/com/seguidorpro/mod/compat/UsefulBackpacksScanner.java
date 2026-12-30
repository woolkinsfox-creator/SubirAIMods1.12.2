package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;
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
                if (rem.isEmpty()) return ItemStack.EMPTY;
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

    private static ItemStack extraerComidaDeUnaMochila(ItemStack backpack) {
        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    ItemStack st = handler.getStackInSlot(slot);
                    if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                        ItemStack ext = handler.extractItem(slot, 1, false);
                        escribirHandlerEnNBTUseful(backpack, handler);
                        return ext;
                    }
                }
            }
        }
        int maxSlots = obtenerCapacidadMochila(backpack);
        ItemStack[] slots = leerSlotsNBT(backpack, maxSlots);
        for (int s = 0; s < maxSlots; s++) {
            if (!slots[s].isEmpty() && slots[s].getItem() instanceof ItemFood) {
                ItemStack ext = slots[s].splitStack(1);
                if (slots[s].isEmpty()) slots[s] = ItemStack.EMPTY;
                escribirSlotsNBT(backpack, slots);
                return ext;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void escribirHandlerEnNBTUseful(ItemStack backpack, IItemHandler handler) {
        int maxSlots = handler.getSlots();
        ItemStack[] slots = new ItemStack[maxSlots];
        for (int i = 0; i < maxSlots; i++) {
            slots[i] = handler.getStackInSlot(i);
        }
        escribirSlotsNBT(backpack, slots);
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
                escribirHandlerEnNBTUseful(backpack, handler);
                return rem;
            }
        }

        int maxSlots = obtenerCapacidadMochila(backpack);
        ItemStack[] slots = leerSlotsNBT(backpack, maxSlots);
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

        escribirSlotsNBT(backpack, slots);
        return rem;
    }

    private static ItemStack[] leerSlotsNBT(ItemStack backpack, int maxSlots) {
        ItemStack[] slots = new ItemStack[maxSlots];
        for (int s = 0; s < maxSlots; s++) slots[s] = ItemStack.EMPTY;
        NBTTagCompound root = backpack.getTagCompound();
        if (root == null) return slots;

        NBTTagList list = null;
        if (root.hasKey("Inventory", Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound inv = root.getCompoundTag("Inventory");
            if (inv.hasKey("Items", Constants.NBT.TAG_LIST)) {
                list = inv.getTagList("Items", Constants.NBT.TAG_COMPOUND);
            }
        } else if (root.hasKey("Items", Constants.NBT.TAG_LIST)) {
            list = root.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        }

        if (list != null) {
            for (int j = 0; j < list.tagCount(); j++) {
                NBTTagCompound itemTag = list.getCompoundTagAt(j);
                int slot = itemTag.hasKey("Slot", Constants.NBT.TAG_INT) ? itemTag.getInteger("Slot") : (itemTag.getByte("Slot") & 255);
                if (slot >= 0 && slot < maxSlots) {
                    slots[slot] = new ItemStack(itemTag);
                }
            }
        }
        return slots;
    }

    private static void escribirSlotsNBT(ItemStack backpack, ItemStack[] slots) {
        NBTTagCompound root = backpack.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            backpack.setTagCompound(root);
        }
        NBTTagList list = new NBTTagList();
        for (int s = 0; s < slots.length; s++) {
            if (!slots[s].isEmpty()) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setInteger("Slot", s);
                itemTag.setByte("slot", (byte) s);
                slots[s].writeToNBT(itemTag);
                list.appendTag(itemTag);
            }
        }
        NBTTagCompound invTag = root.hasKey("Inventory", Constants.NBT.TAG_COMPOUND)
                ? root.getCompoundTag("Inventory")
                : new NBTTagCompound();
        invTag.setInteger("Size", slots.length);
        invTag.setTag("Items", list);
        root.setTag("Inventory", invTag);
        root.setTag("Items", list.copy());
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack backpack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochilaUseful(backpack)) return lista;
        int maxSlots = obtenerCapacidadMochila(backpack);
        ItemStack[] slots = leerSlotsNBT(backpack, maxSlots);
        for (ItemStack st : slots) {
            if (!st.isEmpty()) lista.add(st);
        }
        return lista;
    }
}
