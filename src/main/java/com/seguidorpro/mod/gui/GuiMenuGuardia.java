package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketCambiarOrdenGuardia;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMenuGuardia extends GuiScreen {
    private final EntityColono guardia;
    public GuiMenuGuardia(EntityColono guardia) { this.guardia = guardia; }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2, cy = this.height / 2;
        this.buttonList.add(new GuiButton(1, cx - 100, cy - 35, 200, 20, "Inventario (Equipo y 5 Slots)"));
        String estadoOrden = guardia.isModoPatrulla() ? "Orden: Patrullando Casas" : "Orden: Quieto en el lugar";
        this.buttonList.add(new GuiButton(2, cx - 100, cy - 5, 200, 20, estadoOrden));
        this.buttonList.add(new GuiButton(3, cx - 100, cy + 25, 200, 20, "Editar (Nombre y Skin)"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) this.mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_INV_GUARDIA, guardia.world, guardia.getEntityId(), 0, 0);
        else if (button.id == 2) { SeguidorMod.NETWORK.sendToServer(new PacketCambiarOrdenGuardia(guardia.getEntityId())); this.mc.displayGuiScreen(null); }
        else if (button.id == 3) this.mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR_COLONO, guardia.world, guardia.getEntityId(), 0, 0);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, guardia.getNombreColono() + " (Nivel " + guardia.getNivel() + ")", this.width / 2, this.height / 2 - 65, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
