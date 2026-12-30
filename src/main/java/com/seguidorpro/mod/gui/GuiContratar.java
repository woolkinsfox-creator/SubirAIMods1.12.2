package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import com.seguidorpro.mod.SeguidorMod;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class GuiContratar extends GuiScreen {
    private final int entityId;

    public GuiContratar(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        String lang = this.mc.player != null ? this.mc.player.getName() : "es_es";
        this.buttonList.add(new GuiButton(1, this.width / 2 - 60, this.height / 2 - 10, 120, 20, LangHelper.tr("gui_hire")));
        this.buttonList.add(new GuiButton(2, this.width / 2 - 60, this.height / 2 + 15, 120, 20, LangHelper.tr("gui_no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(entityId, 1, ""));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, LangHelper.tr("gui_hire_title"), this.width / 2, this.height / 2 - 40, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
