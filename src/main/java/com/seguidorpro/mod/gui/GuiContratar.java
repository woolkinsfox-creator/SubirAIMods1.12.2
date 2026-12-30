package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiContratar extends GuiScreen {

    private final int entityId;

    public GuiContratar(EntitySeguidor seguidor) {
        this.entityId = seguidor.getEntityId();
    }

    public GuiContratar(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        String lang = this.mc != null && this.mc.player != null ? this.mc.player.getLanguage() : "es_es";
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 - 10, 200, 20, LangHelper.tr(lang, "gui.hire")));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 2 + 15, 200, 20, LangHelper.tr(lang, "gui.no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(entityId, 1));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        String lang = this.mc != null && this.mc.player != null ? this.mc.player.getLanguage() : "es_es";
        this.drawCenteredString(this.fontRenderer, LangHelper.tr(lang, "gui.hire_title"), this.width / 2, this.height / 2 - 40, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
