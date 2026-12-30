package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentString;
import java.util.List;
import java.util.UUID;

public class MascotaScanner {
    private static long ultimoAviso = 0L;

    public static boolean esMascotaDelDueno(Entity e, UUID duenoId) {
        if (duenoId == null || e == null || e instanceof EntitySeguidor) return false;
        if (e instanceof EntityTameable) {
            EntityTameable tame = (EntityTameable) e;
            return tame.isTamed() && duenoId.equals(tame.getOwnerId());
        }
        if (e instanceof IEntityOwnable) {
            UUID owner = ((IEntityOwnable) e).getOwnerId();
            return duenoId.equals(owner);
        }
        if (e instanceof AbstractHorse) {
            AbstractHorse horse = (AbstractHorse) e;
            return horse.isTame() && duenoId.equals(horse.getOwnerUniqueId());
        }
        return false;
    }

    public static boolean esItemCuracionPara(EntityLivingBase mascota, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (mascota instanceof EntityAnimal) {
            if (((EntityAnimal) mascota).isBreedingItem(stack)) return true;
        }
        if (mascota instanceof EntityWolf) {
            return stack.getItem() instanceof ItemFood && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat();
        }
        if (mascota instanceof EntityOcelot) {
            return stack.getItem() == Items.FISH;
        }
        if (mascota instanceof AbstractHorse) {
            return stack.getItem() == Items.WHEAT || stack.getItem() == Items.APPLE || stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.SUGAR;
        }
        return stack.getItem() instanceof ItemFood || stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.POTIONITEM;
    }

    public static void revisarMascotas(EntitySeguidor seguidor) {
        UUID duenoId = seguidor.getDuenoUUID();
        if (duenoId == null) return;

        AxisAlignedBB rango = seguidor.getEntityBoundingBox().grow(24.0D);
        List<EntityLivingBase> entidades = seguidor.world.getEntitiesWithinAABB(EntityLivingBase.class, rango);

        for (EntityLivingBase ent : entidades) {
            if (!ent.isEntityAlive() || !esMascotaDelDueno(ent, duenoId)) continue;

            // 1. Defender mascota si alguien la ataca
            EntityLivingBase atacante = ent.getRevengeTarget();
            if (atacante != null && atacante.isEntityAlive() && !(atacante instanceof EntityPlayer) && !(atacante instanceof EntitySeguidor)) {
                seguidor.setAttackTarget(atacante);
            }

            // 2. Curar mascota si esta herida
            if (ent.getHealth() < ent.getMaxHealth()) {
                int slotCuracion = -1;
                for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
                    ItemStack st = seguidor.mochila.getStackInSlot(i);
                    if (esItemCuracionPara(ent, st)) {
                        slotCuracion = i;
                        break;
                    }
                }

                if (slotCuracion != -1) {
                    if (seguidor.getDistanceSq(ent) > 6.0D) {
                        seguidor.getNavigator().tryMoveToEntityLiving(ent, 1.25D);
                    } else {
                        ItemStack comida = seguidor.mochila.getStackInSlot(slotCuracion);
                        comida.shrink(1);
                        ent.heal(4.0F);
                        EntityPlayer dueno = seguidor.getDueno();
                        if (dueno != null) {
                            dueno.sendMessage(new TextComponentString(seguidor.getCustomNameTag() + " curo a tu mascota " + ent.getName() + "."));
                        }
                    }
                } else {
                    long ahora = System.currentTimeMillis();
                    if (ahora - ultimoAviso > 15000L) {
                        ultimoAviso = ahora;
                        EntityPlayer dueno = seguidor.getDueno();
                        if (dueno != null) {
                            dueno.sendMessage(new TextComponentString(seguidor.getCustomNameTag() + ": Tu mascota " + ent.getName() + " esta herida y no tengo comida/medicina para curarla."));
                        }
                    }
                }
            }
        }
    }
}
