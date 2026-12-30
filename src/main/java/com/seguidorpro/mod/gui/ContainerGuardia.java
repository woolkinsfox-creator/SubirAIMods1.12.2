package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerGuardia extends Container {
    private final EntityColono guardia;
    private static final EntityEquipmentSlot[] ARMOR_SLOTS = {
        EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
    };

    public ContainerGuardia(InventoryPlayer playerInv, EntityColono guardia) {
        this.guardia = guardia;
        for (int i = 0; i < 4; i++) {
            final EntityEquipmentSlot slot = ARMOR_SLOTS[i];
            this.addSlotToContainer(new Slot(guardia.inventarioExtra, 0, 8 + i * 18, 18) {
                @Override public ItemStack getStack() { return guardia.getItemStackFromSlot(slot); }
                @Override public void putStack(ItemStack stack) { guardia.setItemStackToSlot(slot, stack); }
                @Override public int getSlotStackLimit() { return 1; }
                @Override public boolean isItemValid(ItemStack stack) { return stack.getItem().isValidArmor(stack, slot, guardia); }
            });
        }
        this.addSlotToContainer(new Slot(guardia.inventarioExtra, 0, 98, 18) {
            @Override public ItemStack getStack() { return guardia.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND); }
            @Override public void putStack(ItemStack stack) { guardia.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, stack); }
        });
        this.addSlotToContainer(new Slot(guardia.inventarioExtra, 0, 116, 18) {
            @Override public ItemStack getStack() { return guardia.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND); }
            @Override public void putStack(ItemStack stack) { guardia.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, stack); }
        });
        for (int i = 0; i < 5; i++) this.addSlotToContainer(new Slot(guardia.inventarioExtra, i, 44 + i * 18, 46));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        }
        for (int col = 0; col < 9; col++) this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
    }

    @Override public boolean canInteractWith(EntityPlayer playerIn) { return guardia.isEntityAlive(); }
    @Override public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) { return ItemStack.EMPTY; }
}
