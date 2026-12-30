package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerSeguidor;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketAccionSeguidor;
import com.seguidorpro.mod.network.PacketEditarSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import java.io.IOException;

public class GuiEditarSeguidor extends GuiScreen {
    private final EntitySeguidor seguidor;
    private GuiTextField campoNombre;

    public GuiEditarSeguidor(EntitySeguidor seguidor) {
        this.seguidor = seguidor;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2 - 80;
        int cy = this.height / 2 - 50;
        this.campoNombre = new GuiTextField(0, this.fontRenderer, cx, cy, 160, 20);
        this.campoNombre.setMaxStringLength(32);
        this.campoNombre.setText(seguidor.getCustomNameTag());
        this.buttonList.add(new GuiButton(1, cx, cy + 28, 160, 20, "Guardar Nombre"));
        this.buttonList.add(new GuiButton(2, cx, cy + 54, 160, 20, "Cambiar Skin (Buscador Java)"));
        String cuerpo = seguidor.isSlim() ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
        this.buttonList.add(new GuiButton(3, cx, cy + 80, 160, 20, cuerpo));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            String nuevo = this.campoNombre.getText().trim();
            if (!nuevo.isEmpty()) {
                SeguidorMod.network.sendToServer(new PacketEditarSeguidor(seguidor.getEntityId(), nuevo));
            }
            this.mc.displayGuiScreen(null);
        } else if (button.id == 2) {
            SkinManagerSeguidor.abrirBuscadorSkin(seguidor.getUniqueID());
            this.mc.displayGuiScreen(null);
        } else if (button.id == 3) {
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), 50));
            button.displayString = !seguidor.isSlim() ? "Cuerpo: Slim (3px)" : "Cuerpo: Default (4px)";
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        this.campoNombre.textboxKeyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.campoNombre.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Editar Seguidor", this.width / 2, this.height / 2 - 70, 0xFFFFFF);
        this.campoNombre.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
