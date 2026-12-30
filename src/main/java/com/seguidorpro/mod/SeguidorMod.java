package com.seguidorpro.mod;

import com.seguidorpro.mod.client.ClientProxy;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.gui.GuiHandler;
import com.seguidorpro.mod.item.ItemInvocador;
import com.seguidorpro.mod.network.PacketAccionSeguidor;
import com.seguidorpro.mod.network.PacketEditarSeguidor;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = SeguidorMod.MODID, name = "Seguidor Pro AI", version = "2.0")
public class SeguidorMod {
    public static final String MODID = "seguidorpro";
    @Mod.Instance public static SeguidorMod instance;
    public static SimpleNetworkWrapper network;
    public static final Item INVOCADOR = new ItemInvocador();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "seguidor"), EntitySeguidor.class, "seguidor", 1, instance, 64, 3, true);
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PacketAccionSeguidor.Handler.class, PacketAccionSeguidor.class, 0, Side.SERVER);
        network.registerMessage(PacketEditarSeguidor.Handler.class, PacketEditarSeguidor.class, 1, Side.SERVER);
        if (event.getSide().isClient()) {
            ClientProxy.init();
        }
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(INVOCADOR);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(INVOCADOR, 0, new ModelResourceLocation(INVOCADOR.getRegistryName(), "inventory"));
    }
}
