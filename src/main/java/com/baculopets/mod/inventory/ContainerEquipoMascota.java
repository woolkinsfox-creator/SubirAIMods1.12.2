package com.baculopets.mod.inventory;

import com.baculopets.mod.logic.ManejadorEquipoMascota;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerEquipoMascota extends Container {

    private final EntityLiving mascota;
    private final IInventory invMascota;

    private static final EntityEquipmentSlot[] SLOTS_EQUIPO = new EntityEquipmentSlot[] {
        EntityEquipmentSlot.HEAD,
        EntityEquipmentSlot.CHEST,
        EntityEquipmentSlot.LEGS,
        EntityEquipmentSlot.FEET,
        EntityEquipmentSlot.MAINHAND,
        EntityEquipmentSlot.OFFHAND
    };

    public ContainerEquipoMascota(InventoryPlayer playerInv, EntityLiving mascota) {
        this.mascota = mascota;
        this.invMascota = new InventoryBasic("EquipoMascota", false, 6);

        for (int i = 0; i < 6; i++) {
            this.invMascota.setInventorySlotContents(i, mascota.getItemStackFromSlot(SLOTS_EQUIPO[i]));
        }

        for (int i = 0; i < 4; i++) {
            final int index = i;
            final EntityEquipmentSlot slotTipo = SLOTS_EQUIPO[i];
            this.addSlotToContainer(new Slot(invMascota, index, 8, 8 + i * 18) {
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return ManejadorEquipoMascota.esObjetoValidoParaSlot(mascota, slotTipo, stack);
                }
                @Override
                public int getSlotStackLimit() {
                    return 1;
                }
                @Override
                public void onSlotChanged() {
                    super.onSlotChanged();
                    mascota.setItemStackToSlot(slotTipo, getStack());
                    mascota.setDropChance(slotTipo, 1.0F);
                }
            });
        }

        for (int i = 4; i < 6; i++) {
            final int index = i;
            final EntityEquipmentSlot slotTipo = SLOTS_EQUIPO[i];
            this.addSlotToContainer(new Slot(invMascota, index, 77, 44 + (i - 4) * 18) {
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return ManejadorEquipoMascota.esObjetoValidoParaSlot(mascota, slotTipo, stack);
                }
                @Override
                public void onSlotChanged() {
                    super.onSlotChanged();
                    mascota.setItemStackToSlot(slotTipo, getStack());
                    mascota.setDropChance(slotTipo, 1.0F);
                }
            });
        }

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return this.mascota.isEntityAlive() && this.mascota.getDistance(playerIn) < 8.0F;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            if (index < 6) {
                if (!this.mergeItemStack(itemstack1, 6, 42, true)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(itemstack1, 0, 6, false)) {
                return ItemStack.EMPTY;
            }
            if (itemstack1.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return itemstack;
    }
}
