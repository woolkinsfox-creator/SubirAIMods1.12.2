package com.mobsai.mod.ai;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAIProgressiveCraft extends EntityAIBase {
    private final EntityLiving mob;
    private BlockPos targetBlock;
    private int cooldown = 0;

    public EntityAIProgressiveCraft(EntityLiving mob) {
        this.mob = mob;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        targetBlock = findNextTarget();
        return targetBlock != null;
    }

    private int getMiningTier() {
        ItemStack main = mob.getHeldItemMainhand();
        if (!main.isEmpty() && main.getItem() instanceof ItemPickaxe) {
            return ((ItemPickaxe) main.getItem()).getToolMaterial().getHarvestLevel();
        }
        NBTTagCompound data = mob.getEntityData();
        return data.getInteger("PickaxeTier");
    }

    private BlockPos findNextTarget() {
        int tier = getMiningTier();
        BlockPos pos = mob.getPosition();
        for (int x = -10; x <= 10; x++) {
            for (int y = -4; y <= 5; y++) {
                for (int z = -10; z <= 10; z++) {
                    BlockPos check = pos.add(x, y, z);
                    Block b = mob.world.getBlockState(check).getBlock();
                    if (b == Blocks.LOG || b == Blocks.LOG2) return check;
                    if (tier >= 0 && b == Blocks.STONE) return check;
                    if (tier >= 1 && (b == Blocks.IRON_ORE || b == Blocks.COAL_ORE)) return check;
                    if (tier >= 2 && (b == Blocks.DIAMOND_ORE || b == Blocks.GOLD_ORE)) return check;
                }
            }
        }
        return null;
    }

    @Override
    public void updateTask() {
        if (targetBlock == null) return;
        mob.getNavigator().tryMoveToXYZ(targetBlock.getX(), targetBlock.getY(), targetBlock.getZ(), 1.05D);

        if (mob.getDistanceSq(targetBlock) <= 6.5D) {
            IBlockState state = mob.world.getBlockState(targetBlock);
            Block b = state.getBlock();
            NBTTagCompound data = mob.getEntityData();

            if (b == Blocks.LOG || b == Blocks.LOG2) {
                equipBestToolFor(b, data);
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.world.destroyBlock(targetBlock, false);
                data.setInteger("Wood", data.getInteger("Wood") + 4);
            } else if (b == Blocks.STONE && getMiningTier() >= 0) {
                equipBestToolFor(b, data);
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.world.destroyBlock(targetBlock, false);
                data.setInteger("Cobble", data.getInteger("Cobble") + 1);
            } else if (b == Blocks.IRON_ORE && getMiningTier() >= 1) {
                equipBestToolFor(b, data);
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.world.destroyBlock(targetBlock, false);
                data.setInteger("IronOre", data.getInteger("IronOre") + 1);
            } else if (b == Blocks.DIAMOND_ORE && getMiningTier() >= 2) {
                equipBestToolFor(b, data);
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.world.destroyBlock(targetBlock, false);
                data.setInteger("Diamond", data.getInteger("Diamond") + 1);
            }

            processProgression(data);
            targetBlock = null;
            cooldown = 30;
        }
    }

    private void equipBestToolFor(Block b, NBTTagCompound data) {
        int tier = data.getInteger("PickaxeTier");
        if (b == Blocks.LOG || b == Blocks.LOG2) {
            if (tier >= 2) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            else if (tier >= 1) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.STONE_AXE));
            else if (data.getBoolean("HasCraftingTable")) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_AXE));
        } else {
            if (tier >= 3) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_PICKAXE));
            else if (tier >= 2) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_PICKAXE));
            else if (tier >= 1) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.STONE_PICKAXE));
            else if (tier == 0 && data.getBoolean("HasWoodenPick")) mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_PICKAXE));
        }
    }

    private void processProgression(NBTTagCompound data) {
        int wood = data.getInteger("Wood");
        int cobble = data.getInteger("Cobble");
        int ironOre = data.getInteger("IronOre");
        int ironIngot = data.getInteger("IronIngot");
        int diamond = data.getInteger("Diamond");
        BlockPos front = mob.getPosition().offset(mob.getHorizontalFacing(), 1);

        // 1. Mesa de crafteo
        if (!data.getBoolean("HasCraftingTable") && wood >= 4) {
            data.setInteger("Wood", wood - 4);
            data.setBoolean("HasCraftingTable", true);
            if (mob.world.isAirBlock(front)) mob.world.setBlockState(front, Blocks.CRAFTING_TABLE.getDefaultState());
        }

        // 2. Pico de madera
        if (data.getBoolean("HasCraftingTable") && !data.getBoolean("HasWoodenPick") && data.getInteger("Wood") >= 5) {
            data.setInteger("Wood", data.getInteger("Wood") - 5);
            data.setBoolean("HasWoodenPick", true);
            data.setInteger("PickaxeTier", 0);
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_PICKAXE));
        }

        // 3. Pico de piedra y Horno
        if (data.getBoolean("HasCraftingTable") && cobble >= 3 && data.getInteger("PickaxeTier") < 1) {
            data.setInteger("Cobble", cobble - 3);
            data.setInteger("PickaxeTier", 1);
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.STONE_PICKAXE));
        }
        if (!data.getBoolean("HasFurnace") && data.getInteger("Cobble") >= 8) {
            data.setInteger("Cobble", data.getInteger("Cobble") - 8);
            data.setBoolean("HasFurnace", true);
            if (mob.world.isAirBlock(front.up())) mob.world.setBlockState(front, Blocks.FURNACE.getDefaultState());
        }

        // 4. Fundir hierro en horno
        if (data.getBoolean("HasFurnace") && ironOre > 0) {
            data.setInteger("IronIngot", ironIngot + ironOre);
            data.setInteger("IronOre", 0);
            ironIngot = data.getInteger("IronIngot");
        }

        // 5. Pico de hierro y equipo de hierro
        if (ironIngot >= 3 && data.getInteger("PickaxeTier") < 2) {
            data.setInteger("IronIngot", ironIngot - 3);
            data.setInteger("PickaxeTier", 2);
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_PICKAXE));
        }
        if (data.getInteger("IronIngot") >= 2 && !data.getBoolean("HasIronSword")) {
            data.setInteger("IronIngot", data.getInteger("IronIngot") - 2);
            data.setBoolean("HasIronSword", true);
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        }
        if (data.getInteger("IronIngot") >= 8 && mob.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty()) {
            data.setInteger("IronIngot", data.getInteger("IronIngot") - 8);
            mob.setItemStackToSlot(EntityEquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        }

        // 6. Craftear Yunque (31 de hierro = 3 bloques + 4 lingotes) y usarlo
        if (!data.getBoolean("HasAnvil") && data.getInteger("IronIngot") >= 31) {
            data.setInteger("IronIngot", data.getInteger("IronIngot") - 31);
            data.setBoolean("HasAnvil", true);
            if (mob.world.isAirBlock(front)) {
                mob.world.setBlockState(front, Blocks.ANVIL.getDefaultState());
            }
        }

        // 7. Mesa de encantamientos y encantar equipamiento
        if (!data.getBoolean("HasEnchantTable") && diamond >= 2 && data.getInteger("Cobble") >= 4) {
            data.setInteger("Diamond", diamond - 2);
            data.setInteger("Cobble", data.getInteger("Cobble") - 4);
            data.setBoolean("HasEnchantTable", true);
            if (mob.world.isAirBlock(front)) {
                mob.world.setBlockState(front, Blocks.ENCHANTING_TABLE.getDefaultState());
            }
        }

        if (data.getBoolean("HasEnchantTable") || data.getBoolean("HasAnvil")) {
            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                ItemStack stack = mob.getItemStackFromSlot(slot);
                if (!stack.isEmpty() && !stack.isItemEnchanted()) {
                    EnchantmentHelper.addRandomEnchantment(mob.getRNG(), stack, 15, true);
                }
            }
        }
    }
}
