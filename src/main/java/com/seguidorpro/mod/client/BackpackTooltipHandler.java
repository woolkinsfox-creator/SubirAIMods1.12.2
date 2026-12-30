package com.seguidorpro.mod.client;

import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.util.List;

@Mod.EventBusSubscriber(Side.CLIENT)
public class BackpackTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (UsefulBackpacksScanner.esMochilaUseful(stack)) {
            List<ItemStack> contenido = UsefulBackpacksScanner.obtenerContenidoMochila(stack);
            if (contenido.isEmpty()) {
                event.getToolTip().add(TextFormatting.GRAY + I18n.format("msg.seguidorpro.bp_empty"));
            } else {
                event.getToolTip().add(TextFormatting.GOLD + I18n.format("msg.seguidorpro.bp_contents"));
                int maxMostrar = Math.min(8, contenido.size());
                for (int i = 0; i < maxMostrar; i++) {
                    ItemStack it = contenido.get(i);
                    event.getToolTip().add(TextFormatting.AQUA + " - " + it.getCount() + "x " + it.getDisplayName());
                }
                if (contenido.size() > maxMostrar) {
                    event.getToolTip().add(TextFormatting.DARK_GRAY + " ... (+" + (contenido.size() - maxMostrar) + ")");
                }
            }
        }
    }
}
