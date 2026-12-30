package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.EntityLivingBase;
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
        if (seguidor == null || seguidor.world.isRemote || !seguidor.isContratado() || dueno == null) return;
        UUID duenoId = dueno.getUniqueID();

        AxisAlignedBB area = seguidor.getEntityBoundingBox().grow(20.0D);
        List<EntityWolf> lobos = seguidor.world.getEntitiesWithinAABB(EntityWolf.class, area);

        for (EntityWolf lobo : lobos) {
            if (lobo == null || lobo.isDead) continue;

            if (lobo.isTamed() && duenoId.equals(lobo.getOwnerId())) {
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
                    EntityLivingBase atacanteSeguidor = seguidor.getRevengeTarget();
                    EntityLivingBase objetivoSeguidor = seguidor.getAttackTarget();
                    EntityLivingBase amenaza = objetivoSeguidor != null ? objetivoSeguidor : atacanteSeguidor;

                    if (amenaza != null && amenaza != lobo && !(amenaza instanceof EntityPlayer) && !(amenaza instanceof EntitySeguidor)) {
                        lobo.setAttackTarget(amenaza);
                    } else if (lobo.getAttackTarget() == null && lobo.getDistanceSq(seguidor) > 36.0D) {
                        lobo.getNavigator().tryMoveToEntityLiving(seguidor, 1.35D);
                    }
                }
            } else if (!lobo.isTamed() && !lobo.isAngry() && !debeSentarse) {
                if (tieneHueso(seguidor)) {
                    if (seguidor.getDistanceSq(lobo) > 9.0D) {
                        seguidor.getNavigator().tryMoveToEntityLiving(lobo, 1.25D);
                    } else {
                        consumirUnHueso(seguidor);
                        seguidor.swingArm(EnumHand.MAIN_HAND);
                        if (seguidor.world.rand.nextInt(3) == 0) {
                            lobo.setTamedBy(dueno);
                            lobo.getNavigator().clearPath();
                            lobo.setAttackTarget(null);
                            lobo.setSitting(false);
                            lobo.setHealth(20.0F);
                            if (seguidor.world instanceof WorldServer) {
                                ((WorldServer) seguidor.world).spawnParticle(EnumParticleTypes.HEART, lobo.posX, lobo.posY + 0.8D, lobo.posZ, 7, 0.3D, 0.3D, 0.3D, 0.0D);
                            }
                            String idioma = LangHelper.getLang(dueno);
                            dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "tamed_wolf", seguidor.getCustomNameTag())));
                        } else if (seguidor.world instanceof WorldServer) {
                            ((WorldServer) seguidor.world).spawnParticle(EnumParticleTypes.SMOKE_NORMAL, lobo.posX, lobo.posY + 0.8D, lobo.posZ, 7, 0.2D, 0.2D, 0.2D, 0.0D);
                        }
                    }
                    break;
                }
            }
        }
    }

    public static void sentarLobos(EntitySeguidor seguidor, boolean sentar) {
        if (seguidor == null || seguidor.world.isRemote) return;
        UUID duenoId = seguidor.getDuenoUUID();
        if (duenoId == null) return;
        AxisAlignedBB area = seguidor.getEntityBoundingBox().grow(24.0D);
        List<EntityWolf> lobos = seguidor.world.getEntitiesWithinAABB(EntityWolf.class, area);
        for (EntityWolf lobo : lobos) {
            if (lobo != null && lobo.isTamed() && duenoId.equals(lobo.getOwnerId())) {
                lobo.setSitting(sentar);
                if (sentar) {
                    lobo.getNavigator().clearPath();
                    lobo.setAttackTarget(null);
                }
            }
        }
    }

    private static boolean tieneHueso(EntitySeguidor seguidor) {
        if (seguidor.equipo.getStackInSlot(4).getItem() == Items.BONE) return true;
        if (seguidor.equipo.getStackInSlot(5).getItem() == Items.BONE) return true;
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (seguidor.mochila.getStackInSlot(i).getItem() == Items.BONE) return true;
        }
        return UsefulBackpacksScanner.extraerHuesosDeMochilas(seguidor);
    }

    private static void consumirUnHueso(EntitySeguidor seguidor) {
        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        if (mano.getItem() == Items.BONE) {
            mano.shrink(1);
            if (mano.isEmpty()) seguidor.equipo.setInventorySlotContents(4, ItemStack.EMPTY);
            return;
        }
        ItemStack off = seguidor.equipo.getStackInSlot(5);
        if (off.getItem() == Items.BONE) {
            off.shrink(1);
            if (off.isEmpty()) seguidor.equipo.setInventorySlotContents(5, ItemStack.EMPTY);
            return;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() == Items.BONE) {
                st.shrink(1);
                if (st.isEmpty()) seguidor.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return;
            }
        }
    }
}
