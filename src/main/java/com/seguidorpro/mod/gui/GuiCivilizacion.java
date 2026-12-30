package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.network.PacketNombrarCivilizacion;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.input.Keyboard;

public class GuiCivilizacion extends GuiScreen {
    private final BlockPos pos;
    private GuiTextField txt;
    public GuiCivilizacion(BlockPos p) { pos = p; }
    @Override public void initGui() { Keyboard.enableRepeatEvents(true); buttonList.clear(); txt = new GuiTextField(0, fontRenderer, width / 2 - 100, height / 2 - 20, 200, 20); txt.setText(AlmacenAldeaData.get(mc.world).getNombreCivilizacion()); txt.setFocused(true); buttonList.add(new GuiButton(1, width / 2 - 100, height / 2 + 15, 200, 20, "Nombrar Civilizacion")); }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
    @Override protected void actionPerformed(GuiButton b) { if (b.id == 1) { SeguidorMod.NETWORK.sendToServer(new PacketNombrarCivilizacion(pos, txt.getText())); mc.displayGuiScreen(null); } }
    @Override protected void keyTyped(char c, int k) throws IOException { if (!txt.textboxKeyTyped(c, k)) super.keyTyped(c, k); }
    @Override protected void mouseClicked(int x, int y, int b) throws IOException { super.mouseClicked(x, y, b); txt.mouseClicked(x, y, b); }
    @Override public void updateScreen() { txt.updateCursorCounter(); }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); drawCenteredString(fontRenderer, "Civilizacion", width / 2, height / 2 - 50, 0xFFD700); txt.drawTextBox(); super.drawScreen(x, y, t); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
