package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.Minecraft;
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

    private String getIdioma() {
        try {
            if (Minecraft.getMinecraft() != null && Minecraft.getMinecraft().getLanguageManager() != null
                    && Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage() != null) {
                return Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
            }
        } catch (Throwable ignored) {}
        return "es_es";
    }

    private String texto(String clave) {
        String lang = getIdioma().toLowerCase();
        if (lang.startsWith("en")) {
            if ("gui.hire_title".equals(clave)) return "Hire this follower?";
            if ("gui.hire".equals(clave)) return "Hire";
            if ("gui.no".equals(clave)) return "No";
        } else if (lang.startsWith("pt")) {
            if ("gui.hire_title".equals(clave)) return "Contratar este seguidor?";
            if ("gui.hire".equals(clave)) return "Contratar";
            if ("gui.no".equals(clave)) return "Nao";
        } else if (lang.startsWith("ja")) {
            if ("gui.hire_title".equals(clave)) return "Hire this follower?";
            if ("gui.hire".equals(clave)) return "Hire";
            if ("gui.no".equals(clave)) return "No";
        }
        if ("gui.hire_title".equals(clave)) return "Contratar este seguidor?";
        if ("gui.hire".equals(clave)) return "Contratar";
        return "No";
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 - 10, 200, 20, texto("gui.hire")));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 2 + 16, 200, 20, texto("gui.no")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(entityId, 1, ""));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, texto("gui.hire_title"), this.width / 2, this.height / 2 - 40, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
