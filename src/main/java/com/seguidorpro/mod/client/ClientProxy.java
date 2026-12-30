package com.seguidorpro.mod.client;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.entity.RenderSeguidor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import java.util.List;

public class ClientProxy {
    public static KeyBinding keyMenuSeguidor;

    public static void init() {
        RenderingRegistry.registerEntityRenderingHandler(EntitySeguidor.class, RenderSeguidor::new);
        keyMenuSeguidor = new KeyBinding("key.seguidorpro.menu", Keyboard.KEY_G, "key.categories.seguidorpro");
        ClientRegistry.registerKeyBinding(keyMenuSeguidor);
        MinecraftForge.EVENT_BUS.register(new ClientProxy());
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote && event.getEntity() instanceof EntitySeguidor) {
            if (SkinManagerSeguidor.consumirProximoInvocado()) {
                SkinManagerSeguidor.abrirBuscadorSkin(event.getEntity().getUniqueID());
            }
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (keyMenuSeguidor != null && keyMenuSeguidor.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc.player;
            if (player == null || mc.world == null) return;

            Entity target = mc.objectMouseOver != null ? mc.objectMouseOver.entityHit : null;
            if (target instanceof EntitySeguidor && ((EntitySeguidor) target).esDueno(player)) {
                player.openGui(SeguidorMod.instance, 1, mc.world, target.getEntityId(), 0, 0);
                return;
            }

            AxisAlignedBB box = player.getEntityBoundingBox().grow(16.0D);
            List<EntitySeguidor> lista = mc.world.getEntitiesWithinAABB(EntitySeguidor.class, box);
            for (EntitySeguidor seg : lista) {
                if (seg.esDueno(player)) {
                    player.openGui(SeguidorMod.instance, 1, mc.world, seg.getEntityId(), 0, 0);
                    return;
                }
            }
        }
    }
}
