package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketIniciarExpedicion;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiExpedicionColono extends GuiScreen {
    private final EntityColono colono;
    public GuiExpedicionColono(EntityColono colono) { this.colono = colono; }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2, cy = this.height / 2;
        if (colono.getProfesion() == EntityColono.Profesion.MINERO) {
            this.buttonList.add(new GuiButton(1, cx - 100, cy - 35, 200, 20, "Minar Menas (Ores)"));
            this.buttonList.add(new GuiButton(2, cx - 100, cy - 5, 200, 20, "Excavar (Piedra y Obsidiana)"));
        } else if (colono.getProfesion() == EntityColono.Profesion.TALAR) {
            this.buttonList.add(new GuiButton(3, cx - 100, cy - 35, 200, 20, "Talar Arboles (Troncos)"));
            this.buttonList.add(new GuiButton(4, cx - 100, cy - 5, 200, 20, "Conseguir Matas (Brotes y Manzanas)"));
        }
        this.buttonList.add(new GuiButton(5, cx - 100, cy + 25, 200, 20, "Editar (Nombre y Skin)"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 5) {
            this.mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR_COLONO, colono.world, colono.getEntityId(), 0, 0);
        } else {
            SeguidorMod.NETWORK.sendToServer(new PacketIniciarExpedicion(colono.getEntityId(), button.id));
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, colono.getNombreColono() + " - " + colono.getProfesion().titulo, this.width / 2, this.height / 2 - 65, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
