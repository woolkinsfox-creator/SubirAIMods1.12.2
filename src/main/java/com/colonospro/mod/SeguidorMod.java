package com.colonospro.mod;
import com.colonospro.mod.block.BlockGobernador;
import com.colonospro.mod.client.KeybindGuardiaHandler;
import com.colonospro.mod.client.RenderColono;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.entity.EntityReyNPC;
import com.colonospro.mod.gui.GuiHandler;
import com.colonospro.mod.item.ItemBastonOrdenes;
import com.colonospro.mod.item.ItemInvocadorColono;
import com.colonospro.mod.network.*;
import com.colonospro.mod.world.gen.WorldGenReinoNPC;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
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
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid="colonospro", name="Colonos Pro Mod", version="2.0.0")
@Mod.EventBusSubscriber
public class SeguidorMod {
    @Mod.Instance("colonospro") public static SeguidorMod instance;
    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel("colonospro");
    public static final Item BASTON_ORDENES = new ItemBastonOrdenes();
    public static final Item INVOCADOR_COLONO = new ItemInvocadorColono();
    public static final Block BLOQUE_GOBERNADOR = new BlockGobernador();
    public static final Item ITEM_GOBERNADOR = new ItemBlock(BLOQUE_GOBERNADOR).setRegistryName(BLOQUE_GOBERNADOR.getRegistryName());

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        NETWORK.registerMessage(PacketCambiarModoBaston.Handler.class, PacketCambiarModoBaston.class, 0, Side.SERVER);
        NETWORK.registerMessage(PacketIniciarExpedicion.Handler.class, PacketIniciarExpedicion.class, 1, Side.SERVER);
        NETWORK.registerMessage(PacketCambiarOrdenGuardia.Handler.class, PacketCambiarOrdenGuardia.class, 2, Side.SERVER);
        NETWORK.registerMessage(PacketComerciarTrader.Handler.class, PacketComerciarTrader.class, 3, Side.SERVER);
        NETWORK.registerMessage(PacketEditarColono.Handler.class, PacketEditarColono.class, 4, Side.SERVER);
        NETWORK.registerMessage(PacketNombrarCivilizacion.Handler.class, PacketNombrarCivilizacion.class, 5, Side.SERVER);
        GameRegistry.registerWorldGenerator(new WorldGenReinoNPC(), 0);
        if (e.getSide() == Side.CLIENT) KeybindGuardiaHandler.register();
    }
    @SubscribeEvent public static void regBlocks(RegistryEvent.Register<Block> e) { e.getRegistry().register(BLOQUE_GOBERNADOR); }
    @SubscribeEvent public static void regItems(RegistryEvent.Register<Item> e) { e.getRegistry().registerAll(BASTON_ORDENES, INVOCADOR_COLONO, ITEM_GOBERNADOR); }
    @SubscribeEvent public static void regEnt(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create().entity(EntityColono.class).id(new ResourceLocation("colonospro","colono"),1).name("colono").tracker(64,3,true).build());
        e.getRegistry().register(EntityEntryBuilder.create().entity(EntityReyNPC.class).id(new ResourceLocation("colonospro","rey_npc"),2).name("rey_npc").tracker(64,3,true).build());
    }
    @SideOnly(Side.CLIENT) @SubscribeEvent public static void regRenders(ModelRegistryEvent e) {
        ModelLoader.setCustomModelResourceLocation(BASTON_ORDENES, 0, new ModelResourceLocation(BASTON_ORDENES.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(INVOCADOR_COLONO, 0, new ModelResourceLocation(INVOCADOR_COLONO.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(ITEM_GOBERNADOR, 0, new ModelResourceLocation(BLOQUE_GOBERNADOR.getRegistryName(), "inventory"));
        RenderingRegistry.registerEntityRenderingHandler(EntityColono.class, RenderColono::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityReyNPC.class, m -> {
            RenderBiped<EntityReyNPC> r = new RenderBiped<EntityReyNPC>(m, new ModelPlayer(0.0F, false), 0.5F) {
                @Override protected ResourceLocation getEntityTexture(EntityReyNPC entity) { return new ResourceLocation("colonospro", "textures/entity/colono.png"); }
            };
            r.addLayer(new LayerHeldItem(r));
            r.addLayer(new LayerBipedArmor(r));
            return r;
        });
    }
}
