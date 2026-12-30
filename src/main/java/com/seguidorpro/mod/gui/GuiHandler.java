package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int GUI_EXP = 1, GUI_GUARDIA = 2, GUI_INV = 3, GUI_TRADER = 4, GUI_EDITAR = 5, GUI_CIVILIZACION = 6;
    @Override public Object getServerGuiElement(int ID, EntityPlayer p, World w, int x, int y, int z) { Entity e = w.getEntityByID(x); return (ID == GUI_INV && e instanceof EntityColono) ? new ContainerGuardia(p.inventory, (EntityColono) e) : null; }
    @Override public Object getClientGuiElement(int ID, EntityPlayer p, World w, int x, int y, int z) {
        if (ID == GUI_CIVILIZACION) return new GuiCivilizacion(new BlockPos(x, y, z));
        Entity e = w.getEntityByID(x); if (!(e instanceof EntityColono)) return null; EntityColono c = (EntityColono) e;
        if (ID == GUI_EXP) return new GuiExpedicionColono(c);
        if (ID == GUI_GUARDIA) return new GuiMenuGuardia(c);
        if (ID == GUI_INV) return new GuiInventarioGuardia(p.inventory, c);
        if (ID == GUI_TRADER) return new GuiTraderColono(c);
        if (ID == GUI_EDITAR) return new GuiEditarColono(c);
        return null;
    }
}
