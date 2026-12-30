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
import java.util.UUID;

public class WolfCompanionScanner {

    public static void actualizarLobos(EntitySeguidor seg) {
        if (seg == null || seg.world == null || seg.world.isRemote) return;
        if (seg.ticksExisted % 20 != 0) return;

        UUID duenoId = seg.getDuenoUUID();
        if (duenoId == null) return;

        AxisAlignedBB box = seg.getEntityBoundingBox().grow(14.0D);
        List<EntityWolf> lobos = seg.world.getEntitiesWithinAABB(EntityWolf.class, box);
        boolean quieto = (seg.getModo() == 1);

        for (EntityWolf lobo : lobos) {
            if (lobo.isDead) continue;

            if (lobo.isTamed()) {
                if (duenoId.equals(lobo.getOwnerId())) {
                    if (quieto) {
                        if (!lobo.isSitting()) {
                            lobo.getAISit().setSitting(true);
                            lobo.setSitting(true);
                            lobo.getNavigator().clearPath();
                        }
                    } else {
                        if (lobo.isSitting()) {
                            lobo.getAISit().setSitting(false);
                            lobo.setSitting(false);
                        }
                        EntityLivingBase amenaza = seg.getAttackTarget();
                        if (amenaza == null) amenaza = seg.getRevengeTarget();
                        if (amenaza != null && amenaza.isEntityAlive() && !(amenaza instanceof EntityPlayer) && !(amenaza instanceof EntitySeguidor)) {
                            lobo.setAttackTarget(amenaza);
                        } else if (lobo.getDistanceSq(seg) > 36.0D && lobo.getAttackTarget() == null) {
                            lobo.getNavigator().tryMoveToEntityLiving(seg, 1.2D);
                        }
                    }
                }
            } else if (!lobo.isAngry() && !quieto) {
                if (consumirHueso(seg)) {
                    seg.swingArm(EnumHand.MAIN_HAND);
                    lobo.setTamed(true);
                    lobo.getNavigator().clearPath();
                    lobo.setAttackTarget(null);
                    lobo.getAISit().setSitting(false);
                    lobo.setHealth(20.0F);
                    lobo.setOwnerId(duenoId);
                    if (seg.world instanceof WorldServer) {
                        ((WorldServer) seg.world).spawnParticle(
                            EnumParticleTypes.HEART,
                            lobo.posX, lobo.posY + 0.8D, lobo.posZ,
                            7, 0.3D, 0.3D, 0.3D, 0.0D
                        );
                    }
                }
            }
        }
    }

    private static boolean consumirHueso(EntitySeguidor seg) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() == Items.BONE) {
                st.shrink(1);
                if (st.isEmpty()) seg.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return true;
            }
        }
        return UsefulBackpacksScanner.extraerHuesosDeMochilas(seg);
    }
}
