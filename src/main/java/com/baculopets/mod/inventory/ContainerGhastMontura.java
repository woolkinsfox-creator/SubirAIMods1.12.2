package com.baculopets.mod.inventory;

import com.baculopets.mod.entity.EntityGhastMascota;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerGhastMontura extends Container {

    private final EntityGhastMascota ghast;
    private final IInventory invMontura;

    public ContainerGhastMontura(InventoryPlayer playerInv, EntityGhastMascota ghast) {
        this.ghast = ghast;
        this.invMontura = new InventoryBasic("MonturaGhast", false, 1);
        this.invMontura.setInventorySlotContents(0, ghast.getMonturaStack());

        // Único slot para montura (centrado arriba)
        this.addSlotToContainer(new Slot(invMontura, 0, 80, 35) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return !stack.isEmpty() && stack.getItem() == Items.SADDLE;
            }
            @Override
            public int getSlotStackLimit() {
                return 1;
            }
            @Override
            public void onSlotChanged() {
                super.onSlotChanged();
                ghast.setMonturaStack(getStack());
            }
        });

        // Inventario del jugador
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Barra rápida
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return this.ghast.isEntityAlive() && this.ghast.getDistance(playerIn) < 8.0F;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            if (index == 0) {
                if (!this.mergeItemStack(itemstack1, 1, 37, true)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(itemstack1, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            if (itemstack1.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return itemstack;
    }
}
