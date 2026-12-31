package com.mpseguidorpro.mod;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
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
    public static final String VERSION = "1.3.0";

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
        // Arregla el crasheo de ItemInvocador registrando el paquete faltante en el canal seguidorpro
        try {
            Class pktClass = Class.forName("com.seguidorpro.mod.network.PacketAbrirSkinAlInvocar");
            SeguidorMod.network.registerMessage(new IMessageHandler() {
                @Override
                public IMessage onMessage(IMessage message, MessageContext ctx) {
                    return null;
                }
            }, pktClass, 99, Side.CLIENT);
        } catch (Exception ignored) {}
        proxy.init();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void alInteractuarConSeguidor(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        EntityPlayer player = event.getEntityPlayer();

        if (event.getWorld().isRemote) {
            event.setCanceled(true);
            return;
        }

        SkinWorldStorage storage = SkinWorldStorage.get(event.getWorld());
        String dueno = storage.obtenerDueno(seg.getUniqueID());

        if (dueno == null || dueno.isEmpty()) {
            // Contratar por primera vez
            event.setCanceled(true);
            aplicarDuenoNBT(seg, player);
            storage.guardarDueno(seg.getUniqueID(), player.getName());
            player.sendMessage(new TextComponentString("\u00a7a[Seguidor] \u00a7fHas contratado a este seguidor."));
        } else if (dueno.equalsIgnoreCase(player.getName())) {
            // Ya es tu seguidor: abre su inventario o cambia modo sin mensaje falso de "otro jugador"
            event.setCanceled(true);
            aplicarDuenoNBT(seg, player);
            if (player.isSneaking()) {
                int modoActual = obtenerModo(seg);
                int siguiente = (modoActual + 1) % 3;
                cambiarModo(seg, siguiente);
                String[] nombres = { "Seguirte", "Quieto", "Patrullar" };
                player.sendMessage(new TextComponentString("\u00a7a[Seguidor] \u00a7fModo: \u00a7e" + nombres[siguiente]));
            } else {
                player.openGui(SeguidorMod.instance, 2, event.getWorld(), seg.getEntityId(), 0, 0);
            }
        } else {
            event.setCanceled(true);
            player.sendMessage(new TextComponentString("\u00a7cEste seguidor pertenece a " + dueno + "."));
        }
    }

    private void aplicarDuenoNBT(EntitySeguidor seg, EntityPlayer player) {
        try {
            Method m = seg.getClass().getMethod("contratarPor", EntityPlayer.class);
            m.invoke(seg, player);
        } catch (Exception ignored) {}
        try {
            NBTTagCompound tag = new NBTTagCompound();
            seg.writeToNBT(tag);
            tag.setBoolean("Contratado", true);
            tag.setString("DuenoUUID", player.getUniqueID().toString());
            tag.setString("DuenoNombre", player.getName());
            seg.readFromNBT(tag);
        } catch (Exception ignored) {}
    }

    private int obtenerModo(EntitySeguidor seg) {
        try {
            NBTTagCompound tag = new NBTTagCompound();
            seg.writeToNBT(tag);
            return tag.getInteger("Modo");
        } catch (Exception e) {
            return 0;
        }
    }

    private void cambiarModo(EntitySeguidor seg, int modo) {
        try {
            NBTTagCompound tag = new NBTTagCompound();
            seg.writeToNBT(tag);
            tag.setInteger("Modo", modo);
            seg.readFromNBT(tag);
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public void alRecibirDanoJugador(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        Entity atacante = event.getSource().getTrueSource();
        if (!(atacante instanceof EntityLivingBase) || atacante == event.getEntityLiving()) return;

        EntityPlayer jugador = (EntityPlayer) event.getEntityLiving();
        EntityLivingBase agresor = (EntityLivingBase) atacante;
        SkinWorldStorage storage = SkinWorldStorage.get(jugador.world);
        List<EntitySeguidor> seguidores = jugador.world.getEntitiesWithinAABB(
            EntitySeguidor.class,
            jugador.getEntityBoundingBox().grow(24.0D, 12.0D, 24.0D)
        );

        for (EntitySeguidor seg : seguidores) {
            String dueno = storage.obtenerDueno(seg.getUniqueID());
            if (seg.isEntityAlive() && dueno != null && dueno.equalsIgnoreCase(jugador.getName()) && seg != agresor) {
                seg.setAttackTarget(agresor);
            }
        }
    }

    @SubscribeEvent
    public void alEmpezarTracking(PlayerEvent.StartTracking event) {
        if (event.getEntityPlayer().world.isRemote) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        byte[] data = SkinWorldStorage.get(seg.world).obtenerSkin(seg.getUniqueID());
        if (data != null && data.length > 0 && event.getEntityPlayer() instanceof EntityPlayerMP) {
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
        private final Map<UUID, String> duenos = new HashMap<UUID, String>();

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
            if (uuid != null && bytes != null && bytes.length > 0) {
                this.skins.put(uuid, bytes);
                this.markDirty();
            }
        }

        public byte[] obtenerSkin(UUID uuid) {
            return this.skins.get(uuid);
        }

        public void guardarDueno(UUID uuid, String nombre) {
            if (uuid != null && nombre != null && !nombre.isEmpty()) {
                this.duenos.put(uuid, nombre);
                this.markDirty();
            }
        }

        public String obtenerDueno(UUID uuid) {
            return this.duenos.get(uuid);
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            this.skins.clear();
            this.duenos.clear();
            NBTTagCompound mapTag = nbt.getCompoundTag("SkinsMap");
for (String key : mapTag.getKeySet()) {
try {
UUID id = UUID.fromString(key);
byte[] arr = mapTag.getByteArray(key);
if (arr.length > 0) this.skins.put(id, arr);
} catch (Exception ignored) {}
}
NBTTagCompound duenosTag = nbt.getCompoundTag("DuenosMap");
for (String key : duenosTag.getKeySet()) {
try {
UUID id = UUID.fromString(key);
String nom = duenosTag.getString(key);
if (!nom.isEmpty()) this.duenos.put(id, nom);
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
NBTTagCompound duenosTag = new NBTTagCompound();
for (Map.Entry<UUID, String> entry : this.duenos.entrySet()) {
duenosTag.setString(entry.getKey().toString(), entry.getValue());
}
compound.setTag("DuenosMap", duenosTag);
return compound;
}
}
}
