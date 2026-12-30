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
    @SubscribeEvent public static void onWheel(MouseEvent e) {
        EntityPlayer p = Minecraft.getMinecraft().player;
        if (e.getDwheel() != 0 && p != null && p.isSneaking() && p.getHeldItemMainhand().getItem() instanceof ItemBastonOrdenes) {
            e.setCanceled(true);
            SeguidorMod.NETWORK.sendToServer(new PacketCambiarModoBaston(e.getDwheel()));
        }
    }
}
