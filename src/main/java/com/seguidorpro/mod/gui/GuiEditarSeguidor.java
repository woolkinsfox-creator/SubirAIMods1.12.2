package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerSeguidor;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketModoSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import java.io.IOException;

public class GuiEditarSeguidor extends GuiScreen {
    private final EntitySeguidor seguidor;
    private GuiTextField campoNombre;
    private GuiButton btnModelo;

    public GuiEditarSeguidor(EntitySeguidor seguidor) {
        this.seguidor = seguidor;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.campoNombre = new GuiTextField(0, this.fontRenderer, cx - 80, cy - 55, 160, 20);
        this.campoNombre.setMaxStringLength(32);
        this.campoNombre.setText(seguidor.getCustomNameTag());
        this.campoNombre.setFocused(true);

        this.buttonList.add(new GuiButton(1, cx - 80, cy - 28, 160, 20, "Guardar Nombre"));
        this.buttonList.add(new GuiButton(2, cx - 80, cy - 4, 160, 20, "Cambiar Skin (Buscador Java)"));
        String textoModelo = seguidor.isSlim() ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
        this.btnModelo = new GuiButton(3, cx - 80, cy + 20, 160, 20, textoModelo);
        this.buttonList.add(this.btnModelo);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void updateScreen() {
        this.campoNombre.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.campoNombre.textboxKeyTyped(typedChar, keyCode)) {
            if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                guardarNombre();
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.campoNombre.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private void guardarNombre() {
        String nuevo = this.campoNombre.getText().trim();
        if (!nuevo.isEmpty()) {
            seguidor.setCustomNameTag(nuevo);
            seguidor.setAlwaysRenderNameTag(true);
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(seguidor.getEntityId(), 10, nuevo));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            guardarNombre();
            this.mc.displayGuiScreen(null);
        } else if (button.id == 2) {
            SkinManagerSeguidor.abrirBuscadorSkin(seguidor.getUniqueID());
            this.mc.displayGuiScreen(null);
        } else if (button.id == 3) {
            boolean nuevoSlim = !seguidor.isSlim();
            seguidor.setSlim(nuevoSlim);
            this.btnModelo.displayString = nuevoSlim ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
            SeguidorMod.network.sendToServer(new PacketModoSeguidor(seguidor.getEntityId(), 11, nuevoSlim ? "1" : "0"));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Editar Seguidor", this.width / 2, this.height / 2 - 75, 0xFFFFFF);
        this.campoNombre.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
