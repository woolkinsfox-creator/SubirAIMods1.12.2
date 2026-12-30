/*    */ package com.seguidorpro.mod.client;
/*    */ 
/*    */ import com.seguidorpro.mod.compat.LangHelper;
/*    */ import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
/*    */ import java.util.List;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.text.TextFormatting;
/*    */ import net.minecraftforge.event.entity.player.ItemTooltipEvent;
/*    */ import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
/*    */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ @EventBusSubscriber({Side.CLIENT})
/*    */ public class BackpackTooltipHandler
/*    */ {
/*    */   @SubscribeEvent
/*    */   public static void onItemTooltip(ItemTooltipEvent event) {
/* 18 */     ItemStack stack = event.getItemStack();
/* 19 */     if (UsefulBackpacksScanner.esMochilaUseful(stack)) {
/* 20 */       List<ItemStack> contenido = UsefulBackpacksScanner.obtenerContenidoMochila(stack);
/* 21 */       if (contenido.isEmpty()) {
/* 22 */         event.getToolTip().add(TextFormatting.GRAY + LangHelper.tr("bp_empty", new Object[0]));
/*    */       } else {
/* 24 */         event.getToolTip().add(TextFormatting.GOLD + LangHelper.tr("bp_contents", new Object[0]));
/* 25 */         int maxMostrar = Math.min(8, contenido.size());
/* 26 */         for (int i = 0; i < maxMostrar; i++) {
/* 27 */           ItemStack it = contenido.get(i);
/* 28 */           event.getToolTip().add(TextFormatting.AQUA + " - " + it.func_190916_E() + "x " + it.func_82833_r());
/*    */         } 
/* 30 */         if (contenido.size() > maxMostrar)
/* 31 */           event.getToolTip().add(TextFormatting.DARK_GRAY + " ... (+" + (contenido.size() - maxMostrar) + ")"); 
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\client\BackpackTooltipHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */