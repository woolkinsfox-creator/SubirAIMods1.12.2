package com.baculopets.mod.client;

import com.baculopets.mod.BaculoMod;
import com.baculopets.mod.item.ItemBaculoOrdenes;
import com.baculopets.mod.network.PacketCambiarOrdenBaculo;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(Side.CLIENT)
public class BaculoClientHandler {
    @SubscribeEvent
    public static void onWheel(MouseEvent e) {
        EntityPlayer p = Minecraft.getMinecraft().player;
        if (e.getDwheel() != 0 && p != null && p.isSneaking() && p.getHeldItemMainhand().getItem() instanceof ItemBaculoOrdenes) {
            e.setCanceled(true);
            BaculoMod.NETWORK.sendToServer(new PacketCambiarOrdenBaculo(e.getDwheel()));
        }
    }
}
