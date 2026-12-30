package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerGuardia extends Container {
    private final EntityColono g;
    private static final EntityEquipmentSlot[] AS = { EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET };
    public ContainerGuardia(InventoryPlayer pi, EntityColono g) {
        this.g = g;
        for (int i = 0; i < 4; i++) { final EntityEquipmentSlot sl = AS[i]; addSlotToContainer(new Slot(g.inventarioExtra, 0, 8 + i * 18, 18) { @Override public ItemStack getStack() { return g.getItemStackFromSlot(sl); } @Override public void putStack(ItemStack s) { g.setItemStackToSlot(sl, s); } @Override public int getSlotStackLimit() { return 1; } }); }
        addSlotToContainer(new Slot(g.inventarioExtra, 0, 98, 18) { @Override public ItemStack getStack() { return g.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND); } @Override public void putStack(ItemStack s) { g.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, s); } });
        addSlotToContainer(new Slot(g.inventarioExtra, 0, 116, 18) { @Override public ItemStack getStack() { return g.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND); } @Override public void putStack(ItemStack s) { g.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, s); } });
        for (int i = 0; i < 5; i++) addSlotToContainer(new Slot(g.inventarioExtra, i, 44 + i * 18, 46));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(pi, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(pi, c, 8 + c * 18, 142));
    }
    @Override public boolean canInteractWith(EntityPlayer p) { return g.isEntityAlive(); }
}
