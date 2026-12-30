package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class UsefulBackpacksScanner {

    public static boolean isUsefulBackpacksLoaded() {
        return true;
    }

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

    private static ItemStack insertarEnUnaMochila(ItemStack backpack, ItemStack stackToInsert) {
        if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler handler = backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                ItemStack rem = stackToInsert.copy();
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    rem = handler.insertItem(slot, rem, false);
                    if (rem.isEmpty()) return ItemStack.EMPTY;
                }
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
}
