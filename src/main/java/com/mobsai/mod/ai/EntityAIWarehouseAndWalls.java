package com.mobsai.mod.ai; 
 
import com.mobsai.mod.factions.FactionManager; 
import net.minecraft.entity.EntityLiving; 
import net.minecraft.entity.ai.EntityAIBase; 
import net.minecraft.init.Blocks; 
import net.minecraft.init.Items; 
import net.minecraft.inventory.EntityEquipmentSlot; 
import net.minecraft.item.Item; 
import net.minecraft.item.ItemStack; 
import net.minecraft.nbt.NBTTagCompound; 
import net.minecraft.nbt.NBTTagList; 
import net.minecraft.tileentity.TileEntity; 
import net.minecraft.tileentity.TileEntityChest; 
import net.minecraft.util.EnumHand; 
import net.minecraft.util.math.BlockPos; 
 
public class EntityAIWarehouseAndWalls extends EntityAIBase { 
    private final EntityLiving mob; 
    private int cooldown = 40; 
 
    public EntityAIWarehouseAndWalls(EntityLiving mob) { this.mob = mob; } 
 
    public static int getUsedSlots(EntityLiving mob) { 
        return mob.getEntityData().getTagList("Mob3Slots", 10).tagCount(); 
    } 
 
    public static boolean addTo3Slots(EntityLiving mob, ItemStack stack) { 
        if (stack.isEmpty()) return false; 
        NBTTagList list = mob.getEntityData().getTagList("Mob3Slots", 10); 
        for (int i = 0; list.tagCount() > i; i++) { 
            ItemStack existing = new ItemStack(list.getCompoundTagAt(i)); 
            int totalCount = existing.getCount() + stack.getCount(); 
            if (ItemStack.areItemsEqual(existing, stack) && existing.getMaxStackSize() >= totalCount) { 
                existing.grow(stack.getCount()); 
                NBTTagCompound tag = new NBTTagCompound(); 
                existing.writeToNBT(tag); 
                list.set(i, tag); 
                mob.getEntityData().setTag("Mob3Slots", list); 
                return true; 
            } 
        } 
        if (3 > list.tagCount()) { 
            NBTTagCompound tag = new NBTTagCompound(); 
            stack.writeToNBT(tag); 
            list.appendTag(tag); 
            mob.getEntityData().setTag("Mob3Slots", list); 
            return true; 
        } 
        return false; 
    } 
 
    @Override 
    public boolean shouldExecute() { 
        if (cooldown > 0) { cooldown--; return false; } 
        return true; 
    } 
 
    @Override 
    public void startExecuting() { 
        String faction = FactionManager.getFaction(mob); 
        BlockPos center = FactionManager.getFactionCenter(faction); 
        if (center == null) center = mob.getPosition(); 
        TileEntityChest chest = findNearestChest(center, 18); 
 
        if (chest == null) { 
            BlockPos chestPos = center.up(); 
            if (!mob.world.isAirBlock(chestPos)) chestPos = mob.world.getTopSolidOrLiquidBlock(center); 
            mob.swingArm(EnumHand.MAIN_HAND); 
            mob.world.setBlockState(chestPos.down(), Blocks.STONEBRICK.getDefaultState()); 
            mob.world.setBlockState(chestPos, Blocks.CHEST.getDefaultState()); 
            mob.world.setBlockState(chestPos.east(), Blocks.CHEST.getDefaultState()); 
            TileEntity te = mob.world.getTileEntity(chestPos); 
            if (te instanceof TileEntityChest) chest = (TileEntityChest) te; 
        } 
 
        if (chest != null) { 
            NBTTagList list = mob.getEntityData().getTagList("Mob3Slots", 10); 
            if (list.tagCount() > 0) { 
                mob.swingArm(EnumHand.MAIN_HAND); 
                for (int i = 0; list.tagCount() > i; i++) { 
                    ItemStack stack = new ItemStack(list.getCompoundTagAt(i)); 
                    if (!stack.isEmpty()) insertIntoChest(chest, stack); 
                } 
                mob.getEntityData().setTag("Mob3Slots", new NBTTagList()); 
            } 
            if (mob.getHeldItemOffhand().isEmpty()) { 
                ItemStack off = extractFromChest(chest, Items.SHIELD); 
                if (!off.isEmpty()) mob.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, off); 
            } 
            int pop = FactionManager.getFactionPopulation(faction); 
            int radius = 8 + Math.min(24, pop / 4); 
            int wallBlocks = countItemInChest(chest, Item.getItemFromBlock(Blocks.COBBLESTONE)) + countItemInChest(chest, Item.getItemFromBlock(Blocks.STONEBRICK)); 
            if (wallBlocks >= 18 || mob.getEntityData().getInteger("Cobble") >= 18) buildWallSegment(center, radius, chest); 
        } 
        cooldown = 80; 
    } 
 
    private void buildWallSegment(BlockPos center, int radius, TileEntityChest chest) { 
        int angleDeg = mob.getRNG().nextInt(360); 
        double rad = Math.toRadians(angleDeg); 
        double cosVal = Math.cos(rad) * radius; 
        double sinVal = Math.sin(rad) * radius; 
        int wx = center.getX() + (int) Math.round(cosVal); 
        int wz = center.getZ() + (int) Math.round(sinVal); 
        BlockPos targetXZ = new BlockPos(wx, center.getY(), wz); 
        BlockPos ground = mob.world.getTopSolidOrLiquidBlock(targetXZ); 
        BlockPos outer = ground.offset(mob.getHorizontalFacing(), 1); 
        boolean built = false; 
        for (int y = 0; 9 > y; y++) { 
            BlockPos p1 = ground.up(y); 
            BlockPos p2 = outer.up(y); 
            if (mob.world.isAirBlock(p1)) { mob.world.setBlockState(p1, Blocks.STONEBRICK.getDefaultState()); built = true; } 
            if (mob.world.isAirBlock(p2)) { mob.world.setBlockState(p2, Blocks.STONEBRICK.getDefaultState()); built = true; } 
        } 
        if (built) { 
            mob.swingArm(EnumHand.MAIN_HAND); 
            int cobble = mob.getEntityData().getInteger("Cobble"); 
            if (cobble >= 18) mob.getEntityData().setInteger("Cobble", cobble - 18); 
            else consumeFromChest(chest, 18); 
        } 
    } 
 
    private TileEntityChest findNearestChest(BlockPos center, int range) { 
        for (int x = -range; range >= x; x++) { 
            for (int y = -5; 5 >= y; y++) { 
                for (int z = -range; range >= z; z++) { 
                    TileEntity te = mob.world.getTileEntity(center.add(x, y, z)); 
                    if (te instanceof TileEntityChest) return (TileEntityChest) te; 
                } 
            } 
        } 
        return null; 
    } 
 
    private void insertIntoChest(TileEntityChest chest, ItemStack stack) { 
        for (int i = 0; chest.getSizeInventory() > i; i++) { 
            ItemStack slot = chest.getStackInSlot(i); 
            int nextCount = slot.getCount() + stack.getCount(); 
            if (slot.isEmpty()) { chest.setInventorySlotContents(i, stack); return; } 
            else if (ItemStack.areItemsEqual(slot, stack) && slot.getMaxStackSize() >= nextCount) { slot.grow(stack.getCount()); return; } 
        } 
    } 
 
    private ItemStack extractFromChest(TileEntityChest chest, Item target) { 
        for (int i = 0; chest.getSizeInventory() > i; i++) { 
            ItemStack slot = chest.getStackInSlot(i); 
            if (!slot.isEmpty() && slot.getItem() == target) return chest.decrStackSize(i, 1); 
        } 
        return ItemStack.EMPTY; 
    } 
 
    private int countItemInChest(TileEntityChest chest, Item target) { 
        int total = 0; 
        for (int i = 0; chest.getSizeInventory() > i; i++) { 
            ItemStack slot = chest.getStackInSlot(i); 
            if (!slot.isEmpty() && slot.getItem() == target) total += slot.getCount(); 
        } 
        return total; 
    } 
 
    private void consumeFromChest(TileEntityChest chest, int amount) { 
        int left = amount; 
        Item cobbleItem = Item.getItemFromBlock(Blocks.COBBLESTONE); 
        Item brickItem = Item.getItemFromBlock(Blocks.STONEBRICK); 
        for (int i = 0; chest.getSizeInventory() > i; i++) { 
            if (0 >= left) break; 
            ItemStack slot = chest.getStackInSlot(i); 
            if (!slot.isEmpty() && (slot.getItem() == cobbleItem || slot.getItem() == brickItem)) { 
                int take = Math.min(left, slot.getCount()); 
                chest.decrStackSize(i, take); 
                left -= take; 
            } 
        } 
    } 
} 
