package com.baculopets.mod.client;

import com.baculopets.mod.entity.EntityGhastMascota;
import com.baculopets.mod.inventory.ContainerGhastMontura;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GuiGhastMontura extends GuiContainer {

    private static final ResourceLocation TEXTURA_DISPENSER = new ResourceLocation("textures/gui/container/dispenser.png");

    public GuiGhastMontura(InventoryPlayer playerInv, EntityGhastMascota ghast) {
        super(new ContainerGhastMontura(playerInv, ghast));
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
        this.mc.getTextureManager().bindTexture(TEXTURA_DISPENSER);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString("Montura de Ghast", 48, 6, 4210752);
    }
}
