package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class GuiInventarioSeguidor extends GuiContainer {
    private final EntitySeguidor seguidor;

    public GuiInventarioSeguidor(InventoryPlayer playerInv, EntitySeguidor seguidor) {
        super(new ContainerSeguidor(playerInv, seguidor));
        this.seguidor = seguidor;
        this.xSize = 176;
        this.ySize = 256;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int i = (this.width - this.xSize) / 2;
        int j = (this.height - this.ySize) / 2;

        // Fondo oscuro limpio con bordes tipo Minecraft
        drawRect(i, j, i + this.xSize, j + this.ySize, 0xFFC6C6C6);
        drawRect(i + 26, j + 8, i + 75, j + 78, 0xFF000000);

        for (Slot s : this.inventorySlots.inventorySlots) {
            drawRect(i + s.xPos - 1, j + s.yPos - 1, i + s.xPos + 17, j + s.yPos + 17, 0xFF373737);
            drawRect(i + s.xPos, j + s.yPos, i + s.xPos + 16, j + s.yPos + 16, 0xFF8B8B8B);
        }

        GuiInventory.drawEntityOnScreen(i + 51, j + 72, 30, (float)(i + 51) - mouseX, (float)(j + 25) - mouseY, this.seguidor);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String titulo = seguidor.getCustomNameTag() + (BaublesScanner.isBaublesLoaded() ? " [+Baubles]" : "");
        this.fontRenderer.drawString(titulo, 78, 72, 0x404040);
        this.fontRenderer.drawString("Tu Inventario", 8, 163, 0x404040);
    }
}
