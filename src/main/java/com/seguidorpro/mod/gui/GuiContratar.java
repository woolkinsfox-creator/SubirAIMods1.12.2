package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiContratar extends GuiScreen {
    private final EntitySeguidor seguidor;

    public GuiContratar(EntitySeguidor seguidor) {
        this.seguidor = seguidor;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2 - 75;
        int cy = this.height / 2 - 25;
        this.buttonList.add(new GuiButton(1, cx, cy, 150, 20, LangHelper.tr("gui_hire")));
        this.buttonList.add(new GuiButton(2, cx, cy + 28, 150, 20, LangHelper.tr("gui_no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(seguidor.getEntityId(), 99));
            this.mc.displayGuiScreen(null);
        } else {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, LangHelper.tr("gui_hire_title"), this.width / 2, this.height / 2 - 48, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
