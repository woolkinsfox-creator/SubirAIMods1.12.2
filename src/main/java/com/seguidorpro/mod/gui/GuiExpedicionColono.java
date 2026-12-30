package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketIniciarExpedicion;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiExpedicionColono extends GuiScreen {
    private final EntityColono c;
    public GuiExpedicionColono(EntityColono c) { this.c = c; }
    @Override public void initGui() {
        buttonList.clear(); int cx = width / 2, cy = height / 2;
        if (c.getProfesion() == EntityColono.Profesion.MINERO) { buttonList.add(new GuiButton(1, cx - 100, cy - 35, 200, 20, "Minar Menas")); buttonList.add(new GuiButton(2, cx - 100, cy - 5, 200, 20, "Excavar Piedra/Obsidiana")); }
        else { buttonList.add(new GuiButton(3, cx - 100, cy - 35, 200, 20, "Talar Arboles")); buttonList.add(new GuiButton(4, cx - 100, cy - 5, 200, 20, "Conseguir Matas/Manzanas")); }
        buttonList.add(new GuiButton(5, cx - 100, cy + 25, 200, 20, "Editar Nombre y Skin"));
    }
    @Override protected void actionPerformed(GuiButton b) { if (b.id == 5) mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR, c.world, c.getEntityId(), 0, 0); else { SeguidorMod.NETWORK.sendToServer(new PacketIniciarExpedicion(c.getEntityId(), b.id)); mc.displayGuiScreen(null); } }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); drawCenteredString(fontRenderer, c.getNombreColono(), width / 2, height / 2 - 65, 0xFFFFFF); super.drawScreen(x, y, t); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
