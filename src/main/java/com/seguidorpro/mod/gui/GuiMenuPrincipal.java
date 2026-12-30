package com.seguidorpro.mod.gui;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketAccionSeguidor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMenuPrincipal extends GuiScreen {
    private final EntitySeguidor seguidor;

    public GuiMenuPrincipal(EntitySeguidor seguidor) {
        this.seguidor = seguidor;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2 - 80;
        int cy = this.height / 2 - 75;
        this.buttonList.add(new GuiButton(1, cx, cy, 160, 20, "1. Inventario"));
        this.buttonList.add(new GuiButton(2, cx, cy + 24, 160, 20, "2. Minar (100x100)"));
        this.buttonList.add(new GuiButton(3, cx, cy + 48, 160, 20, "3. Este es tu hogar"));
        this.buttonList.add(new GuiButton(4, cx, cy + 72, 160, 20, "4. Talar"));
        this.buttonList.add(new GuiButton(5, cx, cy + 96, 160, 20, "5. Editar (Nombre / Skin)"));
        this.buttonList.add(new GuiButton(10, cx, cy + 124, 160, 20, "Postura: Seguir / Quieto / Patrullar"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), 60));
            return;
        } else if (button.id == 2) {
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), 80));
        } else if (button.id == 3) {
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), 70));
        } else if (button.id == 4) {
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), 81));
        } else if (button.id == 5) {
            this.mc.player.openGui(SeguidorMod.instance, 2, this.mc.world, seguidor.getEntityId(), 0, 0);
            return;
        } else if (button.id == 10) {
            int siguiente = (seguidor.getModo() + 1) % 3;
            SeguidorMod.network.sendToServer(new PacketAccionSeguidor(seguidor.getEntityId(), siguiente));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        String info = seguidor.getCustomNameTag() + " | Nivel XP: " + seguidor.getNivelXP();
        this.drawCenteredString(this.fontRenderer, info, this.width / 2, this.height / 2 - 95, 0x55FF55);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
