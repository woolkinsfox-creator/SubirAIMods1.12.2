package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketCambiarOrdenGuardia;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMenuGuardia extends GuiScreen {
    private final EntityColono g;
    public GuiMenuGuardia(EntityColono g) { this.g = g; }
    @Override public void initGui() { buttonList.clear(); int cx = width / 2, cy = height / 2; buttonList.add(new GuiButton(1, cx - 100, cy - 35, 200, 20, "Inventario")); buttonList.add(new GuiButton(2, cx - 100, cy - 5, 200, 20, g.isModoPatrulla() ? "Orden: Patrullar" : "Orden: Quieto")); buttonList.add(new GuiButton(3, cx - 100, cy + 25, 200, 20, "Editar Nombre y Skin")); }
    @Override protected void actionPerformed(GuiButton b) { if (b.id == 1) mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_INV, g.world, g.getEntityId(), 0, 0); else if (b.id == 2) { SeguidorMod.NETWORK.sendToServer(new PacketCambiarOrdenGuardia(g.getEntityId())); mc.displayGuiScreen(null); } else mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR, g.world, g.getEntityId(), 0, 0); }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); drawCenteredString(fontRenderer, g.getNombreColono(), width / 2, height / 2 - 65, 0xFFFFFF); super.drawScreen(x, y, t); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
