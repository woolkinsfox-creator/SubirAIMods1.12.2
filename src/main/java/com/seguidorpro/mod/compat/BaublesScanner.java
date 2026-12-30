package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import java.lang.reflect.Method;

public class BaublesScanner {
    private static Boolean cargado = null;

    public static boolean isBaublesLoaded() {
        if (cargado == null) {
            cargado = Loader.isModLoaded("baubles");
        }
        return cargado;
    }

    public static void actualizarEfectosBaubles(EntitySeguidor seguidor) {
        if (!isBaublesLoaded()) return;
        try {
            Class<?> capClass = Class.forName("baubles.api.cap.BaublesCapabilities");
            Object cap = capClass.getField("CAPABILITY_ITEM_BAUBLE").get(null);
            for (int i = 0; i < 7; i++) {
                ItemStack stack = seguidor.baublesInv.getStackInSlot(i);
                if (!stack.isEmpty() && cap != null) {
                    Method hasCap = stack.getClass().getMethod("hasCapability", net.minecraftforge.common.capabilities.Capability.class, net.minecraft.util.EnumFacing.class);
                    if ((Boolean) hasCap.invoke(stack, cap, null)) {
                        Method getCap = stack.getClass().getMethod("getCapability", net.minecraftforge.common.capabilities.Capability.class, net.minecraft.util.EnumFacing.class);
                        Object ibauble = getCap.invoke(stack, cap, null);
                        if (ibauble != null) {
                            Method onWornTick = ibauble.getClass().getMethod("onWornTick", ItemStack.class, net.minecraft.entity.EntityLivingBase.class);
                            onWornTick.invoke(ibauble, stack, seguidor);
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
