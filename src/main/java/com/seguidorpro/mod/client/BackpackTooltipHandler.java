package com.seguidorpro.mod.client;

import com.seguidorpro.mod.compat.LangHelper;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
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
                event.getToolTip().add(TextFormatting.GRAY + LangHelper.tr("bp_empty"));
            } else {
                event.getToolTip().add(TextFormatting.GOLD + LangHelper.tr("bp_contents"));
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
