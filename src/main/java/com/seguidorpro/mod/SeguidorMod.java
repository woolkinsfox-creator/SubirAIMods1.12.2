package com.seguidorpro.mod;

import com.seguidorpro.mod.client.KeybindGuardiaHandler;
import com.seguidorpro.mod.client.RenderColono;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.gui.GuiHandler;
import com.seguidorpro.mod.item.ItemBastonOrdenes;
import com.seguidorpro.mod.item.ItemInvocadorColono;
import com.seguidorpro.mod.network.PacketCambiarModoBaston;
import com.seguidorpro.mod.network.PacketCambiarOrdenGuardia;
import com.seguidorpro.mod.network.PacketComerciarTrader;
import com.seguidorpro.mod.network.PacketEditarColono;
import com.seguidorpro.mod.network.PacketIniciarExpedicion;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = SeguidorMod.MODID, name = SeguidorMod.NAME, version = SeguidorMod.VERSION)
@Mod.EventBusSubscriber
public class SeguidorMod {
    public static final String MODID = "seguidorpro";
    public static final String NAME = "Colonos Pro Mod";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static SeguidorMod instance;

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
    public static final Item BASTON_ORDENES = new ItemBastonOrdenes();
    public static final Item INVOCADOR_COLONO = new ItemInvocadorColono();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        NETWORK.registerMessage(PacketCambiarModoBaston.Handler.class, PacketCambiarModoBaston.class, 0, Side.SERVER);
        NETWORK.registerMessage(PacketIniciarExpedicion.Handler.class, PacketIniciarExpedicion.class, 1, Side.SERVER);
        NETWORK.registerMessage(PacketCambiarOrdenGuardia.Handler.class, PacketCambiarOrdenGuardia.class, 2, Side.SERVER);
        NETWORK.registerMessage(PacketComerciarTrader.Handler.class, PacketComerciarTrader.class, 3, Side.SERVER);
        NETWORK.registerMessage(PacketEditarColono.Handler.class, PacketEditarColono.class, 4, Side.SERVER);
        if (event.getSide() == Side.CLIENT) KeybindGuardiaHandler.register();
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(BASTON_ORDENES, INVOCADOR_COLONO);
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        EntityEntry entry = EntityEntryBuilder.create()
            .entity(EntityColono.class)
            .id(new ResourceLocation(MODID, "colono"), 1)
            .name("colono")
            .tracker(64, 3, true)
            .build();
        event.getRegistry().register(entry);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerRenders(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(BASTON_ORDENES, 0, new ModelResourceLocation(BASTON_ORDENES.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(INVOCADOR_COLONO, 0, new ModelResourceLocation(INVOCADOR_COLONO.getRegistryName(), "inventory"));
        RenderingRegistry.registerEntityRenderingHandler(EntityColono.class, RenderColono::new);
    }
}
