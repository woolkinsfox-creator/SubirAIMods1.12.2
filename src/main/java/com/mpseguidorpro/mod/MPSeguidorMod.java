package com.mpseguidorpro.mod;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod(
    modid = MPSeguidorMod.MODID,
    name = MPSeguidorMod.NAME,
    version = MPSeguidorMod.VERSION,
    dependencies = "required-after:seguidorpro"
)
public class MPSeguidorMod {

    public static final String MODID = "mpseguidorpro";
    public static final String NAME = "MP Seguidor Pro";
    public static final String VERSION = "1.6.0";

    @SidedProxy(
        clientSide = "com.mpseguidorpro.mod.MPSeguidorClient",
        serverSide = "com.mpseguidorpro.mod.MPSeguidorMod$ServerProxy"
    )
    public static ServerProxy proxy;

    public static SimpleNetworkWrapper network;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 1, Side.SERVER);
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 2, Side.CLIENT);
        proxy.preInit();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        try {
            Class pktClass = Class.forName("com.seguidorpro.mod.network.PacketAbrirSkinAlInvocar");
            SeguidorMod.network.registerMessage(new IMessageHandler() {
                @Override
                public IMessage onMessage(IMessage message, MessageContext ctx) {
                    return null;
                }
            }, pktClass, 50, Side.CLIENT);
        } catch (Exception ignored) {}
        proxy.init();
    }

    // Al entrar cualquier jugador (anfitrion o invitado), recibe todas las skins guardadas del mundo
    @SubscribeEvent
    public void alEntrarJugador(PlayerLoggedInEvent event) {
        if (event.player.world.isRemote) return;
        if (!(event.player instanceof EntityPlayerMP)) return;

        EntityPlayerMP mp = (EntityPlayerMP) event.player;
        SkinWorldStorage storage = SkinWorldStorage.get(mp.getServerWorld());
        for (Map.Entry<UUID, byte[]> entry : storage.obtenerTodas().entrySet()) {
            network.sendTo(new PacketMPSkinSync(entry.getKey(), entry.getValue()), mp);
        }
    }

    @SubscribeEvent
    public void alEmpezarTracking(PlayerEvent.StartTracking event) {
        if (event.getEntityPlayer().world.isRemote) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        byte[] data = SkinWorldStorage.get(seg.world).obtenerSkin(seg.getUniqueID());
        if (data != null && data.length != 0 && event.getEntityPlayer() instanceof EntityPlayerMP) {
            network.sendTo(new PacketMPSkinSync(seg.getUniqueID(), data), (EntityPlayerMP) event.getEntityPlayer());
        }
    }

    public static class ServerProxy {
        public void preInit() {}
        public void init() {}
    }

    public static class SkinWorldStorage extends WorldSavedData {
        private static final String DATA_NAME = "mpseguidorpro_skins";
        private final Map<UUID, byte[]> skins = new HashMap<UUID, byte[]>();

        public SkinWorldStorage() { super(DATA_NAME); }
        public SkinWorldStorage(String name) { super(name); }

        public static SkinWorldStorage get(World world) {
            SkinWorldStorage instance = (SkinWorldStorage) world.getMapStorage().getOrLoadData(SkinWorldStorage.class, DATA_NAME);
            if (instance == null) {
                instance = new SkinWorldStorage();
                world.getMapStorage().setData(DATA_NAME, instance);
            }
            return instance;
        }

        public void guardarSkin(UUID uuid, byte[] bytes) {
            if (uuid != null && bytes != null && bytes.length != 0) {
                this.skins.put(uuid, bytes);
                this.markDirty();
            }
        }

        public byte[] obtenerSkin(UUID uuid) {
            return this.skins.get(uuid);
        }

        public Map<UUID, byte[]> obtenerTodas() {
            return new HashMap<UUID, byte[]>(this.skins);
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            this.skins.clear();
            NBTTagCompound mapTag = nbt.getCompoundTag("SkinsMap");
            for (String key : mapTag.getKeySet()) {
                try {
                    UUID id = UUID.fromString(key);
                    byte[] arr = mapTag.getByteArray(key);
                    if (arr.length != 0) this.skins.put(id, arr);
                } catch (Exception ignored) {}
            }
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound compound) {
            NBTTagCompound mapTag = new NBTTagCompound();
            for (Map.Entry<UUID, byte[]> entry : this.skins.entrySet()) {
                mapTag.setByteArray(entry.getKey().toString(), entry.getValue());
            }
            compound.setTag("SkinsMap", mapTag);
            return compound;
        }
    }
}
