package com.baculopets.mod.client;

import com.baculopets.mod.BaculoMod;
import com.baculopets.mod.entity.EntityGhastMascota;
import com.baculopets.mod.network.PacketDispararGhast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(Side.CLIENT)
public class BaculoClientHandler {

    public static final KeyBinding TECLA_DISPARAR_GHAST = new KeyBinding("Disparar Ghast", Keyboard.KEY_G, "Baculo Pets");

    public static void registrarTeclas() {
        ClientRegistry.registerKeyBinding(TECLA_DISPARAR_GHAST);
    }

    @SubscribeEvent
    public static void alPresionarTecla(InputEvent.KeyInputEvent event) {
        if (TECLA_DISPARAR_GHAST.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null && mc.player.getRidingEntity() instanceof EntityGhastMascota) {
                BaculoMod.NETWORK.sendToServer(new PacketDispararGhast());
            }
        }
    }
}
