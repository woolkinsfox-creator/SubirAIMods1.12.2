package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

public class UsefulBackpacksScanner {

    public static boolean isUsefulBackpacksLoaded() {
        return Loader.isModLoaded("usefulbackpacks");
    }

    public static boolean esMochila(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null) {
            String domain = reg.getResourceDomain().toLowerCase();
            String path = reg.getResourcePath().toLowerCase();
            if (domain.contains("usefulbackpacks") || path.contains("backpack") || path.contains("mochila")) {
                return true;
            }
        }
        return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    public static boolean esMochilaUseful(ItemStack stack) {
        return esMochila(stack);
    }

    public static boolean tieneMochilaEnInventario(EntitySeguidor seguidor) {
        if (seguidor == null) return false;
        if (esMochila(seguidor.equipo.getStackInSlot(5))) return true;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            if (esMochila(seguidor.baublesInv.getStackInSlot(i))) return true;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (esMochila(seguidor.mochila.getStackInSlot(i))) return true;
        }
        return false;
    }

    public static List<ItemStack> obtenerContenidoMochila(ItemStack mochilaStack) {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        if (!esMochila(mochilaStack)) return lista;
        IItemHandler handler = obtenerHandler(mochilaStack);
        if (handler != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack s = handler.getStackInSlot(i);
                if (!s.isEmpty()) {
                    lista.add(s.copy());
                }
            }
        }
        return lista;
    }

    private static IItemHandler obtenerHandler(ItemStack mochilaStack) {
        if (mochilaStack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            return mochilaStack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        }
        int slots = 27;
        ResourceLocation reg = mochilaStack.getItem().getRegistryName();
        if (reg != null) {
            String path = reg.getResourcePath().toLowerCase();
            if (path.contains("small")) slots = 15;
            else if (path.contains("medium")) slots = 54;
            else if (path.contains("large")) slots = 117;
        }
        ItemStackHandler handler = new ItemStackHandler(slots);
        if (mochilaStack.hasTagCompound()) {
            NBTTagCompound tag = mochilaStack.getTagCompound();
            if (tag.hasKey("Inventory")) {
                handler.deserializeNBT(tag.getCompoundTag("Inventory"));
            } else if (tag.hasKey("Items")) {
                handler.deserializeNBT(tag);
            }
        }
        return handler;
    }

    private static void sincronizarNBT(ItemStack mochilaStack, IItemHandler handler) {
        if (handler instanceof ItemStackHandler) {
            NBTTagCompound tag = mochilaStack.hasTagCompound() ? mochilaStack.getTagCompound() : new NBTTagCompound();
            NBTTagCompound invTag = ((ItemStackHandler) handler).serializeNBT();
            tag.setTag("Inventory", invTag);
            tag.setTag("Items", invTag.getTagList("Items", 10));
            mochilaStack.setTagCompound(tag);
        }
    }

    public static ItemStack guardarEnMochilasUseful(EntitySeguidor seguidor, ItemStack stack) {
        if (stack.isEmpty() || seguidor == null) return stack;
        ItemStack restante = stack.copy();

        restante = insertarEnItemMochila(seguidor.equipo.getStackInSlot(5), restante);
        if (restante.isEmpty()) return ItemStack.EMPTY;

        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            restante = insertarEnItemMochila(seguidor.baublesInv.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            restante = insertarEnItemMochila(seguidor.mochila.getStackInSlot(i), restante);
            if (restante.isEmpty()) return ItemStack.EMPTY;
        }

        return restante;
    }

    private static ItemStack insertarEnItemMochila(ItemStack mochilaStack, ItemStack aInsertar) {
        if (aInsertar.isEmpty() || !esMochila(mochilaStack)) return aInsertar;
        IItemHandler handler = obtenerHandler(mochilaStack);
        if (handler == null) return aInsertar;

        ItemStack rem = aInsertar.copy();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            rem = handler.insertItem(slot, rem, false);
            if (rem.isEmpty()) break;
        }
        sincronizarNBT(mochilaStack, handler);
        return rem;
    }

    public static ItemStack extraerComidaDeMochilas(EntitySeguidor seguidor) {
        if (seguidor == null) return ItemStack.EMPTY;
        ItemStack res = extraerComidaDeItem(seguidor.equipo.getStackInSlot(5));
        if (!res.isEmpty()) return res;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            res = extraerComidaDeItem(seguidor.baublesInv.getStackInSlot(i));
            if (!res.isEmpty()) return res;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            res = extraerComidaDeItem(seguidor.mochila.getStackInSlot(i));
            if (!res.isEmpty()) return res;
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack extraerComidaDeItem(ItemStack mochilaStack) {
        if (!esMochila(mochilaStack)) return ItemStack.EMPTY;
        IItemHandler handler = obtenerHandler(mochilaStack);
        if (handler == null) return ItemStack.EMPTY;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack s = handler.getStackInSlot(slot);
            if (!s.isEmpty() && s.getItem() instanceof ItemFood) {
                ItemStack extraido = handler.extractItem(slot, 1, false);
                sincronizarNBT(mochilaStack, handler);
                return extraido;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean extraerHerramientaDeMochilas(EntitySeguidor seguidor, Class<?> claseHerramienta) {
        if (seguidor == null) return false;
        if (moverHerramientaAInventario(seguidor, seguidor.equipo.getStackInSlot(5), claseHerramienta)) return true;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            if (moverHerramientaAInventario(seguidor, seguidor.baublesInv.getStackInSlot(i), claseHerramienta)) return true;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (moverHerramientaAInventario(seguidor, seguidor.mochila.getStackInSlot(i), claseHerramienta)) return true;
        }
        return false;
    }

    private static boolean moverHerramientaAInventario(EntitySeguidor seguidor, ItemStack mochilaStack, Class<?> clase) {
        if (!esMochila(mochilaStack)) return false;
        IItemHandler handler = obtenerHandler(mochilaStack);
        if (handler == null) return false;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack s = handler.getStackInSlot(slot);
            if (!s.isEmpty() && clase.isInstance(s.getItem())) {
                ItemStack extraido = handler.extractItem(slot, 1, false);
                if (!extraido.isEmpty()) {
                    sincronizarNBT(mochilaStack, handler);
                    ItemStack sobrante = seguidor.guardarEnMochila(extraido);
                    return sobrante.isEmpty();
                }
            }
        }
        return false;
    }

    public static ItemStack extraerHuesoDeMochilas(EntitySeguidor seguidor) {
        if (seguidor == null) return ItemStack.EMPTY;
        ItemStack res = extraerHuesoDeItem(seguidor.equipo.getStackInSlot(5));
        if (!res.isEmpty()) return res;
        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            res = extraerHuesoDeItem(seguidor.baublesInv.getStackInSlot(i));
            if (!res.isEmpty()) return res;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            res = extraerHuesoDeItem(seguidor.mochila.getStackInSlot(i));
            if (!res.isEmpty()) return res;
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack extraerHuesoDeItem(ItemStack mochilaStack) {
        if (!esMochila(mochilaStack)) return ItemStack.EMPTY;
        IItemHandler handler = obtenerHandler(mochilaStack);
        if (handler == null) return ItemStack.EMPTY;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack s = handler.getStackInSlot(slot);
            if (!s.isEmpty() && s.getItem() == net.minecraft.init.Items.BONE) {
                ItemStack extraido = handler.extractItem(slot, 1, false);
                sincronizarNBT(mochilaStack, handler);
                return extraido;
            }
        }
        return ItemStack.EMPTY;
    }
}
