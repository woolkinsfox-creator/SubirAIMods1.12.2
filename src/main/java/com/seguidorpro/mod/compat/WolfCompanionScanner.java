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

    public static void gestionarLobos(EntitySeguidor seg, EntityPlayer dueno, boolean modoQuieto) {
        if (seg.world.isRemote || dueno == null) return;

        AxisAlignedBB area = seg.getEntityBoundingBox().grow(14.0D, 6.0D, 14.0D);
        List<EntityWolf> lobos = seg.world.getEntitiesWithinAABB(EntityWolf.class, area);

        for (EntityWolf lobo : lobos) {
            if (!lobo.isEntityAlive()) continue;

            if (!lobo.isTamed() && !lobo.isAngry() && !modoQuieto) {
                if (tieneHueso(seg)) {
                    if (seg.getDistanceSq(lobo) > 6.0D) {
                        seg.getNavigator().tryMoveToEntityLiving(lobo, 1.2D);
                    } else if (consumirHueso(seg)) {
                        seg.swingArm(EnumHand.MAIN_HAND);
                        if (seg.world.rand.nextInt(3) == 0) {
                            lobo.setTamedBy(dueno);
                            lobo.getNavigator().clearPath();
                            lobo.setAttackTarget(null);
                            lobo.setSitting(false);
                            lobo.setHealth(20.0F);
                            lobo.getEntityData().setUniqueId("SeguidorLoboOwner", seg.getUniqueID());
                            mostrarParticulas(seg, lobo, EnumParticleTypes.HEART);
                        } else {
                            mostrarParticulas(seg, lobo, EnumParticleTypes.SMOKE_NORMAL);
                        }
                    }
                    break;
                }
            } else if (lobo.isTamed() && esLoboDelSeguidor(seg, lobo, dueno)) {
                if (modoQuieto) {
                    if (!lobo.isSitting()) {
                        lobo.setSitting(true);
                        lobo.getNavigator().clearPath();
                        lobo.setAttackTarget(null);
                    }
                } else {
                    if (lobo.isSitting()) {
                        lobo.setSitting(false);
                    }
                    EntityLivingBase objetivoSeg = seg.getAttackTarget();
                    EntityLivingBase atacanteSeg = seg.getRevengeTarget();
                    if (objetivoSeg != null && objetivoSeg.isEntityAlive() && !(objetivoSeg instanceof EntityPlayer)) {
                        lobo.setAttackTarget(objetivoSeg);
                    } else if (atacanteSeg != null && atacanteSeg.isEntityAlive() && !(atacanteSeg instanceof EntityPlayer)) {
                        lobo.setAttackTarget(atacanteSeg);
                    } else if (lobo.getAttackTarget() == null && lobo.getDistanceSq(seg) > 25.0D) {
                        lobo.getNavigator().tryMoveToEntityLiving(seg, 1.25D);
                    }
                }
            }
        }
    }

    private static boolean esLoboDelSeguidor(EntitySeguidor seg, EntityWolf lobo, EntityPlayer dueno) {
        if (lobo.getEntityData().hasUniqueId("SeguidorLoboOwner")) {
            UUID id = lobo.getEntityData().getUniqueId("SeguidorLoboOwner");
            return id != null && id.equals(seg.getUniqueID());
        }
        return lobo.isOwner(dueno);
    }

    private static boolean tieneHueso(EntitySeguidor seg) {
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() == Items.BONE) return true;
        }
        return UsefulBackpacksScanner.tieneItemEnMochilas(seg, Items.BONE.getClass());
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
        ItemStack deBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
            @Override
            public double score(ItemStack st) {
                return st.getItem() == Items.BONE ? 10.0D : -1.0D;
            }
        }, 0.0D, true);
        return !deBp.isEmpty();
    }

    private static void mostrarParticulas(EntitySeguidor seg, EntityWolf lobo, EnumParticleTypes tipo) {
        if (seg.world instanceof WorldServer) {
            ((WorldServer) seg.world).spawnParticle(tipo, lobo.posX, lobo.posY + 0.6D, lobo.posZ, 7, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }
}
