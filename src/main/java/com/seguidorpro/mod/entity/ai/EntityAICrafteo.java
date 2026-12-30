package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumHand;

public class EntityAICrafteo extends EntityAIBase {
    private final EntityColono a;
    private EntityColono dest;
    private ItemStack fab = ItemStack.EMPTY;
    private int cd = 0;
    public EntityAICrafteo(EntityColono a) { this.a = a; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (a.getProfesion() != EntityColono.Profesion.CRAFTEO || !a.puedeTrabajar() || a.getTrabajoPos() == null || !(a.world.getBlockState(a.getTrabajoPos()).getBlock() instanceof BlockWorkbench)) return false;
        if (!fab.isEmpty() && dest != null) return true;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        for (EntityColono c : a.world.getEntitiesWithinAABB(EntityColono.class, a.getEntityBoundingBox().grow(32.0D))) {
            if (c == a) continue;
            Item m = c.getHeldItemMainhand().getItem();
            EntityColono.Profesion p = c.getProfesion();
            if (p == EntityColono.Profesion.FARMER && !(m instanceof ItemHoe) && prep(al, Items.IRON_HOE, 2)) { dest = c; return true; }
            if (p == EntityColono.Profesion.MINERO && !(m instanceof ItemPickaxe) && prep(al, Items.IRON_PICKAXE, 3)) { dest = c; return true; }
            if (p == EntityColono.Profesion.TALAR && !(m instanceof ItemAxe) && prep(al, Items.IRON_AXE, 3)) { dest = c; return true; }
            if (p == EntityColono.Profesion.GUARDIA && !(m instanceof ItemSword) && prep(al, Items.IRON_SWORD, 2)) { dest = c; return true; }
            if (p == EntityColono.Profesion.GUARDIA && !(c.getHeldItemOffhand().getItem() instanceof ItemShield) && prep(al, Items.SHIELD, 1)) { dest = c; return true; }
        }
        cd = 80;
        return false;
    }
    private boolean prep(AlmacenAldeaData al, Item it, int n) {
        ItemStack y = al.extraerItem(a.world, it, 1);
        if (!y.isEmpty()) { fab = y; return true; }
        if (!al.extraerItem(a.world, Items.IRON_INGOT, n).isEmpty()) { fab = new ItemStack(it); return true; }
        if (!al.extraerItem(a.world, Item.getItemFromBlock(Blocks.PLANKS), n).isEmpty()) { fab = new ItemStack(it); return true; }
        return false;
    }
    @Override public void updateTask() {
        a.setHeldItem(EnumHand.MAIN_HAND, fab);
        if (a.getDistanceSq(dest) > 4.0D) a.getNavigator().tryMoveToEntityLiving(dest, 1.1D);
        else { a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND); if (fab.getItem() instanceof ItemShield) dest.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, fab.copy()); else dest.setHeldItem(EnumHand.MAIN_HAND, fab.copy()); a.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY); a.ganarExperiencia(20); fab = ItemStack.EMPTY; dest = null; cd = 60; }
    }
}
