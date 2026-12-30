/*    */ package com.seguidorpro.mod;
/*    */ import com.seguidorpro.mod.client.ClientProxy;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import com.seguidorpro.mod.gui.GuiHandler;
/*    */ import com.seguidorpro.mod.item.ItemInvocador;
/*    */ import com.seguidorpro.mod.network.PacketAccionSeguidor;
/*    */ import com.seguidorpro.mod.network.PacketEditarSeguidor;
/*    */ import net.minecraft.client.renderer.block.model.ModelResourceLocation;
/*    */ import net.minecraft.item.Item;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ import net.minecraftforge.client.event.ModelRegistryEvent;
/*    */ import net.minecraftforge.client.model.ModelLoader;
/*    */ import net.minecraftforge.common.MinecraftForge;
/*    */ import net.minecraftforge.event.RegistryEvent;
/*    */ import net.minecraftforge.fml.common.Mod;
/*    */ import net.minecraftforge.fml.common.Mod.EventHandler;
/*    */ import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
/*    */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*    */ import net.minecraftforge.fml.common.network.IGuiHandler;
/*    */ import net.minecraftforge.fml.common.network.NetworkRegistry;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
/*    */ import net.minecraftforge.fml.common.registry.EntityRegistry;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*    */ 
/*    */ @Mod(modid = "seguidorpro", name = "Seguidor Pro AI", version = "2.0")
/*    */ public class SeguidorMod {
/*    */   public static final String MODID = "seguidorpro";
/* 30 */   public static final Item INVOCADOR = (Item)new ItemInvocador(); @Instance
/*    */   public static SeguidorMod instance; public static SimpleNetworkWrapper network;
/*    */   @EventHandler
/*    */   public void preInit(FMLPreInitializationEvent event) {
/* 34 */     MinecraftForge.EVENT_BUS.register(this);
/* 35 */     EntityRegistry.registerModEntity(new ResourceLocation("seguidorpro", "seguidor"), EntitySeguidor.class, "seguidor", 1, instance, 64, 3, true);
/* 36 */     NetworkRegistry.INSTANCE.registerGuiHandler(instance, (IGuiHandler)new GuiHandler());
/* 37 */     network = NetworkRegistry.INSTANCE.newSimpleChannel("seguidorpro");
/* 38 */     network.registerMessage(PacketAccionSeguidor.Handler.class, PacketAccionSeguidor.class, 0, Side.SERVER);
/* 39 */     network.registerMessage(PacketEditarSeguidor.Handler.class, PacketEditarSeguidor.class, 1, Side.SERVER);
        network.registerMessage(com.seguidorpro.mod.network.PacketSkinSync.Handler.class, com.seguidorpro.mod.network.PacketSkinSync.class, 10, net.minecraftforge.fml.relauncher.Side.SERVER);
        network.registerMessage(com.seguidorpro.mod.network.PacketSkinSync.Handler.class, com.seguidorpro.mod.network.PacketSkinSync.class, 11, net.minecraftforge.fml.relauncher.Side.CLIENT);
/* 40 */     if (event.getSide().isClient()) {
/* 41 */       ClientProxy.init();
/*    */     }
/*    */   }
/*    */   
/*    */   @SubscribeEvent
/*    */   public void registerItems(RegistryEvent.Register<Item> event) {
/* 47 */     event.getRegistry().register((IForgeRegistryEntry)INVOCADOR);
/*    */   }
/*    */   
/*    */   @SubscribeEvent
/*    */   @SideOnly(Side.CLIENT)
/*    */   public void registerModels(ModelRegistryEvent event) {
/* 53 */     ModelLoader.setCustomModelResourceLocation(INVOCADOR, 0, new ModelResourceLocation(INVOCADOR.getRegistryName(), "inventory"));
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\SeguidorMod.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */