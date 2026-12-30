package com.seguidorpro.mod.client;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.network.PacketCambiarOrdenGuardia;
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
    public static KeyBinding key;
    public static void register() { key = new KeyBinding("key.seguidorpro.orden_guardia", Keyboard.KEY_R, "key.categories.seguidorpro"); ClientRegistry.registerKeyBinding(key); }
    @SubscribeEvent public static void onKey(InputEvent.KeyInputEvent e) {
        if (key != null && key.isPressed()) {
            EntityPlayer p = Minecraft.getMinecraft().player;
            if (p != null) for (EntityColono g : p.world.getEntitiesWithinAABB(EntityColono.class, p.getEntityBoundingBox().grow(16.0D), c -> c.getProfesion() == EntityColono.Profesion.GUARDIA)) SeguidorMod.NETWORK.sendToServer(new PacketCambiarOrdenGuardia(g.getEntityId()));
        }
    }
}
