package com.baculopets.mod;

import com.baculopets.mod.item.ItemBaculoOrdenes;
import com.baculopets.mod.item.ItemCarameloDomar;
import com.baculopets.mod.logic.ManejadorEquipoMascota;
import com.baculopets.mod.network.GuiHandler;
import com.baculopets.mod.network.PacketCambiarOrdenBaculo;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "baculopets", name = "Baculo de Mascotas", version = "1.0.0")
@Mod.EventBusSubscriber
public class BaculoMod {
    @Mod.Instance("baculopets")
    public static BaculoMod instance;

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel("baculopets");
    public static final Item BACULO = new ItemBaculoOrdenes();
    public static final Item CARAMELO = new ItemCarameloDomar();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        NETWORK.registerMessage(PacketCambiarOrdenBaculo.Handler.class, PacketCambiarOrdenBaculo.class, 0, Side.SERVER);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(new ManejadorEquipoMascota());
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
    }

    @SubscribeEvent
    public static void regItems(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(BACULO, CARAMELO);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    @SuppressWarnings("null")
    public static void regRenders(ModelRegistryEvent e) {
        ModelLoader.setCustomModelResourceLocation(BACULO, 0, new ModelResourceLocation(BACULO.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(CARAMELO, 0, new ModelResourceLocation(CARAMELO.getRegistryName(), "inventory"));
    }
}
