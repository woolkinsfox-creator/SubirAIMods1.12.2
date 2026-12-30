/*    */ package com.seguidorpro.mod.client;
/*    */ 
/*    */ import com.seguidorpro.mod.SeguidorMod;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import java.util.List;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.entity.EntityPlayerSP;
/*    */ import net.minecraft.client.settings.KeyBinding;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.util.math.AxisAlignedBB;
/*    */ import net.minecraft.world.World;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.event.entity.EntityJoinWorldEvent;
/*    */ import net.minecraftforge.fml.client.registry.ClientRegistry;
/*    */ import net.minecraftforge.fml.client.registry.IRenderFactory;
/*    */ import net.minecraftforge.fml.client.registry.RenderingRegistry;
/*    */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*    */ import net.minecraftforge.fml.common.gameevent.InputEvent;
/*    */ 
/*    */ public class ClientProxy
/*    */ {
/*    */   public static void init() {
/* 24 */     RenderingRegistry.registerEntityRenderingHandler(EntitySeguidor.class, com.seguidorpro.mod.entity.RenderSeguidor::new);
/* 25 */     keyMenuSeguidor = new KeyBinding("key.seguidorpro.menu", 34, "key.categories.seguidorpro");
/* 26 */     ClientRegistry.registerKeyBinding(keyMenuSeguidor);
/* 27 */     MinecraftForge.EVENT_BUS.register(new ClientProxy());
/*    */   }
/*    */   public static KeyBinding keyMenuSeguidor;
/*    */   @SubscribeEvent
/*    */   public void onEntityJoin(EntityJoinWorldEvent event) {
/* 32 */     if ((event.getWorld()).field_72995_K && event.getEntity() instanceof EntitySeguidor && 
/* 33 */       SkinManagerSeguidor.consumirProximoInvocado()) {
/* 34 */       SkinManagerSeguidor.abrirBuscadorSkin(event.getEntity().func_110124_au());
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   @SubscribeEvent
/*    */   public void onKeyInput(InputEvent.KeyInputEvent event) {
/* 41 */     if (keyMenuSeguidor != null && keyMenuSeguidor.func_151468_f()) {
/* 42 */       Minecraft mc = Minecraft.func_71410_x();
/* 43 */       EntityPlayerSP entityPlayerSP = mc.field_71439_g;
/* 44 */       if (entityPlayerSP == null || mc.field_71441_e == null)
/*    */         return; 
/* 46 */       Entity target = (mc.field_71476_x != null) ? mc.field_71476_x.field_72308_g : null;
/* 47 */       if (target instanceof EntitySeguidor && ((EntitySeguidor)target).esDueno((EntityPlayer)entityPlayerSP)) {
/* 48 */         entityPlayerSP.openGui(SeguidorMod.instance, 1, (World)mc.field_71441_e, target.func_145782_y(), 0, 0);
/*    */         
/*    */         return;
/*    */       } 
/* 52 */       AxisAlignedBB box = entityPlayerSP.func_174813_aQ().func_186662_g(16.0D);
/* 53 */       List<EntitySeguidor> lista = mc.field_71441_e.func_72872_a(EntitySeguidor.class, box);
/* 54 */       for (EntitySeguidor seg : lista) {
/* 55 */         if (seg.esDueno((EntityPlayer)entityPlayerSP)) {
/* 56 */           entityPlayerSP.openGui(SeguidorMod.instance, 1, (World)mc.field_71441_e, seg.func_145782_y(), 0, 0);
/*    */           return;
/*    */         } 
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\client\ClientProxy.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */