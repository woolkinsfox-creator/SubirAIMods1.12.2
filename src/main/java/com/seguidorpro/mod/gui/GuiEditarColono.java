package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerColono;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketEditarColono;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class GuiEditarColono extends GuiScreen {
    private final EntityColono colono;
    private GuiTextField campoNombre;
    private String mensajeEstado = "";

    public GuiEditarColono(EntityColono colono) { this.colono = colono; }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        int cx = this.width / 2, cy = this.height / 2;
        this.campoNombre = new GuiTextField(0, this.fontRenderer, cx - 100, cy - 45, 200, 20);
        this.campoNombre.setMaxStringLength(24);
        this.campoNombre.setText(colono.getNombreColono());
        this.campoNombre.setFocused(true);
        this.buttonList.add(new GuiButton(1, cx - 100, cy - 10, 200, 20, "Seleccionar Skin (.png)..."));
        this.buttonList.add(new GuiButton(2, cx - 100, cy + 25, 95, 20, "Guardar"));
        this.buttonList.add(new GuiButton(3, cx + 5, cy + 25, 95, 20, "Cancelar"));
    }

    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) abrirSelectorSkin();
        else if (button.id == 2) {
            String nuevoNombre = campoNombre.getText().trim();
            if (nuevoNombre.isEmpty()) nuevoNombre = "Colono";
            SeguidorMod.NETWORK.sendToServer(new PacketEditarColono(colono.getEntityId(), nuevoNombre));
            this.mc.displayGuiScreen(null);
        } else if (button.id == 3) this.mc.displayGuiScreen(null);
    }

    private void abrirSelectorSkin() {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Selecciona una Skin de Minecraft (.png)");
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Imagenes PNG (*.png)", "png");
            chooser.setFileFilter(filter);
            chooser.setAcceptAllFileFilterUsed(false);
            int resultado = chooser.showOpenDialog(null);
            if (resultado == JFileChooser.APPROVE_OPTION) {
                File seleccionado = chooser.getSelectedFile();
                this.mc.addScheduledTask(() -> {
                    SkinManagerColono.guardarYCargarSkin(colono.getUniqueID(), seleccionado);
                    this.mensajeEstado = "Skin cargada: " + seleccionado.getName();
                });
            }
        });
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.campoNombre.textboxKeyTyped(typedChar, keyCode)) return;
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.campoNombre.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override public void updateScreen() { this.campoNombre.updateCursorCounter(); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int cx = this.width / 2, cy = this.height / 2;
        this.drawCenteredString(this.fontRenderer, "Editar Colono", cx, cy - 80, 0xFFFFFF);
        this.drawString(this.fontRenderer, "Nombre:", cx - 100, cy - 58, 0xCCCCCC);
        this.campoNombre.drawTextBox();
        if (!mensajeEstado.isEmpty()) this.drawCenteredString(this.fontRenderer, mensajeEstado, cx, cy + 55, 0x55FF55);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
