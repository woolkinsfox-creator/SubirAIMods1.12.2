package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import java.util.List;
import java.util.UUID;

public class WolfCompanionScanner {

    public static void gestionarLobos(EntitySeguidor seguidor, EntityPlayer dueno, boolean debeSentarse) {
        if (seguidor == null || seguidor.world.isRemote) return;
        UUID idSeguidor = seguidor.getUniqueID();

        AxisAlignedBB box = seguidor.getEntityBoundingBox().grow(18.0D);
        List<EntityWolf> lobos = seguidor.world.getEntitiesWithinAABB(EntityWolf.class, box);

        for (EntityWolf lobo : lobos) {
            if (lobo.isDead) continue;

            if (lobo.isTamed() && idSeguidor.equals(lobo.getOwnerId())) {
                if (debeSentarse) {
                    if (!lobo.isSitting()) {
                        lobo.setSitting(true);
                        lobo.getNavigator().clearPath();
                        lobo.setAttackTarget(null);
                    }
                } else {
                    if (lobo.isSitting()) {
                        lobo.setSitting(false);
                    }
                    if (seguidor.getAttackTarget() != null && lobo.getAttackTarget() == null) {
                        lobo.setAttackTarget(seguidor.getAttackTarget());
                    } else if (lobo.getDistanceSq(seguidor) > 36.0D && lobo.getAttackTarget() == null) {
                        lobo.getNavigator().tryMoveToEntityLiving(seguidor, 1.2D);
                    }
                }
            } else if (!lobo.isTamed() && !lobo.isAngry() && !debeSentarse) {
                ItemStack hueso = buscarYConsumirHueso(seguidor);
                if (!hueso.isEmpty()) {
                    seguidor.swingArm(EnumHand.MAIN_HAND);
                    if (seguidor.getDistanceSq(lobo) > 9.0D) {
                        seguidor.getNavigator().tryMoveToEntityLiving(lobo, 1.2D);
                        seguidor.guardarEnMochila(hueso);
                    } else {
                        lobo.setTamed(true);
                        lobo.setOwnerId(idSeguidor);
                        lobo.setHealth(20.0F);
                        lobo.setSitting(false);
                        lobo.getNavigator().clearPath();
                        lobo.playSound(SoundEvents.ENTITY_WOLF_AMBIENT, 1.0F, 1.0F);
                        if (seguidor.world instanceof WorldServer) {
                            ((WorldServer) seguidor.world).spawnParticle(
                                    EnumParticleTypes.HEART,
                                    lobo.posX, lobo.posY + 1.0D, lobo.posZ,
                                    7, 0.3D, 0.3D, 0.3D, 0.0D
                            );
                        }
                        if (dueno != null) {
                            String idioma = LangHelper.getLang(dueno);
                            dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "tamed_wolf", seguidor.getCustomNameTag())));
                        }
                    }
                    break;
                }
            }
        }
    }

    public static void sentarLobos(EntitySeguidor seguidor, boolean sentar) {
        if (seguidor == null || seguidor.world.isRemote) return;
        UUID idSeguidor = seguidor.getUniqueID();
        AxisAlignedBB box = seguidor.getEntityBoundingBox().grow(24.0D);
        List<EntityWolf> lobos = seguidor.world.getEntitiesWithinAABB(EntityWolf.class, box);
        for (EntityWolf lobo : lobos) {
            if (!lobo.isDead && lobo.isTamed() && idSeguidor.equals(lobo.getOwnerId())) {
                lobo.setSitting(sentar);
                if (sentar) {
                    lobo.getNavigator().clearPath();
                    lobo.setAttackTarget(null);
                }
            }
        }
    }

    private static ItemStack buscarYConsumirHueso(EntitySeguidor seguidor) {
        ItemStack off = seguidor.equipo.getStackInSlot(5);
        if (!off.isEmpty() && off.getItem() == Items.BONE) {
            ItemStack res = off.splitStack(1);
            if (off.isEmpty()) seguidor.equipo.setInventorySlotContents(5, ItemStack.EMPTY);
            return res;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() == Items.BONE) {
                ItemStack res = st.splitStack(1);
                if (st.isEmpty()) seguidor.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return res;
            }
        }
        return UsefulBackpacksScanner.extraerHuesoDeMochilas(seguidor);
    }
}
