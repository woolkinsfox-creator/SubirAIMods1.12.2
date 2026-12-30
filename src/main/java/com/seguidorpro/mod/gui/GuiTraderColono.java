package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketComerciarTrader;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiTraderColono extends GuiScreen {
    private final EntityColono tr;
    public GuiTraderColono(EntityColono t) { tr = t; }
    @Override public void initGui() {
        buttonList.clear(); int cx = width / 2, cy = height / 2, tp = tr.getTipoTrader();
        if (tp == 1) { buttonList.add(new GuiButton(1, cx - 110, cy - 35, 220, 20, "8 Hierro -> 2 Esmeraldas")); buttonList.add(new GuiButton(2, cx - 110, cy - 5, 220, 20, "5 Esmeraldas -> Espada Diamante")); }
        else if (tp == 2) { buttonList.add(new GuiButton(3, cx - 110, cy - 35, 220, 20, "16 Papel -> 1 Esmeralda")); buttonList.add(new GuiButton(4, cx - 110, cy - 5, 220, 20, "4 Esmeraldas -> 3 Estanterias")); }
        else if (tp == 3) { buttonList.add(new GuiButton(5, cx - 110, cy - 35, 220, 20, "2 Esmeraldas -> Pocion Curacion II")); buttonList.add(new GuiButton(6, cx - 110, cy - 5, 220, 20, "3 Esmeraldas -> Pocion Fuerza")); }
        else { buttonList.add(new GuiButton(7, cx - 110, cy - 35, 220, 20, "20 Trigo -> 1 Esmeralda")); buttonList.add(new GuiButton(8, cx - 110, cy - 5, 220, 20, "1 Esmeralda -> 6 Panes")); }
        buttonList.add(new GuiButton(9, cx - 110, cy + 25, 220, 20, "Editar Nombre y Skin"));
    }
    @Override protected void actionPerformed(GuiButton b) { if (b.id == 9) mc.player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR, tr.world, tr.getEntityId(), 0, 0); else SeguidorMod.NETWORK.sendToServer(new PacketComerciarTrader(tr.getEntityId(), b.id)); }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); drawCenteredString(fontRenderer, tr.getNombreColono(), width / 2, height / 2 - 65, 0xFFFFFF); super.drawScreen(x, y, t); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
