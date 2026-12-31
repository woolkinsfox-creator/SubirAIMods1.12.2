package com.mobsai.mod.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAIWarehouseStorage extends EntityAIBase {
    private final EntityLiving mob;
    private int cooldown = 100;

    public EntityAIWarehouseStorage(EntityLiving mob) {
        this.mob = mob;
    }

    @Override
    public boolean shouldExecute() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        NBTTagCompound data = mob.getEntityData();
        return data.getInteger("Cobble") >= 12 || data.getInteger("Wood") >= 12 || data.getInteger("IronIngot") >= 4;
    }

    @Override
    public void startExecuting() {
        NBTTagCompound data = mob.getEntityData();
        BlockPos pos = mob.getPosition();
        TileEntityChest chest = findNearbyChest(pos);

        // Construir base de almacen y colocar cofre vanilla si no hay uno
        if (chest == null && data.getInteger("Wood") >= 8 && data.getInteger("Cobble") >= 6) {
            BlockPos buildPos = pos.offset(mob.getHorizontalFacing(), 2);
            if (mob.world.isAirBlock(buildPos)) {
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.world.setBlockState(buildPos.down(), Blocks.COBBLESTONE.getDefaultState());
                mob.world.setBlockState(buildPos.north(), Blocks.COBBLESTONE.getDefaultState());
                mob.world.setBlockState(buildPos.north().up(), Blocks.COBBLESTONE.getDefaultState());
                mob.world.setBlockState(buildPos, Blocks.CHEST.getDefaultState());

                data.setInteger("Wood", data.getInteger("Wood") - 8);
                data.setInteger("Cobble", data.getInteger("Cobble") - 6);
                TileEntity te = mob.world.getTileEntity(buildPos);
                if (te instanceof TileEntityChest) {
                    chest = (TileEntityChest) te;
                }
            }
        }

        // Depositar excedentes o retirar equipo del cofre vanilla
        if (chest != null) {
            mob.swingArm(EnumHand.MAIN_HAND);
            if (data.getInteger("IronIngot") > 4) {
                int deposit = data.getInteger("IronIngot") - 4;
                insertIntoChest(chest, new ItemStack(Items.IRON_INGOT, deposit));
                data.setInteger("IronIngot", 4);
            }
            if (data.getInteger("Cobble") > 16) {
                int deposit = data.getInteger("Cobble") - 16;
                insertIntoChest(chest, new ItemStack(Blocks.COBBLESTONE, deposit));
                data.setInteger("Cobble", 16);
            }
            if (mob.getHeldItemMainhand().isEmpty()) {
                ItemStack weapon = extractWeaponFromChest(chest);
                if (!weapon.isEmpty()) {
                    mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, weapon);
                }
            }
        }
        cooldown = 160;
    }

    private TileEntityChest findNearbyChest(BlockPos center) {
        for (int x = -12; x <= 12; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -12; z <= 12; z++) {
                    TileEntity te = mob.world.getTileEntity(center.add(x, y, z));
                    if (te instanceof TileEntityChest) {
                        return (TileEntityChest) te;
                    }
                }
            }
        }
        return null;
    }

    private void insertIntoChest(TileEntityChest chest, ItemStack stack) {
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            ItemStack slot = chest.getStackInSlot(i);
            if (slot.isEmpty()) {
                chest.setInventorySlotContents(i, stack);
                return;
            } else if (ItemStack.areItemsEqual(slot, stack) && slot.getCount() + stack.getCount() <= slot.getMaxStackSize()) {
                slot.grow(stack.getCount());
                return;
            }
        }
    }

    private ItemStack extractWeaponFromChest(TileEntityChest chest) {
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            ItemStack slot = chest.getStackInSlot(i);
            if (!slot.isEmpty() && (slot.getItem() == Items.IRON_SWORD || slot.getItem() == Items.DIAMOND_SWORD || slot.getItem() == Items.STONE_SWORD)) {
                return chest.decrStackSize(i, 1);
            }
        }
        return ItemStack.EMPTY;
    }
}
