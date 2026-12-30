package com.seguidorpro.mod;

import com.seguidorpro.mod.client.ClientProxy;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.gui.GuiHandler;
import com.seguidorpro.mod.item.ItemInvocador;
import com.seguidorpro.mod.network.PacketAbrirSkinAlInvocar;
import com.seguidorpro.mod.network.PacketAccionSeguidor;
import com.seguidorpro.mod.network.PacketEditarSeguidor;
import com.seguidorpro.mod.network.PacketSkinSync;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = SeguidorMod.MODID, name = SeguidorMod.NAME, version = SeguidorMod.VERSION)
public class SeguidorMod {

    public static final String MODID = "seguidorpro";
    public static final String NAME = "Seguidor Pro";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static SeguidorMod instance;

    @SidedProxy(
        clientSide = "com.seguidorpro.mod.client.ClientProxy",
        serverSide = "com.seguidorpro.mod.SeguidorMod$ServerProxy"
    )
    public static ServerProxy proxy;

    public static SimpleNetworkWrapper network;

    public static final Item INVOCADOR = new ItemInvocador();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);

        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PacketAccionSeguidor.Handler.class, PacketAccionSeguidor.class, 1, Side.SERVER);
        network.registerMessage(PacketEditarSeguidor.Handler.class, PacketEditarSeguidor.class, 2, Side.SERVER);
        network.registerMessage(PacketAbrirSkinAlInvocar.Handler.class, PacketAbrirSkinAlInvocar.class, 3, Side.CLIENT);
        network.registerMessage(PacketSkinSync.Handler.class, PacketSkinSync.class, 10, Side.SERVER);
        network.registerMessage(PacketSkinSync.Handler.class, PacketSkinSync.class, 11, Side.CLIENT);

        EntityRegistry.registerModEntity(
            new ResourceLocation(MODID, "seguidor"),
            EntitySeguidor.class,
            "seguidor",
            1,
            this,
            64,
            3,
            true,
            0x2E86C1,
            0xF4D03F
        );

        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        proxy.init();
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(INVOCADOR);
    }

    public static class ServerProxy {
        public void preInit() {}
        public void init() {}
    }
}
