package com.seguidorpro.mod.client;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.item.ItemBastonOrdenes;
import com.seguidorpro.mod.network.PacketCambiarModoBaston;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(Side.CLIENT)
public class BastonClientHandler {
    @SubscribeEvent
    public static void onMouseWheel(MouseEvent event) {
        int dWheel = event.getDwheel();
        if (dWheel == 0) return;
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player != null && player.isSneaking() && player.getHeldItemMainhand().getItem() instanceof ItemBastonOrdenes) {
            event.setCanceled(true);
            SeguidorMod.NETWORK.sendToServer(new PacketCambiarModoBaston(dWheel));
        }
    }
}
