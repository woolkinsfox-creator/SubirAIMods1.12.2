package com.mobsai.mod.ai; 
 
import net.minecraft.entity.EntityLiving; 
import net.minecraft.entity.ai.EntityAIBase; 
import net.minecraft.entity.item.EntityItem; 
import net.minecraft.inventory.EntityEquipmentSlot; 
import net.minecraft.item.*; 
import net.minecraft.util.EnumHand; 
import net.minecraft.util.math.AxisAlignedBB; 
import java.util.List; 
 
public class EntityAIPickupAndEquip extends EntityAIBase { 
    private final EntityLiving mob; 
    private EntityItem targetItem; 
 
    public EntityAIPickupAndEquip(EntityLiving mob) { this.mob = mob; this.setMutexBits(1); } 
 
    @Override 
    public boolean shouldExecute() { 
        AxisAlignedBB box = mob.getEntityBoundingBox().grow(10.0D, 4.0D, 10.0D); 
        List<EntityItem> items = mob.world.getEntitiesWithinAABB(EntityItem.class, box); 
        for (EntityItem item : items) { 
            if (!item.isDead && !item.getItem().isEmpty()) { targetItem = item; return true; } 
        } 
        return false; 
    } 
 
    @Override 
    public void updateTask() { 
        if (targetItem == null || targetItem.isDead) return; 
        mob.getNavigator().tryMoveToEntityLiving(targetItem, 1.15D); 
        if (4.0D >= mob.getDistanceSq(targetItem)) { 
            ItemStack stack = targetItem.getItem(); 
            if (tryEquipGear(stack)) { mob.swingArm(EnumHand.MAIN_HAND); targetItem.setDead(); } 
            else if (EntityAIWarehouseAndWalls.addTo3Slots(mob, stack)) { mob.swingArm(EnumHand.MAIN_HAND); targetItem.setDead(); } 
            targetItem = null; 
        } 
    } 
 
    private boolean tryEquipGear(ItemStack stack) { 
        Item item = stack.getItem(); 
        if (item instanceof ItemArmor) { 
            EntityEquipmentSlot slot = ((ItemArmor) item).armorType; 
            ItemStack current = mob.getItemStackFromSlot(slot); 
            if (current.isEmpty() || getArmorValue(stack) > getArmorValue(current)) { 
                if (!current.isEmpty()) mob.entityDropItem(current, 0.2F); 
                mob.setItemStackToSlot(slot, stack.copy()); 
                return true; 
            } 
        } else if (item instanceof ItemSword || item instanceof ItemTool) { 
            ItemStack current = mob.getHeldItemMainhand(); 
            if (current.isEmpty() || getWeaponScore(stack) > getWeaponScore(current)) { 
                if (!current.isEmpty()) mob.entityDropItem(current, 0.2F); 
                mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, stack.copy()); 
                return true; 
            } 
        } else if (item instanceof ItemShield) { 
            if (mob.getHeldItemOffhand().isEmpty()) { mob.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, stack.copy()); return true; } 
        } 
        return false; 
    } 
 
    private int getArmorValue(ItemStack stack) { 
        if (stack.getItem() instanceof ItemArmor) return ((ItemArmor) stack.getItem()).damageReduceAmount + (stack.isItemEnchanted() ? 5 : 0); 
        return 0; 
    } 
 
    private float getWeaponScore(ItemStack stack) { 
        Item item = stack.getItem(); 
        float bonus = stack.isItemEnchanted() ? 4.0F : 0.0F; 
        if (item instanceof ItemSword) return ((ItemSword) item).getAttackDamage() + bonus; 
        if (item instanceof ItemTool) return 2.0F + bonus; 
        return 0.0F; 
    } 
} 
