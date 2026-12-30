package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity e = world.getEntityByID(x);
        if (e instanceof EntitySeguidor && ID == 3 && ((EntitySeguidor) e).esDueno(player)) {
            return new ContainerSeguidor(player.inventory, (EntitySeguidor) e);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity e = world.getEntityByID(x);
        if (e instanceof EntitySeguidor) {
            EntitySeguidor seg = (EntitySeguidor) e;
            if (ID == 0 && !seg.isContratado()) {
                return new GuiContratar(seg);
            }
            if (ID == 1 && seg.esDueno(player)) {
                return new GuiMenuPrincipal(seg);
            }
            if (ID == 2 && seg.esDueno(player)) {
                return new GuiEditarSeguidor(seg);
            }
            if (ID == 3 && seg.esDueno(player)) {
                return new GuiInventarioSeguidor(player.inventory, seg);
            }
        }
        return null;
    }
}
