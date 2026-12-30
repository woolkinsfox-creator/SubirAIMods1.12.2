package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.WorldServer;

import java.util.List;

public class WolfCompanionScanner {

    public static void gestionarLobos(EntitySeguidor seguidor, EntityPlayer dueno, boolean quieto) {
        if (seguidor == null || seguidor.world == null || seguidor.world.isRemote || dueno == null) return;

        AxisAlignedBB area = seguidor.getEntityBoundingBox().grow(16.0D);
        List<EntityWolf> lobos = seguidor.world.getEntitiesWithinAABB(EntityWolf.class, area);

        for (EntityWolf lobo : lobos) {
            if (lobo == null || lobo.isDead) continue;

            if (lobo.isTamed() && lobo.isOwner(dueno)) {
                if (quieto) {
                    if (!lobo.isSitting()) {
                        lobo.getAISit().setSitting(true);
                        lobo.setJumping(false);
                        lobo.getNavigator().clearPath();
                        lobo.setAttackTarget(null);
                    }
                } else {
                    if (lobo.isSitting()) {
                        lobo.getAISit().setSitting(false);
                    }
                    EntityLivingBase objetivoSeguidor = seguidor.getAttackTarget();
                    EntityLivingBase atacanteSeguidor = seguidor.getRevengeTarget();
                    EntityLivingBase amenaza = objetivoSeguidor != null ? objetivoSeguidor : atacanteSeguidor;
                    if (amenaza != null && !amenaza.isDead && !(amenaza instanceof EntityPlayer) && !(amenaza instanceof EntitySeguidor)) {
                        lobo.setAttackTarget(amenaza);
                    }
                }
            } else if (!lobo.isTamed() && !lobo.isAngry() && !quieto) {
                if (tieneHuesos(seguidor)) {
                    if (seguidor.getDistanceSq(lobo) > 9.0D) {
                        seguidor.getNavigator().tryMoveToEntityLiving(lobo, 1.15D);
                    } else if (consumirUnHueso(seguidor)) {
                        seguidor.swingArm(EnumHand.MAIN_HAND);
                        if (seguidor.world.rand.nextInt(3) == 0) {
                            lobo.setTamedBy(dueno);
                            lobo.getNavigator().clearPath();
                            lobo.setAttackTarget(null);
                            lobo.getAISit().setSitting(false);
                            lobo.setHealth(20.0F);
                            if (seguidor.world instanceof WorldServer) {
                                ((WorldServer) seguidor.world).spawnParticle(EnumParticleTypes.HEART, lobo.posX, lobo.posY + 0.8D, lobo.posZ, 7, 0.3D, 0.3D, 0.3D, 0.0D);
                            }
                        } else if (seguidor.world instanceof WorldServer) {
                            ((WorldServer) seguidor.world).spawnParticle(EnumParticleTypes.SMOKE_NORMAL, lobo.posX, lobo.posY + 0.8D, lobo.posZ, 5, 0.2D, 0.2D, 0.2D, 0.0D);
                        }
                    }
                }
            }
        }
    }

    private static boolean tieneHuesos(EntitySeguidor seguidor) {
        if (seguidor.equipo.getStackInSlot(4).getItem() == Items.BONE) return true;
        if (seguidor.equipo.getStackInSlot(5).getItem() == Items.BONE) return true;
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (seguidor.mochila.getStackInSlot(i).getItem() == Items.BONE) return true;
        }
        return UsefulBackpacksScanner.extraerHuesosDeMochilas(seguidor);
    }

    private static boolean consumirUnHueso(EntitySeguidor seguidor) {
        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        if (mano.getItem() == Items.BONE) {
            mano.shrink(1);
            return true;
        }
        ItemStack off = seguidor.equipo.getStackInSlot(5);
        if (off.getItem() == Items.BONE) {
            off.shrink(1);
            return true;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (st.getItem() == Items.BONE) {
                st.shrink(1);
                return true;
            }
        }
        return UsefulBackpacksScanner.extraerHuesosDeMochilas(seguidor);
    }
}
