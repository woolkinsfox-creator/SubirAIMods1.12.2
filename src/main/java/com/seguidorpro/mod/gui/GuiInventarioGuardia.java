package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiInventarioGuardia extends GuiContainer {
    public GuiInventarioGuardia(InventoryPlayer pi, EntityColono g) { super(new ContainerGuardia(pi, g)); xSize = 176; ySize = 166; }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); super.drawScreen(x, y, t); renderHoveredToolTip(x, y); }
    @Override protected void drawGuiContainerBackgroundLayer(float t, int x, int y) { drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFFC6C6C6); for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) { int sx = guiLeft + inventorySlots.inventorySlots.get(i).xPos, sy = guiTop + inventorySlots.inventorySlots.get(i).yPos; drawRect(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF8B8B8B); } }
}
