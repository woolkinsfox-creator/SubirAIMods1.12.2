package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketComerciarTrader;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiTraderColono extends GuiScreen {
    private final EntityColono trader;
    public GuiTraderColono(EntityColono trader) { this.trader = trader; }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2, cy = this.height / 2, tipo = trader.getTipoTrader();
        if (tipo == 1) {
            this.buttonList.add(new GuiButton(1, cx - 110, cy - 35, 220, 20, "8 Lingotes Hierro -> 2 Esmeraldas"));
            this.buttonList.add(new GuiButton(2, cx - 110, cy - 5, 220, 20, "5 Esmeraldas -> Espada Diamante"));
        } else if (tipo == 2) {
            this.buttonList.add(new GuiButton(3, cx - 110, cy - 35, 220, 20, "16 Papel -> 1 Esmeralda"));
            this.buttonList.add(new GuiButton(4, cx - 110, cy - 5, 220, 20, "4 Esmeraldas -> 3 Estanterias"));
        } else if (tipo == 3) {
            this.buttonList.add(new GuiButton(5, cx - 110, cy - 35, 220, 20, "3 Esmeraldas -> 1 Ender Pearl"));
            this.buttonList.add(new GuiButton(6, cx - 110, cy - 5, 220, 20, "2 Esmeraldas -> 4 Frascos Exp"));
        } else {
            this.buttonList.add(new GuiButton(7, cx - 110, cy - 35, 220, 20, "20 Trigo -> 1 Esmeralda"));
            this.buttonList.add(new GuiButton(8, cx - 110, cy - 5, 220, 20, "1 Esmeralda -> 6 Panes"));
        }
        this.buttonList.add(new GuiButton(9, cx - 110, cy + 25, 220, 20, "Editar (Nombre y Skin)"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 9) {
            this.mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR_COLONO, trader.world, trader.getEntityId(), 0, 0);
        } else {
            SeguidorMod.NETWORK.sendToServer(new PacketComerciarTrader(trader.getEntityId(), button.id));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, trader.getNombreColono() + " - Comercio Fijo (Niv." + trader.getNivel() + ")", this.width / 2, this.height / 2 - 65, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
