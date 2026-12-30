package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.List;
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
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class EntityAICrafteo extends EntityAIBase {
    private final EntityColono artesano;
    private EntityColono destinatario;
    private ItemStack itemFabricado = ItemStack.EMPTY;
    private int cooldown = 0;

    public EntityAICrafteo(EntityColono artesano) { this.artesano = artesano; this.setMutexBits(3); }

    @Override
    public boolean shouldExecute() {
        if (artesano.getProfesion() != EntityColono.Profesion.CRAFTEO || !artesano.puedeTrabajar() || artesano.getTrabajoPos() == null) return false;
        if (!tieneTallerCompleto()) return false;
        if (!itemFabricado.isEmpty() && destinatario != null) return true;
        if (cooldown > 0) { cooldown--; return false; }
        return buscarNecesidadYCraftear();
    }

    private boolean tieneTallerCompleto() {
        BlockPos centro = artesano.getTrabajoPos();
        boolean tieneCofre = false, tieneMesa = false;
        for (int x = -4; x <= 4; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos p = centro.add(x, y, z);
                    if (artesano.world.getTileEntity(p) instanceof TileEntityChest) tieneCofre = true;
                    if (artesano.world.getBlockState(p).getBlock() instanceof BlockWorkbench) tieneMesa = true;
                }
            }
        }
        return tieneCofre && tieneMesa;
    }

    private boolean buscarNecesidadYCraftear() {
        List<EntityColono> colonos = artesano.world.getEntitiesWithinAABB(EntityColono.class, artesano.getEntityBoundingBox().grow(32.0D));
        AlmacenAldeaData almacen = AlmacenAldeaData.get(artesano.world);
        for (EntityColono c : colonos) {
            if (c == artesano) continue;
            ItemStack mano = c.getHeldItemMainhand();
            EntityColono.Profesion prof = c.getProfesion();
            if (prof == EntityColono.Profesion.FARMER && !(mano.getItem() instanceof ItemHoe) && consumirMateriales(almacen, 2)) {
                itemFabricado = new ItemStack(Items.IRON_HOE); destinatario = c; return true;
            } else if (prof == EntityColono.Profesion.MINERO && !(mano.getItem() instanceof ItemPickaxe) && consumirMateriales(almacen, 3)) {
                itemFabricado = new ItemStack(Items.IRON_PICKAXE); destinatario = c; return true;
            } else if (prof == EntityColono.Profesion.TALAR && !(mano.getItem() instanceof ItemAxe) && consumirMateriales(almacen, 3)) {
                itemFabricado = new ItemStack(Items.IRON_AXE); destinatario = c; return true;
            } else if (prof == EntityColono.Profesion.GUARDIA) {
                if (!(mano.getItem() instanceof ItemSword) && consumirMateriales(almacen, 2)) {
                    itemFabricado = new ItemStack(Items.IRON_SWORD); destinatario = c; return true;
                } else if (!(c.getHeldItemOffhand().getItem() instanceof ItemShield) && consumirMateriales(almacen, 1)) {
                    itemFabricado = new ItemStack(Items.SHIELD); destinatario = c; return true;
                }
            }
        }
        cooldown = 100;
        return false;
    }

    private boolean consumirMateriales(AlmacenAldeaData almacen, int cant) {
        if (!almacen.extraerItem(artesano.world, Items.IRON_INGOT, cant).isEmpty()) return true;
        return !almacen.extraerItem(artesano.world, Item.getItemFromBlock(Blocks.PLANKS), cant).isEmpty();
    }

    @Override
    public void updateTask() {
        if (destinatario == null || itemFabricado.isEmpty()) return;
        artesano.setHeldItem(EnumHand.MAIN_HAND, itemFabricado);
        if (artesano.getDistanceSq(destinatario) > 4.0D) {
            artesano.getNavigator().tryMoveToEntityLiving(destinatario, 1.1D);
        } else {
            artesano.getNavigator().clearPath();
            artesano.swingArm(EnumHand.MAIN_HAND);
            if (itemFabricado.getItem() instanceof ItemShield) destinatario.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, itemFabricado.copy());
            else destinatario.setHeldItem(EnumHand.MAIN_HAND, itemFabricado.copy());
            artesano.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
            artesano.ganarExperiencia(20);
            itemFabricado = ItemStack.EMPTY; destinatario = null; cooldown = 60;
        }
    }
}
