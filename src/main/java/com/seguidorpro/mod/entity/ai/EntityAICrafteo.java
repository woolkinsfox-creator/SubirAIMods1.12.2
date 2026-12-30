package com.seguidorpro.mod.entity.ai;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.*;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAICrafteo extends EntityAIBase {
    private final EntityColono a; private EntityColono dest;
    private Item itemHierro, itemMadera; private int matCant = 2, fase = 0, ticksMesa = 0, cd = 0;
    private ItemStack enMano = ItemStack.EMPTY;
    public EntityAICrafteo(EntityColono a) { this.a = a; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (a.getProfesion() != EntityColono.Profesion.CRAFTEO || !a.puedeTrabajar() || a.getTrabajoPos() == null) return false;
        if (!(a.world.getBlockState(a.getTrabajoPos()).getBlock() instanceof BlockWorkbench)) return false;
        if (dest != null && dest.isEntityAlive() && (itemHierro != null || !enMano.isEmpty())) return true;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (!al.tieneAlmacen()) { cd = 60; return false; }
        for (EntityColono c : a.world.getEntitiesWithinAABB(EntityColono.class, a.getEntityBoundingBox().grow(48.0D))) {
            if (c == a) continue;
            Item m = c.getHeldItemMainhand().getItem(); EntityColono.Profesion p = c.getProfesion();
            if (p == EntityColono.Profesion.FARMER && !(m instanceof ItemHoe)) { dest = c; itemHierro = Items.IRON_HOE; itemMadera = Items.WOODEN_HOE; matCant = 2; fase = 0; return true; }
            if (p == EntityColono.Profesion.MINERO && !(m instanceof ItemPickaxe)) { dest = c; itemHierro = Items.IRON_PICKAXE; itemMadera = Items.WOODEN_PICKAXE; matCant = 3; fase = 0; return true; }
            if (p == EntityColono.Profesion.TALAR && !(m instanceof ItemAxe)) { dest = c; itemHierro = Items.IRON_AXE; itemMadera = Items.WOODEN_AXE; matCant = 3; fase = 0; return true; }
            if (p == EntityColono.Profesion.GUARDIA && !(m instanceof ItemSword)) { dest = c; itemHierro = Items.IRON_SWORD; itemMadera = Items.WOODEN_SWORD; matCant = 2; fase = 0; return true; }
            if (p == EntityColono.Profesion.GUARDIA && !(c.getHeldItemOffhand().getItem() instanceof ItemShield)) { dest = c; itemHierro = Items.SHIELD; itemMadera = Items.SHIELD; matCant = 1; fase = 0; return true; }
        }
        cd = 40; return false;
    }
    @Override public void updateTask() {
        if (dest == null || !dest.isEntityAlive()) { reset(); return; }
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (fase == 0) {
            BlockPos cofre = al.getCofreMasCercano(new BlockPos(a));
            if (cofre == null) { reset(); return; }
            if (a.getDistanceSq(cofre) > 5.0D) a.getNavigator().tryMoveToXYZ(cofre.getX() + 0.5, cofre.getY(), cofre.getZ() + 0.5, 1.05D);
            else {
                a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND);
                ItemStack h1 = al.extraerItem(a.world, itemHierro, 1); if (!h1.isEmpty()) { enMano = h1; fase = 2; return; }
                ItemStack h2 = al.extraerItem(a.world, itemMadera, 1); if (!h2.isEmpty()) { enMano = h2; fase = 2; return; }
                if (!al.extraerItem(a.world, Items.IRON_INGOT, matCant).isEmpty()) { enMano = new ItemStack(itemHierro); ticksMesa = 0; fase = 1; return; }
                if (!al.extraerItem(a.world, Item.getItemFromBlock(Blocks.PLANKS), matCant).isEmpty()) { enMano = new ItemStack(itemMadera); ticksMesa = 0; fase = 1; return; }
                reset(); cd = 60;
            }
        } else if (fase == 1) {
            BlockPos mesa = a.getTrabajoPos();
            if (a.getDistanceSq(mesa) > 4.5D) a.getNavigator().tryMoveToXYZ(mesa.getX() + 0.5, mesa.getY() + 1, mesa.getZ() + 0.5, 1.05D);
            else {
                a.getNavigator().clearPath(); a.getLookHelper().setLookPosition(mesa.getX() + 0.5, mesa.getY() + 0.5, mesa.getZ() + 0.5, 10.0F, 10.0F);
                if (ticksMesa % 8 == 0) a.swingArm(EnumHand.MAIN_HAND);
                if (++ticksMesa >= 30) { a.setHeldItem(EnumHand.MAIN_HAND, enMano); fase = 2; }
            }
        } else if (fase == 2) {
            a.setHeldItem(EnumHand.MAIN_HAND, enMano);
            if (a.getDistanceSq(dest) > 4.5D) a.getNavigator().tryMoveToEntityLiving(dest, 1.1D);
            else {
                a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND);
                if (enMano.getItem() instanceof ItemShield) dest.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, enMano.copy());
                else dest.setHeldItem(EnumHand.MAIN_HAND, enMano.copy());
                a.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY); a.ganarExperiencia(20); reset(); cd = 25;
            }
        }
    }
    private void reset() { dest = null; itemHierro = null; itemMadera = null; enMano = ItemStack.EMPTY; fase = 0; ticksMesa = 0; }
}
