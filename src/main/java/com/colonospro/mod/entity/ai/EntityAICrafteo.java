package com.colonospro.mod.entity.ai;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.world.AlmacenAldeaData;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAICrafteo extends EntityAIBase {
    private final EntityColono a; private EntityColono dest;
    private ItemStack itemObjetivo = ItemStack.EMPTY, itemExtraFlechas = ItemStack.EMPTY, itemViejo = ItemStack.EMPTY;
    private Item matConsumir = null; private int matCant = 0, fase = 0, ticksMesa = 0, cd = 0;
    public EntityAICrafteo(EntityColono a) { this.a = a; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        if (a.getProfesion() != EntityColono.Profesion.CRAFTEO || !a.puedeTrabajar() || a.getTrabajoPos() == null) return false;
        if (!(a.world.getBlockState(a.getTrabajoPos()).getBlock() instanceof BlockWorkbench)) return false;
        if (dest != null && dest.isEntityAlive() && !itemObjetivo.isEmpty()) return true;
        if (cd-- > 0) return false;
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (!al.tieneAlmacen()) { cd = 40; return false; }
        for (EntityColono c : a.world.getEntitiesWithinAABB(EntityColono.class, a.getEntityBoundingBox().grow(40.0D))) {
            if (c == a) continue;
            EntityColono.Profesion p = c.getProfesion(); ItemStack mano = c.getHeldItemMainhand();
            if (p == EntityColono.Profesion.FARMER && buscarMejorHerramienta(al, c, mano, Items.DIAMOND_HOE, Items.IRON_HOE, Items.STONE_HOE, Items.WOODEN_HOE, 2)) return true;
            if (p == EntityColono.Profesion.MINERO && buscarMejorHerramienta(al, c, mano, Items.DIAMOND_PICKAXE, Items.IRON_PICKAXE, Items.STONE_PICKAXE, Items.WOODEN_PICKAXE, 3)) return true;
            if (p == EntityColono.Profesion.TALAR && buscarMejorHerramienta(al, c, mano, Items.DIAMOND_AXE, Items.IRON_AXE, Items.STONE_AXE, Items.WOODEN_AXE, 3)) return true;
            if (p == EntityColono.Profesion.GUARDIA) {
                if (mano.isEmpty() && al.contarItem(a.world, Items.STRING, 32767) >= 3) { dest = c; itemObjetivo = new ItemStack(Items.BOW); itemExtraFlechas = new ItemStack(Items.ARROW, 16); matConsumir = Items.STRING; matCant = 3; fase = 0; return true; }
                if (!(mano.getItem() instanceof ItemBow) && buscarMejorHerramienta(al, c, mano, Items.DIAMOND_SWORD, Items.IRON_SWORD, Items.STONE_SWORD, Items.WOODEN_SWORD, 2)) return true;
                if (c.getHeldItemOffhand().isEmpty() && al.contarItem(a.world, Items.IRON_INGOT, 32767) >= 1) { dest = c; itemObjetivo = new ItemStack(Items.SHIELD); matConsumir = Items.IRON_INGOT; matCant = 1; fase = 0; return true; }
                if (buscarMejorArmadura(al, c, EntityEquipmentSlot.HEAD, Items.DIAMOND_HELMET, Items.IRON_HELMET, 5)) return true;
                if (buscarMejorArmadura(al, c, EntityEquipmentSlot.CHEST, Items.DIAMOND_CHESTPLATE, Items.IRON_CHESTPLATE, 8)) return true;
                if (buscarMejorArmadura(al, c, EntityEquipmentSlot.LEGS, Items.DIAMOND_LEGGINGS, Items.IRON_LEGGINGS, 7)) return true;
                if (buscarMejorArmadura(al, c, EntityEquipmentSlot.FEET, Items.DIAMOND_BOOTS, Items.IRON_BOOTS, 4)) return true;
            }
        }
        cd = 40; return false;
    }
    private int nivelHerramienta(Item it) {
        if (it == Items.DIAMOND_HOE || it == Items.DIAMOND_PICKAXE || it == Items.DIAMOND_AXE || it == Items.DIAMOND_SWORD) return 4;
        if (it == Items.IRON_HOE || it == Items.IRON_PICKAXE || it == Items.IRON_AXE || it == Items.IRON_SWORD) return 3;
        if (it == Items.STONE_HOE || it == Items.STONE_PICKAXE || it == Items.STONE_AXE || it == Items.STONE_SWORD) return 2;
        if (it == Items.WOODEN_HOE || it == Items.WOODEN_PICKAXE || it == Items.WOODEN_AXE || it == Items.WOODEN_SWORD) return 1;
        return 0;
    }
    private boolean buscarMejorHerramienta(AlmacenAldeaData al, EntityColono c, ItemStack actual, Item diam, Item hier, Item pied, Item mad, int cant) {
        int nv = nivelHerramienta(actual.getItem());
        if (nv < 4 && al.contarItem(a.world, Items.DIAMOND, 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(diam); matConsumir = Items.DIAMOND; matCant = cant; fase = 0; return true; }
        if (nv < 3 && al.contarItem(a.world, Items.IRON_INGOT, 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(hier); matConsumir = Items.IRON_INGOT; matCant = cant; fase = 0; return true; }
        if (nv < 2 && al.contarItem(a.world, Item.getItemFromBlock(Blocks.COBBLESTONE), 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(pied); matConsumir = Item.getItemFromBlock(Blocks.COBBLESTONE); matCant = cant; fase = 0; return true; }
        if (nv < 1 && al.contarItem(a.world, Item.getItemFromBlock(Blocks.PLANKS), 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(mad); matConsumir = Item.getItemFromBlock(Blocks.PLANKS); matCant = cant; fase = 0; return true; }
        return false;
    }
    private boolean buscarMejorArmadura(AlmacenAldeaData al, EntityColono c, EntityEquipmentSlot sl, Item diam, Item hier, int cant) {
        Item act = c.getItemStackFromSlot(sl).getItem(); int nv = (act == diam) ? 2 : ((act == hier) ? 1 : 0);
        if (nv < 2 && al.contarItem(a.world, Items.DIAMOND, 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(diam); matConsumir = Items.DIAMOND; matCant = cant; fase = 0; return true; }
        if (nv < 1 && al.contarItem(a.world, Items.IRON_INGOT, 32767) >= cant) { dest = c; itemObjetivo = new ItemStack(hier); matConsumir = Items.IRON_INGOT; matCant = cant; fase = 0; return true; }
        return false;
    }
    @Override public void updateTask() {
        if (dest == null || !dest.isEntityAlive()) { reset(); return; }
        AlmacenAldeaData al = AlmacenAldeaData.get(a.world);
        if (fase == 0) {
            BlockPos cf = al.getCofreMasCercano(new BlockPos(a)); if (cf == null) { reset(); return; }
            if (a.getDistanceSq(cf) > 5.5D) a.getNavigator().tryMoveToXYZ(cf.getX() + 0.5, cf.getY() + 0.5, cf.getZ() + 0.5, 1.05D);
            else { a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND); ItemStack ext = al.extraerItem(a.world, matConsumir, 32767, matCant); if (!ext.isEmpty()) { ticksMesa = 0; fase = 1; } else { reset(); cd = 40; } }
        } else if (fase == 1) {
            BlockPos mesa = a.getTrabajoPos();
            if (a.getDistanceSq(mesa) > 5.5D) a.getNavigator().tryMoveToXYZ(mesa.getX() + 0.5, mesa.getY() + 1.0, mesa.getZ() + 0.5, 1.05D);
            else { a.getNavigator().clearPath(); if (ticksMesa % 8 == 0) a.swingArm(EnumHand.MAIN_HAND); if (++ticksMesa >= 25) { a.setHeldItem(EnumHand.MAIN_HAND, itemObjetivo); fase = 2; } }
        } else if (fase == 2) {
            if (a.getDistanceSq(dest) > 4.5D) a.getNavigator().tryMoveToEntityLiving(dest, 1.1D);
            else {
                a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND);
                EntityEquipmentSlot sl = itemObjetivo.getItem() instanceof ItemShield ? EntityEquipmentSlot.OFFHAND : (itemObjetivo.getItem() instanceof ItemArmor ? ((ItemArmor)itemObjetivo.getItem()).armorType : EntityEquipmentSlot.MAINHAND);
                itemViejo = dest.getItemStackFromSlot(sl).copy(); dest.setItemStackToSlot(sl, itemObjetivo.copy());
                if (!itemExtraFlechas.isEmpty()) { dest.inventarioExtra.addItem(itemExtraFlechas.copy()); itemExtraFlechas = ItemStack.EMPTY; }
                a.setHeldItem(EnumHand.MAIN_HAND, itemViejo); a.ganarExperiencia(25);
                if (!itemViejo.isEmpty()) fase = 3; else { reset(); cd = 20; }
            }
        } else if (fase == 3) {
            BlockPos cf = al.getCofreMasCercano(new BlockPos(a)); if (cf == null) { reset(); return; }
            if (a.getDistanceSq(cf) > 5.5D) a.getNavigator().tryMoveToXYZ(cf.getX() + 0.5, cf.getY() + 0.5, cf.getZ() + 0.5, 1.05D);
            else { a.getNavigator().clearPath(); a.swingArm(EnumHand.MAIN_HAND); al.depositarItem(a.world, itemViejo); a.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY); reset(); cd = 20; }
        }
    }
    private void reset() { dest = null; itemObjetivo = ItemStack.EMPTY; itemExtraFlechas = ItemStack.EMPTY; itemViejo = ItemStack.EMPTY; matConsumir = null; fase = 0; }
}
