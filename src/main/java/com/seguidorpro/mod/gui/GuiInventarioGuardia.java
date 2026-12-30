package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiInventarioGuardia extends GuiContainer {
    public GuiInventarioGuardia(InventoryPlayer playerInv, EntityColono guardia) {
        super(new ContainerGuardia(playerInv, guardia));
        this.xSize = 176; this.ySize = 166;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString("Armadura | Arma y Escudo", 6, 6, 0x404040);
        this.fontRenderer.drawString("5 Slots Extra:", 6, 35, 0x404040);
        this.fontRenderer.drawString("Inventario", 8, 73, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFFC6C6C6);
        for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
            int sx = guiLeft + inventorySlots.inventorySlots.get(i).xPos;
            int sy = guiTop + inventorySlots.inventorySlots.get(i).yPos;
            drawRect(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }
    }
}
