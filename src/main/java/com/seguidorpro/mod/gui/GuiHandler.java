package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int GUI_EXPEDICION = 1;
    public static final int GUI_MENU_GUARDIA = 2;
    public static final int GUI_INV_GUARDIA = 3;
    public static final int GUI_TRADER = 4;
    public static final int GUI_EDITAR_COLONO = 5;

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity ent = world.getEntityByID(x);
        if (ent instanceof EntityColono && ID == GUI_INV_GUARDIA) return new ContainerGuardia(player.inventory, (EntityColono) ent);
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        Entity ent = world.getEntityByID(x);
        if (!(ent instanceof EntityColono)) return null;
        EntityColono colono = (EntityColono) ent;
        if (ID == GUI_EXPEDICION) return new GuiExpedicionColono(colono);
        if (ID == GUI_MENU_GUARDIA) return new GuiMenuGuardia(colono);
        if (ID == GUI_INV_GUARDIA) return new GuiInventarioGuardia(player.inventory, colono);
        if (ID == GUI_TRADER) return new GuiTraderColono(colono);
        if (ID == GUI_EDITAR_COLONO) return new GuiEditarColono(colono);
        return null;
    }
}
