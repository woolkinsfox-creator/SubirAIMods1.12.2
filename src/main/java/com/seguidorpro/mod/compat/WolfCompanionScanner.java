package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import java.util.List;

public class WolfCompanionScanner {
    public static void gestionarLobos(EntitySeguidor s, String duenoNombre, boolean quieto) {
        List<EntityWolf> lobos = s.world.getEntitiesWithinAABB(EntityWolf.class, s.getEntityBoundingBox().grow(16.0D));
        for (EntityWolf w : lobos) {
            if (w.isTamed() && w.getOwnerId() != null && w.getOwnerId().equals(s.getDuenoUUID())) {
                w.setSitting(quieto);
            } else if (!w.isTamed() && !quieto) {
                for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
                    ItemStack st = s.mochila.getStackInSlot(i);
                    if (!st.isEmpty() && st.getItem() == Items.BONE) {
                        if (s.getDistanceSq(w) <= 9.0D && s.getDuenoUUID() != null) {
                            st.shrink(1);
                            s.swingArm(EnumHand.MAIN_HAND);
                            w.setTamed(true);
                            w.setOwnerId(s.getDuenoUUID());
                            w.setHealth(20.0F);
                            s.world.setEntityState(w, (byte) 7);
                        } else {
                            s.getNavigator().tryMoveToEntityLiving(w, 1.1D);
                        }
                        break;
                    }
                }
            }
        }
    }
}
