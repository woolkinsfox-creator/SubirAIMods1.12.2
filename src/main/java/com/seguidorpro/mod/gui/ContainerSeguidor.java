package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ContainerSeguidor extends Container {
    private final EntitySeguidor seguidor;

    public ContainerSeguidor(InventoryPlayer playerInv, EntitySeguidor seguidor) {
        this.seguidor = seguidor;

        final EntityEquipmentSlot[] slotsArmadura = new EntityEquipmentSlot[] {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };

        for (int i = 0; i < 4; i++) {
            final EntityEquipmentSlot eq = slotsArmadura[i];
            this.addSlotToContainer(new Slot(seguidor.equipo, i, 8, 8 + i * 18) {
                @Override
                public int getSlotStackLimit() { return 1; }
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return stack.getItem() instanceof ItemArmor && ((ItemArmor) stack.getItem()).armorType == eq;
                }
            });
        }

        // Mano principal y secundaria del seguidor
        this.addSlotToContainer(new Slot(seguidor.equipo, 4, 77, 44));
        this.addSlotToContainer(new Slot(seguidor.equipo, 5, 77, 62));

        // 7 Ranuras Baubles si el mod esta instalado
        if (BaublesScanner.isBaublesLoaded()) {
            for (int b = 0; b < 7; b++) {
                int bx = 98 + (b % 2) * 18;
                int by = 8 + (b / 2) * 18;
                this.addSlotToContainer(new Slot(seguidor.baublesInv, b, bx, by));
            }
        }

        // 27 ranuras superiores de mochila del seguidor
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(seguidor.mochila, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // 9 ranuras inferiores (barra rapida del seguidor)
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(seguidor.mochila, col, 8 + col * 18, 142));
        }

        // Inventario del jugador abajo
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 174 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 232));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return seguidor.isEntityAlive() && seguidor.esDueno(playerIn) && seguidor.getDistanceSq(playerIn) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            copy = current.copy();
            int totalSeguidor = BaublesScanner.isBaublesLoaded() ? 49 : 42;
            if (index < totalSeguidor) {
                if (!this.mergeItemStack(current, totalSeguidor, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(current, 0, totalSeguidor, false)) {
                return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return copy;
    }
}
