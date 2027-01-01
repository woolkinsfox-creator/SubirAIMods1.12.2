package com.baculopets.mod.network;

import com.baculopets.mod.client.GuiEquipoMascota;
import com.baculopets.mod.client.GuiGhastMontura;
import com.baculopets.mod.entity.EntityGhastMascota;
import com.baculopets.mod.inventory.ContainerEquipoMascota;
import com.baculopets.mod.inventory.ContainerGhastMontura;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int GUI_EQUIPO_ID = 1;
    public static final int GUI_GHAST_ID = 2;

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity entity = world.getEntityByID(x);
        if (ID == GUI_EQUIPO_ID && entity instanceof EntityLiving) {
            return new ContainerEquipoMascota(player.inventory, (EntityLiving) entity);
        }
        if (ID == GUI_GHAST_ID && entity instanceof EntityGhastMascota) {
            return new ContainerGhastMontura(player.inventory, (EntityGhastMascota) entity);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity entity = world.getEntityByID(x);
        if (ID == GUI_EQUIPO_ID && entity instanceof EntityLiving) {
            return new GuiEquipoMascota(player.inventory, (EntityLiving) entity);
        }
        if (ID == GUI_GHAST_ID && entity instanceof EntityGhastMascota) {
            return new GuiGhastMontura(player.inventory, (EntityGhastMascota) entity);
        }
        return null;
    }
}
