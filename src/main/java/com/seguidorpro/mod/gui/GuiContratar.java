package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiContratar extends GuiScreen {
    private final int entityId;

    public GuiContratar(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 2 - 10, 200, 20, LangHelper.tr("gui.contratar.si")));
        this.buttonList.add(new GuiButton(2, this.width / 2 - 100, this.height / 2 + 15, 200, 20, LangHelper.tr("gui.contratar.no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(entityId, 1, 0));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, LangHelper.tr("gui.contratar.titulo"), this.width / 2, this.height / 2 - 40, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
