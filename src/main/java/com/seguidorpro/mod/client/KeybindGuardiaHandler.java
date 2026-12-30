package com.seguidorpro.mod.client;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketCambiarOrdenGuardia;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(Side.CLIENT)
public class KeybindGuardiaHandler {
    public static KeyBinding keyOrdenGuardia;
    public static void register() {
        keyOrdenGuardia = new KeyBinding("key.seguidorpro.orden_guardia", Keyboard.KEY_R, "key.categories.seguidorpro");
        ClientRegistry.registerKeyBinding(keyOrdenGuardia);
    }
    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        if (keyOrdenGuardia != null && keyOrdenGuardia.isPressed()) {
            EntityPlayer player = Minecraft.getMinecraft().player;
            if (player == null) return;
            List<EntityColono> guardias = player.world.getEntitiesWithinAABB(EntityColono.class, player.getEntityBoundingBox().grow(16.0D), c -> c.getProfesion() == EntityColono.Profesion.GUARDIA);
            for (EntityColono g : guardias) SeguidorMod.NETWORK.sendToServer(new PacketCambiarOrdenGuardia(g.getEntityId()));
        }
    }
}
