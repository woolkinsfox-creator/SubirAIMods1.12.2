package com.baculopets.mod.network;

import com.baculopets.mod.client.GuiEquipoMascota;
import com.baculopets.mod.inventory.ContainerEquipoMascota;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int GUI_EQUIPO_ID = 1;

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == GUI_EQUIPO_ID) {
            Entity entity = world.getEntityByID(x);
            if (entity instanceof EntityLiving) {
                return new ContainerEquipoMascota(player.inventory, (EntityLiving) entity);
            }
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == GUI_EQUIPO_ID) {
            Entity entity = world.getEntityByID(x);
            if (entity instanceof EntityLiving) {
                return new GuiEquipoMascota(player.inventory, (EntityLiving) entity);
            }
        }
        return null;
    }
}
