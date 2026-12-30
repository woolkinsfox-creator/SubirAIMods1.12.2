package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiContratar extends GuiScreen {

    private final EntitySeguidor seguidor;

    public GuiContratar(EntitySeguidor seguidor) {
        this.seguidor = seguidor;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 - 10, 200, 20, LangHelper.tr("gui_hire_yes")));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 2 + 15, 200, 20, LangHelper.tr("gui_hire_no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0 && seguidor != null) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(seguidor.getEntityId(), 1, 0));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, LangHelper.tr("gui_hire_title"), this.width / 2, this.height / 2 - 35, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
