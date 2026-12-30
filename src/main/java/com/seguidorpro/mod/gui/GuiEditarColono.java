package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerColono;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketEditarColono;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class GuiEditarColono extends GuiScreen {
    private final EntityColono c;
    private GuiTextField txt;
    private String st = "";
    public GuiEditarColono(EntityColono c) { this.c = c; }
    @Override public void initGui() { Keyboard.enableRepeatEvents(true); buttonList.clear(); int cx = width / 2, cy = height / 2; txt = new GuiTextField(0, fontRenderer, cx - 100, cy - 45, 200, 20); txt.setText(c.getNombreColono()); txt.setFocused(true); buttonList.add(new GuiButton(1, cx - 100, cy - 10, 200, 20, "Seleccionar Skin (.png)...")); buttonList.add(new GuiButton(2, cx - 100, cy + 25, 95, 20, "Guardar")); buttonList.add(new GuiButton(3, cx + 5, cy + 25, 95, 20, "Cancelar")); }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 1) SwingUtilities.invokeLater(() -> { JFileChooser j = new JFileChooser(); j.setFileFilter(new FileNameExtensionFilter("PNG", "png")); if (j.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) { File f = j.getSelectedFile(); mc.addScheduledTask(() -> { SkinManagerColono.guardarYCargarSkin(c.getUniqueID(), f); st = "Skin cargada!"; }); } });
        else if (b.id == 2) { SeguidorMod.NETWORK.sendToServer(new PacketEditarColono(c.getEntityId(), txt.getText())); mc.displayGuiScreen(null); }
        else mc.displayGuiScreen(null);
    }
    @Override protected void keyTyped(char ch, int k) throws IOException { if (!txt.textboxKeyTyped(ch, k)) super.keyTyped(ch, k); }
    @Override protected void mouseClicked(int x, int y, int b) throws IOException { super.mouseClicked(x, y, b); txt.mouseClicked(x, y, b); }
    @Override public void updateScreen() { txt.updateCursorCounter(); }
    @Override public void drawScreen(int x, int y, float t) { drawDefaultBackground(); drawCenteredString(fontRenderer, "Editar Colono", width / 2, height / 2 - 75, 0xFFFFFF); txt.drawTextBox(); drawCenteredString(fontRenderer, st, width / 2, height / 2 + 55, 0x55FF55); super.drawScreen(x, y, t); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
