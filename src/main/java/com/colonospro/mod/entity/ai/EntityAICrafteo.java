package com.colonospro.mod.entity.ai;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.world.AlmacenAldeaData;
import java.util.*;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.item.crafting.*;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAICrafteo extends EntityAIBase {
    private final EntityColono a; private EntityColono dest;
    private ItemStack itemObjetivo = ItemStack.EMPTY, itemViejo = ItemStack.EMPTY;
    private IRecipe recetaUsar = null; private int fase = 0, ticksMesa = 0, cd = 0;
    public EntityAICrafteo(EntityColono a) { this.a = a; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (a.getProfesion() != EntityColono.Profesion.CRAFTEO || !a.puedeTrabajar() || a.getTrabajoPos() == null) return false;
        if (!(a.world.getBlockState(a.getTrabajoPos()).getBlock() instanceof BlockWorkbench)) return false;
        if (dest != null && dest.isEntityAlive() && !itemObjetivo.isEmpty()) return true;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (!al.tieneAlmacen()) { cd = 50; return false; }
        EntityEquipmentSlot[] armorSlots = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};
        for (EntityColono c : a.world.getEntitiesWithinAABB(EntityColono.class, a.getEntityBoundingBox().grow(45.0D))) {
            if (c == a) continue;
            EntityColono.Profesion p = c.getProfesion();
            ItemStack mano = c.getHeldItemMainhand();
            if (p == EntityColono.Profesion.FARMER && buscarMejorEquipo(al, c, ItemHoe.class, mano, null)) return true;
            if (p == EntityColono.Profesion.MINERO && buscarMejorEquipo(al, c, ItemPickaxe.class, mano, null)) return true;
            if (p == EntityColono.Profesion.TALAR && buscarMejorEquipo(al, c, ItemAxe.class, mano, null)) return true;
            if (p == EntityColono.Profesion.GUARDIA) {
                if (buscarMejorEquipo(al, c, ItemSword.class, mano, null)) return true;
                if (buscarMejorEquipo(al, c, ItemShield.class, c.getHeldItemOffhand(), EntityEquipmentSlot.OFFHAND)) return true;
                for (EntityEquipmentSlot sl : armorSlots) {
                    if (buscarMejorEquipo(al, c, ItemArmor.class, c.getItemStackFromSlot(sl), sl)) return true;
                }
            }
        }
        cd = 50; return false;
    }
    private int getPuntaje(ItemStack s) {
        if (s.isEmpty()) return -1;
        Item it = s.getItem();
        if (it instanceof ItemTool) return (int)(((ItemTool)it).getToolMaterial().getAttackDamage() * 10 + it.getMaxDamage(s) / 50);
        if (it instanceof ItemSword) return (int)(((ItemSword)it).getAttackDamage() * 10 + it.getMaxDamage(s) / 50);
        if (it instanceof ItemArmor) return ((ItemArmor)it).damageReduceAmount * 20 + it.getMaxDamage(s) / 50;
        if (it instanceof ItemShield) return 10;
        return 1;
    }
    private boolean buscarMejorEquipo(AlmacenAldeaData al, EntityColono c, Class<?> tipo, ItemStack actual, EntityEquipmentSlot slot) {
        int puntajeActual = getPuntaje(actual);
        IRecipe mejorReceta = null; ItemStack mejorRes = ItemStack.EMPTY; int mejorPuntaje = puntajeActual;
        for (IRecipe rec : CraftingManager.REGISTRY) {
            ItemStack out = rec.getRecipeOutput();
            if (out.isEmpty() || !tipo.isInstance(out.getItem())) continue;
            if (slot != null && out.getItem() instanceof ItemArmor && ((ItemArmor)out.getItem()).armorType != slot) continue;
            int pts = getPuntaje(out);
            if (pts > mejorPuntaje && tieneIngredientes(al, rec)) { mejorPuntaje = pts; mejorReceta = rec; mejorRes = out.copy(); }
        }
        if (mejorReceta != null) { dest = c; recetaUsar = mejorReceta; itemObjetivo = mejorRes; fase = 0; return true; }
        return false;
    }
    private boolean tieneIngredientes(AlmacenAldeaData al, IRecipe rec) {
        Map<Item, Integer> req = new HashMap<>();
        for (Ingredient ing : rec.getIngredients()) {
            ItemStack[] arr = ing.getMatchingStacks();
            if (arr.length == 0) continue;
            Item it = arr[0].getItem();
            req.put(it, req.getOrDefault(it, 0) + 1);
        }
        if (req.isEmpty()) return false;
        for (Map.Entry<Item, Integer> e : req.entrySet()) if (al.contarItem(a.world, e.getKey(), 32767) < e.getValue()) return false;
        return true;
    }
    @Override public void updateTask() {
        if (dest == null || !dest.isEntityAlive()) { reset(); return; }
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (fase == 0) {
            BlockPos cf = al.getCofreMasCercano(new BlockPos(a));
            if (cf == null) { reset(); return; }
            if (a.getDistanceSq(cf) > 5.5D || !a.puedeAlcanzarBloque(cf)) a.getNavigator().tryMoveToXYZ(cf.getX() + 0.5, cf.getY() + 0.5, cf.getZ() + 0.5, 1.05D);
            else {
                a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND);
                if (recetaUsar != null && tieneIngredientes(al, recetaUsar)) {
                    for (Ingredient ing : recetaUsar.getIngredients()) { ItemStack[] arr = ing.getMatchingStacks(); if (arr.length > 0) al.extraerItem(a.world, arr[0].getItem(), 32767, 1); }
                    ticksMesa = 0; fase = 1;
                } else { reset(); cd = 50; }
            }
        } else if (fase == 1) {
            BlockPos mesa = a.getTrabajoPos();
            if (a.getDistanceSq(mesa) > 5.5D || !a.puedeAlcanzarBloque(mesa)) a.getNavigator().tryMoveToXYZ(mesa.getX() + 0.5, mesa.getY() + 1.0, mesa.getZ() + 0.5, 1.05D);
            else {
                a.getNavigator().clearPath(); if (ticksMesa % 8 == 0) a.swingArm(EnumHand.MAIN_HAND);
                if (++ticksMesa >= 30) { a.setHeldItem(EnumHand.MAIN_HAND, itemObjetivo); fase = 2; }
            }
        } else if (fase == 2) {
            if (a.getDistanceSq(dest) > 4.5D) a.getNavigator().tryMoveToEntityLiving(dest, 1.1D);
            else {
                a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND);
                EntityEquipmentSlot sl = itemObjetivo.getItem() instanceof ItemShield ? EntityEquipmentSlot.OFFHAND : (itemObjetivo.getItem() instanceof ItemArmor ? ((ItemArmor)itemObjetivo.getItem()).armorType : EntityEquipmentSlot.MAINHAND);
                itemViejo = dest.getItemStackFromSlot(sl).copy();
                dest.setItemStackToSlot(sl, itemObjetivo.copy());
                a.setHeldItem(EnumHand.MAIN_HAND, itemViejo);
                a.ganarExperiencia(25);
                if (!itemViejo.isEmpty()) { fase = 3; } else { reset(); cd = 25; }
            }
        } else if (fase == 3) {
            BlockPos cf = al.getCofreMasCercano(new BlockPos(a));
            if (cf == null) { reset(); return; }
            if (a.getDistanceSq(cf) > 5.5D) a.getNavigator().tryMoveToXYZ(cf.getX() + 0.5, cf.getY() + 0.5, cf.getZ() + 0.5, 1.05D);
            else { a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND); al.depositarItem(a.world, itemViejo); a.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY); reset(); cd = 25; }
        }
    }
    private void reset() { dest = null; recetaUsar = null; itemObjetivo = ItemStack.EMPTY; itemViejo = ItemStack.EMPTY; fase = 0; }
}
